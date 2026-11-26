package com.atmsentinel.repository;
   import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Repository;
   @Repository public class AtmRepository {
    private final JdbcTemplate db;public AtmRepository(JdbcTemplate db){this.db=db;}
    public java.util.List<java.util.Map<String,Object>> findAll(){return db.queryForList("SELECT a.atm_id,a.atm_code,a.location,a.city,a.status,COALESCE(SUM(i.denomination*i.note_count),0) cash_available FROM atms a LEFT JOIN atm_cash_inventory i ON i.atm_id=a.atm_id GROUP BY a.atm_id,a.atm_code,a.location,a.city,a.status");}
public java.util.Map<String,Object> findById(long id){return db.queryForMap("SELECT * FROM atms WHERE atm_id=?",id);}
   }
