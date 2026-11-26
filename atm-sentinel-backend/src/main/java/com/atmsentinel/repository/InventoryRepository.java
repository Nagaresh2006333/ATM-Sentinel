package com.atmsentinel.repository;
   import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Repository;
   @Repository public class InventoryRepository {
    private final JdbcTemplate db;public InventoryRepository(JdbcTemplate db){this.db=db;}
    public void add(long atm,java.math.BigDecimal amount){int left=amount.intValue();for(int d:new int[]{500,200,100}){int n=left/d;if(n>0)db.update("UPDATE atm_cash_inventory SET note_count=note_count+?,updated_at=NOW() WHERE atm_id=? AND denomination=?",n,atm,d);left-=n*d;}if(left!=0)throw new IllegalArgumentException("Amount must be a multiple of 100");}
public void dispense(long atm,java.math.BigDecimal amount){int left=amount.intValue();for(int d:new int[]{500,200,100}){Integer have=db.queryForObject("SELECT note_count FROM atm_cash_inventory WHERE atm_id=? AND denomination=? FOR UPDATE",Integer.class,atm,d);int take=Math.min(have==null?0:have,left/d);if(take>0){db.update("UPDATE atm_cash_inventory SET note_count=note_count-?,updated_at=NOW() WHERE atm_id=? AND denomination=?",take,atm,d);left-=take*d;}}if(left!=0)throw new IllegalArgumentException("ATM has insufficient suitable notes");}
   }
