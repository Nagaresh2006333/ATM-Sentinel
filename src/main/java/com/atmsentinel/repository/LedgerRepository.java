package com.atmsentinel.repository;
   import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Repository;
   @Repository public class LedgerRepository {
    private final JdbcTemplate db;public LedgerRepository(JdbcTemplate db){this.db=db;}
    public long vault(){return db.queryForObject("SELECT ledger_account_id FROM ledger_accounts WHERE account_code='SBI-MASTER-VAULT'",Long.class);}
public long customer(long account){return db.queryForObject("SELECT ledger_account_id FROM ledger_accounts WHERE customer_account_id=? AND account_type='CUSTOMER'",Long.class,account);}
public long atm(long atm){return db.queryForObject("SELECT cash_ledger_account_id FROM atms WHERE atm_id=?",Long.class,atm);}
public void entry(long tx,long ledger,String type,java.math.BigDecimal amount){db.update("INSERT INTO ledger_entries(transaction_id,ledger_account_id,entry_type,amount) VALUES(?,?,?,?)",tx,ledger,type,amount);}
   }
