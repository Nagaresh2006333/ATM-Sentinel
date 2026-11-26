package com.atmsentinel.service;
import com.atmsentinel.repository.*;import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;import java.util.*;
@Service public class AtmService {
 private final AtmRepository atms;private final ComponentRepository components;private final JdbcTemplate db;
 public AtmService(AtmRepository a,ComponentRepository c,JdbcTemplate d){atms=a;components=c;db=d;}
 public Object all(){return atms.findAll();}public Object components(long id){atms.findById(id);return components.findByAtm(id);}
 @Transactional public void setStatus(long id,String status){if(!List.of("ONLINE","OFFLINE","MAINTENANCE","LOW_CASH","OUT_OF_SERVICE").contains(status))throw new IllegalArgumentException("Invalid ATM status");atms.findById(id);db.update("UPDATE atms SET status=? WHERE atm_id=?",status,id);}
 @Transactional public void setComponent(long id,String name,String status){if(!List.of("WORKING","FAILED","MAINTENANCE").contains(status))throw new IllegalArgumentException("Invalid component status");atms.findById(id);name=name.toUpperCase();components.setStatus(id,name,status);if(status.equals("FAILED"))components.createFailure(id,name);else components.resolve(id,name);}
}
