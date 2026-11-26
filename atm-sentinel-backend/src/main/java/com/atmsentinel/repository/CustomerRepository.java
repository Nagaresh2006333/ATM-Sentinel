package com.atmsentinel.repository;
   import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Repository;
   @Repository public class CustomerRepository {
    private final JdbcTemplate db;public CustomerRepository(JdbcTemplate db){this.db=db;}
    public java.util.List<java.util.Map<String,Object>> findAll(){return db.queryForList("SELECT customer_id,full_name,email,phone,address,status FROM customers ORDER BY customer_id");}
public java.util.Map<String,Object> findById(long id){return db.queryForMap("SELECT * FROM customers WHERE customer_id=?",id);}
   }
