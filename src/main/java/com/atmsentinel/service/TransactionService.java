package com.atmsentinel.service;

import com.atmsentinel.repository.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Map;
import java.util.UUID;

@Service
public class TransactionService {

 private static final BigDecimal DAILY_WITHDRAWAL_LIMIT = new BigDecimal("40000.00");
 private static final BigDecimal ZERO = BigDecimal.ZERO;
 private static final String WITHDRAWAL_LIMIT_TABLE = "account_withdrawal_limits";

 private final JdbcTemplate db;
 private final AccountRepository accounts;
 private final AtmRepository atms;
 private final TransactionRepository tx;
 private final LedgerService ledger;
 private final InventoryRepository inventory;
 private final FraudDetectionService fraud;
 private final AuditRepository audit;

 public TransactionService(
         JdbcTemplate d,
         AccountRepository a,
         AtmRepository m,
         TransactionRepository t,
         LedgerService l,
         InventoryRepository i,
         FraudDetectionService f,
         AuditRepository au
 ) {
  db = d;
  accounts = a;
  atms = m;
  tx = t;
  ledger = l;
  inventory = i;
  fraud = f;
  audit = au;
 }

 private void validate(BigDecimal amount, String key) {
  if (amount == null
          || amount.signum() <= 0
          || amount.remainder(new BigDecimal("100")).signum() != 0) {
   throw new IllegalArgumentException(
           "Amount must be positive and in multiples of 100"
   );
  }

  if (key == null || key.isBlank() || tx.keyExists(key)) {
   throw new IllegalArgumentException(
           "Idempotency key missing or already used"
   );
  }
 }

 private void ready(long atm, String component) {
  if (!"ONLINE".equals(atms.findById(atm).get("status"))) {
   throw new IllegalArgumentException("ATM is not online");
  }

  Integer count = db.queryForObject(
          "SELECT COUNT(*) FROM atm_components " +
                  "WHERE atm_id=? AND component_name=? AND status='WORKING'",
          Integer.class,
          atm,
          component
  );

  if (count == null || count == 0) {
   throw new IllegalArgumentException("ATM component unavailable");
  }
 }

 private long record(
         Long account,
         Long atm,
         String type,
         BigDecimal amount,
         String description,
         String key
 ) {
  return tx.insert(
          UUID.randomUUID().toString(),
          account,
          atm,
          type,
          amount,
          description,
          key
  );
 }

 /*
  * Must be called after accounts.lockActive(customer), inside the same
  * transaction. That account-row lock serializes withdrawal attempts for
  * the same account, including attempts made at different ATMs.
  */
 private WithdrawalLimitState lockWithdrawalLimit(long accountId) {
  db.update(
          "INSERT IGNORE INTO " + WITHDRAWAL_LIMIT_TABLE +
                  " (account_id, window_started_at, withdrawn_amount, locked_until) " +
                  "VALUES (?, NOW(), 0.00, NULL)",
          accountId
  );

  return db.queryForObject(
          "SELECT account_id, window_started_at, withdrawn_amount, locked_until " +
                  "FROM " + WITHDRAWAL_LIMIT_TABLE +
                  " WHERE account_id=? FOR UPDATE",
          (rs, rowNum) -> new WithdrawalLimitState(
                  rs.getLong("account_id"),
                  rs.getBigDecimal("withdrawn_amount"),
                  rs.getTimestamp("locked_until")
          ),
          accountId
  );
 }

 @Transactional
 public Object withdraw(long customer, long atm, BigDecimal amount, String key) {
  validate(amount, key);
  ready(atm, "CASH_DISPENSER");

  // Lock the customer's active account before checking/updating the limit.
  Map<String, Object> account = accounts.lockActive(customer);
  long accountId = ((Number) account.get("account_id")).longValue();
  BigDecimal balance = (BigDecimal) account.get("balance");

  if (balance.compareTo(amount) < 0) {
   throw new IllegalArgumentException("Insufficient balance");
  }

  WithdrawalLimitState limitState = lockWithdrawalLimit(accountId);
  Timestamp databaseNow = db.queryForObject("SELECT NOW()", Timestamp.class);

  // The 12-hour lockout is independent of midnight. When it expires,
  // a new withdrawal-limit window begins.
  if (limitState.lockedUntil != null
          && limitState.lockedUntil.after(databaseNow)) {
   throw new IllegalArgumentException(
           "Withdrawal locked until " + limitState.lockedUntil +
                   " because the ₹40,000 limit was reached"
   );
  }

  BigDecimal alreadyWithdrawn = limitState.withdrawnAmount == null
          ? ZERO
          : limitState.withdrawnAmount;

  if (limitState.lockedUntil != null
          && !limitState.lockedUntil.after(databaseNow)) {
   alreadyWithdrawn = ZERO;
   db.update(
           "UPDATE " + WITHDRAWAL_LIMIT_TABLE +
                   " SET window_started_at=NOW(), withdrawn_amount=0.00, locked_until=NULL " +
                   "WHERE account_id=?",
           accountId
   );
  }

  BigDecimal totalAfterWithdrawal = alreadyWithdrawn.add(amount);
  if (totalAfterWithdrawal.compareTo(DAILY_WITHDRAWAL_LIMIT) > 0) {
   BigDecimal remaining = DAILY_WITHDRAWAL_LIMIT.subtract(alreadyWithdrawn);
   throw new IllegalArgumentException(
           "Daily ATM withdrawal limit is ₹40,000. Remaining withdrawal amount: ₹" +
                   remaining.toPlainString()
   );
  }

  // Perform the actual cash/account transaction only after policy checks.
  inventory.dispense(atm, amount);
  db.update(
          "UPDATE bank_accounts SET balance=balance-? WHERE account_id=?",
          amount,
          accountId
  );

  long transactionId = record(
          accountId,
          atm,
          "WITHDRAWAL",
          amount,
          "ATM withdrawal",
          key
  );

  ledger.customerDebit(transactionId, accountId, amount);
  ledger.atmCredit(transactionId, atm, amount);
  tx.success(transactionId);

  Timestamp lockedUntil = null;
  if (totalAfterWithdrawal.compareTo(DAILY_WITHDRAWAL_LIMIT) == 0) {
   lockedUntil = Timestamp.valueOf(databaseNow.toLocalDateTime().plusHours(12));
  }

  db.update(
          "UPDATE " + WITHDRAWAL_LIMIT_TABLE +
                  " SET withdrawn_amount=?, locked_until=? WHERE account_id=?",
          totalAfterWithdrawal,
          lockedUntil,
          accountId
  );

  fraud.inspect(transactionId, accountId, amount);

  return Map.of(
          "transactionId", transactionId,
          "status", "SUCCESS",
          "amount", amount,
          "newBalance", balance.subtract(amount),
          "dailyWithdrawalTotal", totalAfterWithdrawal,
          "dailyWithdrawalLimit", DAILY_WITHDRAWAL_LIMIT,
          "lockedUntil", lockedUntil == null ? "" : lockedUntil.toString()
  );
 }

