package com.atmsentinel.repository;
   import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Repository;
   @Repository public class CardRepository {
    private final JdbcTemplate db;public CardRepository(JdbcTemplate db){this.db=db;}
    public java.util.Map<String,Object> findByCard(String c){return db.queryForMap("SELECT c.card_id,c.card_number,c.pin_hash,c.failed_attempts,c.status,c.account_id,b.customer_id,cu.full_name FROM atm_cards c JOIN bank_accounts b ON b.account_id=c.account_id JOIN customers cu ON cu.customer_id=b.customer_id WHERE c.card_number=?",c);}
public void failed(long id,int n){db.update("UPDATE atm_cards SET failed_attempts=?,status=CASE WHEN ?>=3 THEN 'BLOCKED' ELSE status END WHERE card_id=?",n,n,id);}
public void reset(long id){db.update("UPDATE atm_cards SET failed_attempts=0 WHERE card_id=?",id);}
   }
