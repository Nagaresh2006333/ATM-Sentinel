package com.atmsentinel.repository;
   import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Repository;
   @Repository public class AccountRepository {
    private final JdbcTemplate db;public AccountRepository(JdbcTemplate db){this.db=db;}
    public java.util.List<java.util.Map<String,Object>> findByCustomer(long id){return db.queryForList("SELECT * FROM bank_accounts WHERE customer_id=? ORDER BY account_id",id);}
public java.util.Map<String,Object> lockActive(long id){return db.queryForMap("SELECT * FROM bank_accounts WHERE customer_id=? AND status='ACTIVE' ORDER BY account_id LIMIT 1 FOR UPDATE",id);}
public java.util.Map<String,Object> findByNumber(String n){return db.queryForMap("SELECT * FROM bank_accounts WHERE account_number=?",n);}
   }
