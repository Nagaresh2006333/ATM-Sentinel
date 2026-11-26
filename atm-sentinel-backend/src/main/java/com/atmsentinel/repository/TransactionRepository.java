package com.atmsentinel.repository;
   import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Repository;
   @Repository public class TransactionRepository {
    private final JdbcTemplate db;public TransactionRepository(JdbcTemplate db){this.db=db;}
    public boolean keyExists(String k){Integer n=db.queryForObject("SELECT COUNT(*) FROM atm_transactions WHERE idempotency_key=?",Integer.class,k);return n!=null&&n>0;}
public long insert(String ref,Long account,Long atm,String type,java.math.BigDecimal amount,String desc,String key){db.update("INSERT INTO atm_transactions(transaction_ref,account_id,atm_id,transaction_type,amount,status,description,idempotency_key,transaction_time) VALUES(?,?,?,?,?,'PENDING',?,?,NOW())",ref,account,atm,type,amount,desc,key);return db.queryForObject("SELECT transaction_id FROM atm_transactions WHERE transaction_ref=?",Long.class,ref);}
public void success(long id){db.update("UPDATE atm_transactions SET status='SUCCESS' WHERE transaction_id=?",id);}
public java.util.List<java.util.Map<String,Object>> history(long customer){return db.queryForList("SELECT t.* FROM atm_transactions t JOIN bank_accounts b ON b.account_id=t.account_id WHERE b.customer_id=? ORDER BY t.transaction_time DESC LIMIT 100",customer);}
public java.util.List<java.util.Map<String,Object>> all(){return db.queryForList("SELECT * FROM atm_transactions ORDER BY transaction_time DESC LIMIT 300");}
   }