 @Transactional
 public Object deposit(long customer, long atm, BigDecimal amount, String key) {
  validate(amount, key);
  ready(atm, "CARD_READER");

  Map<String, Object> account = accounts.lockActive(customer);
  long accountId = ((Number) account.get("account_id")).longValue();
  BigDecimal balance = (BigDecimal) account.get("balance");

  inventory.add(atm, amount);
  db.update(
          "UPDATE bank_accounts SET balance=balance+? WHERE account_id=?",
          amount,
          accountId
  );

  long transactionId = record(
          accountId, atm, "DEPOSIT", amount, "ATM deposit", key
  );
  ledger.atmDebit(transactionId, atm, amount);
  ledger.customerCredit(transactionId, accountId, amount);
  tx.success(transactionId);
  fraud.inspect(transactionId, accountId, amount);

  return Map.of(
          "transactionId", transactionId,
          "status", "SUCCESS",
          "amount", amount,
          "newBalance", balance.add(amount)
  );
 }

 @Transactional
 public Object transfer(
         long customer,
         String destination,
         BigDecimal amount,
         String key
 ) {
  validate(amount, key);

  Map<String, Object> from = accounts.lockActive(customer);
  Map<String, Object> to = accounts.findByNumber(destination);

  long fromId = ((Number) from.get("account_id")).longValue();
  long toId = ((Number) to.get("account_id")).longValue();

  if (fromId == toId) {
   throw new IllegalArgumentException("Cannot transfer to same account");
  }

  if (!"ACTIVE".equals(to.get("status"))) {
   throw new IllegalArgumentException("Destination account inactive");
  }

  BigDecimal balance = (BigDecimal) from.get("balance");
  if (balance.compareTo(amount) < 0) {
   throw new IllegalArgumentException("Insufficient balance");
  }

  db.update(
          "UPDATE bank_accounts SET balance=balance-? WHERE account_id=?",
          amount,
          fromId
  );
  db.update(
          "UPDATE bank_accounts SET balance=balance+? WHERE account_id=?",
          amount,
          toId
  );

  long transactionId = record(
          fromId,
          null,
          "TRANSFER",
          amount,
          "Fund transfer to " + destination,
          key
  );

  ledger.customerDebit(transactionId, fromId, amount);
  ledger.customerCredit(transactionId, toId, amount);
  tx.success(transactionId);
  fraud.inspect(transactionId, fromId, amount);

  return Map.of(
          "transactionId", transactionId,
          "status", "SUCCESS",
          "amount", amount,
          "newBalance", balance.subtract(amount)
  );
 }

 @Transactional
 public Object refill(long admin, long atm, BigDecimal amount, String key) {
  validate(amount, key);
  atms.findById(atm);
  inventory.add(atm, amount);

  long transactionId = record(
          null,
          atm,
          "ATM_REFILL",
          amount,
          "ATM refill by admin " + admin,
          key
  );

  ledger.vaultDebit(transactionId, amount);
  ledger.atmCredit(transactionId, atm, amount);
  tx.success(transactionId);
  audit.log(admin, "ATM_REFILL", "ATM", atm, "Refilled " + amount);

  return Map.of(
          "transactionId", transactionId,
          "status", "SUCCESS",
          "amount", amount
  );
 }

 public Object history(long customer) {
  return tx.history(customer);
 }

 private static class WithdrawalLimitState {
  private final long accountId;
  private final BigDecimal withdrawnAmount;
  private final Timestamp lockedUntil;

  private WithdrawalLimitState(
          long accountId,
          BigDecimal withdrawnAmount,
          Timestamp lockedUntil
  ) {
   this.accountId = accountId;
   this.withdrawnAmount = withdrawnAmount;
   this.lockedUntil = lockedUntil;
  }
 }
}
