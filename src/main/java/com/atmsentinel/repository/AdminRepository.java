package com.atmsentinel.repository;
   import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Repository;
   @Repository public class AdminRepository {
    private final JdbcTemplate db;public AdminRepository(JdbcTemplate db){this.db=db;}
    public java.util.Map<String,Object> findByUsername(String u){return db.queryForMap("SELECT * FROM admins WHERE username=?",u);}
public int count(){return db.queryForObject("SELECT COUNT(*) FROM admins",Integer.class);}
public long create(String u,String p,String n){db.update("INSERT INTO admins(username,password_hash,full_name,status) VALUES(?,?,?,'ACTIVE')",u,p,n);return db.queryForObject("SELECT admin_id FROM admins WHERE username=?",Long.class,u);}
   }
