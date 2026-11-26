package com.atmsentinel.repository;
   import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Repository;
   @Repository public class FraudRepository {
    private final JdbcTemplate db;public FraudRepository(JdbcTemplate db){this.db=db;}
    public void alert(long tx,String type,String detail){db.update("INSERT INTO fraud_alerts(transaction_id,alert_type,description,severity,status,created_at) VALUES(?,?,?,'HIGH','OPEN',NOW())",tx,type,detail);}
public java.util.List<java.util.Map<String,Object>> findAll(){return db.queryForList("SELECT * FROM fraud_alerts ORDER BY created_at DESC LIMIT 200");}
   }
