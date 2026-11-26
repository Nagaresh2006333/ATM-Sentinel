
package com.atmsentinel.service;

import com.atmsentinel.repository.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AdminService {

 private final JdbcTemplate db;
 private final CustomerRepository customers;
 private final TransactionRepository tx;
 private final FraudRepository fraud;
 private final AuditRepository audit;
 private final ComponentRepository components;

 public AdminService(
         JdbcTemplate d,
         CustomerRepository c,
         TransactionRepository t,
         FraudRepository f,
         AuditRepository a,
         ComponentRepository cp) {

  db = d;
  customers = c;
  tx = t;
  fraud = f;
  audit = a;
  components = cp;
 }

 // ADMIN DASHBOARD
 public Object dashboard() {

  Map<String, Object> m = new LinkedHashMap<>();

  m.put("customers",
          db.queryForObject(
                  "SELECT COUNT(*) FROM customers",
                  Integer.class));

  m.put("accounts",
          db.queryForObject(
                  "SELECT COUNT(*) FROM bank_accounts",
                  Integer.class));

  m.put("atms",
          db.queryForObject(
                  "SELECT COUNT(*) FROM atms",
                  Integer.class));

  m.put("transactionsToday",
          db.queryForObject(
                  "SELECT COUNT(*) FROM atm_transactions " +
                          "WHERE DATE(transaction_time) = CURDATE()",
                  Integer.class));

  m.put("openFraudAlerts",
          db.queryForObject(
                  "SELECT COUNT(*) FROM fraud_alerts WHERE status='OPEN'",
                  Integer.class));

  m.put("atmCash",
          db.queryForObject(
                  "SELECT COALESCE(SUM(denomination * note_count),0) " +
                          "FROM atm_cash_inventory",
                  java.math.BigDecimal.class));

  return m;
 }

 // CUSTOMER MANAGEMENT
 public Object customers() {
  return customers.findAll();
 }

 // TRANSACTION HISTORY
 public Object transactions() {
  return tx.all();
 }

 // FRAUD ALERTS
 public Object fraud() {
  return fraud.findAll();
 }

 // AUDIT LOGS
 public Object audit() {
  return audit.findAll();
 }

 // ATM FAILURE EVENTS
 public Object failures() {
  return components.failures();
 }

 // CUSTOMER STATUS UPDATE
 public void customerStatus(long id, String status) {

  if (!List.of("ACTIVE", "BLOCKED", "INACTIVE").contains(status)) {
   throw new IllegalArgumentException("Invalid customer status");
  }

  int updated = db.update(
          "UPDATE customers SET status=? WHERE customer_id=?",
          status,
          id
  );

  if (updated == 0) {
   throw new IllegalArgumentException("Customer not found");
  }
 }

 // FRAUD STATUS UPDATE
 public void fraudStatus(long id, String status) {

  if (!List.of("OPEN", "RESOLVED", "DISMISSED").contains(status)) {
   throw new IllegalArgumentException("Invalid fraud status");
  }

  int updated = db.update(
          "UPDATE fraud_alerts SET status=? WHERE alert_id=?",
          status,
          id
  );

  if (updated == 0) {
   throw new IllegalArgumentException("Fraud alert not found");
  }
 }

 // =====================================================
 // ADMIN REPORTS
 // =====================================================

 public Object reports() {

  Map<String, Object> report = new LinkedHashMap<>();

  // 1. Overall transaction summary
  String summarySql =
          "SELECT " +
                  "COUNT(*) AS totalTransactions, " +
                  "SUM(CASE WHEN status='SUCCESS' THEN 1 ELSE 0 END) AS successfulTransactions, " +
                  "SUM(CASE WHEN status='FAILED' THEN 1 ELSE 0 END) AS failedTransactions, " +
                  "SUM(CASE WHEN status='REVERSED' THEN 1 ELSE 0 END) AS reversedTransactions, " +
                  "COALESCE(SUM(CASE WHEN status='SUCCESS' THEN amount ELSE 0 END),0) AS successfulAmount, " +
                  "COALESCE(SUM(CASE WHEN transaction_type='WITHDRAWAL' AND status='SUCCESS' THEN amount ELSE 0 END),0) AS totalWithdrawals, " +
                  "COALESCE(SUM(CASE WHEN transaction_type='DEPOSIT' AND status='SUCCESS' THEN amount ELSE 0 END),0) AS totalDeposits, " +
                  "COALESCE(SUM(CASE WHEN transaction_type='TRANSFER' AND status='SUCCESS' THEN amount ELSE 0 END),0) AS totalTransfers, " +
                  "COALESCE(SUM(CASE WHEN transaction_type='ATM_REFILL' AND status='SUCCESS' THEN amount ELSE 0 END),0) AS totalRefills " +
                  "FROM atm_transactions";

  report.put("summary", db.queryForMap(summarySql));

  // 2. Transaction type breakdown
  String typeSql =
          "SELECT transaction_type, " +
                  "COUNT(*) AS totalTransactions, " +
                  "SUM(CASE WHEN status='SUCCESS' THEN 1 ELSE 0 END) AS successfulTransactions, " +
                  "SUM(CASE WHEN status='FAILED' THEN 1 ELSE 0 END) AS failedTransactions, " +
                  "COALESCE(SUM(CASE WHEN status='SUCCESS' THEN amount ELSE 0 END),0) AS totalAmount " +
                  "FROM atm_transactions " +
                  "GROUP BY transaction_type " +
                  "ORDER BY totalTransactions DESC";

  report.put("transactionTypeBreakdown",
          db.queryForList(typeSql));

  // 3. Daily transaction activity - last 7 days
  String dailySql =
          "SELECT DATE(transaction_time) AS transactionDate, " +
                  "COUNT(*) AS totalTransactions, " +
                  "SUM(CASE WHEN status='SUCCESS' THEN 1 ELSE 0 END) AS successfulTransactions, " +
                  "COALESCE(SUM(CASE WHEN status='SUCCESS' THEN amount ELSE 0 END),0) AS totalAmount " +
                  "FROM atm_transactions " +
                  "WHERE transaction_time >= CURDATE() - INTERVAL 6 DAY " +
                  "GROUP BY DATE(transaction_time) " +
                  "ORDER BY transactionDate";

  report.put("dailyActivity",
          db.queryForList(dailySql));

  // 4. ATM-wise transaction activity
  String atmSql =
          "SELECT a.atm_id, a.atm_code, a.location, a.city, " +
                  "COUNT(t.transaction_id) AS totalTransactions, " +
                  "SUM(CASE WHEN t.status='SUCCESS' THEN 1 ELSE 0 END) AS successfulTransactions, " +
                  "SUM(CASE WHEN t.status='FAILED' THEN 1 ELSE 0 END) AS failedTransactions, " +
                  "COALESCE(SUM(CASE WHEN t.status='SUCCESS' THEN t.amount ELSE 0 END),0) AS totalAmount " +
                  "FROM atms a " +
                  "LEFT JOIN atm_transactions t ON a.atm_id=t.atm_id " +
                  "GROUP BY a.atm_id, a.atm_code, a.location, a.city " +
                  "ORDER BY totalTransactions DESC";

  report.put("atmActivity",
          db.queryForList(atmSql));

  // 5. Recent failed transactions
  String failedSql =
          "SELECT transaction_id, transaction_ref, atm_id, " +
                  "transaction_type, amount, status, description, transaction_time " +
                  "FROM atm_transactions " +
                  "WHERE status='FAILED' " +
                  "ORDER BY transaction_time DESC " +
                  "LIMIT 20";

  report.put("recentFailedTransactions",
          db.queryForList(failedSql));

  report.put("generatedAt", new java.util.Date());

  return report;
 }
}
