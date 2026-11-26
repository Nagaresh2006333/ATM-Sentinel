package com.atmsentinel.repository;
   import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Repository;
   @Repository public class AuditRepository {
    private final JdbcTemplate db;public AuditRepository(JdbcTemplate db){this.db=db;}
    public void log(long admin,String action,String type,long id,String details){db.update("INSERT INTO audit_logs(admin_id,action,entity_type,entity_id,details,created_at) VALUES(?,?,?,?,?,NOW())",admin,action,type,id,details);}
public java.util.List<java.util.Map<String,Object>> findAll(){return db.queryForList("SELECT * FROM audit_logs ORDER BY created_at DESC LIMIT 200");}
   }
