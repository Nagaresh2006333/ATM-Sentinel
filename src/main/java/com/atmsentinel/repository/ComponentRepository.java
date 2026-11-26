package com.atmsentinel.repository;
   import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Repository;
   @Repository public class ComponentRepository {
    private final JdbcTemplate db;public ComponentRepository(JdbcTemplate db){this.db=db;}
    public java.util.List<java.util.Map<String,Object>> findByAtm(long id){return db.queryForList("SELECT * FROM atm_components WHERE atm_id=? ORDER BY component_id",id);}
public java.util.List<java.util.Map<String,Object>> failures(){return db.queryForList("SELECT * FROM atm_failure_events ORDER BY occurred_at DESC LIMIT 200");}
public void setStatus(long atm,String name,String status){int n=db.update("UPDATE atm_components SET status=?,last_checked=NOW() WHERE atm_id=? AND component_name=?",status,atm,name);if(n==0)throw new IllegalArgumentException("Component not found");}
public void createFailure(long atm,String name){db.update("INSERT INTO atm_failure_events(atm_id,component_id,failure_type,description,status,occurred_at) SELECT atm_id,component_id,'SIMULATED_FAILURE',CONCAT(component_name,' failure simulated'),'ACTIVE',NOW() FROM atm_components WHERE atm_id=? AND component_name=?",atm,name);}
public void resolve(long atm,String name){db.update("UPDATE atm_failure_events SET status='RESOLVED',resolved_at=NOW() WHERE atm_id=? AND status='ACTIVE' AND component_id IN (SELECT component_id FROM atm_components WHERE atm_id=? AND component_name=?)",atm,atm,name);}
   }
