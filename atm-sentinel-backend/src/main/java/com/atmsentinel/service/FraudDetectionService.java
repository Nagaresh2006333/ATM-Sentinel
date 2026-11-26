package com.atmsentinel.service;
import com.atmsentinel.repository.FraudRepository;import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Service;import java.math.BigDecimal;
@Service public class FraudDetectionService {
 private final FraudRepository fraud;private final JdbcTemplate db;public FraudDetectionService(FraudRepository f,JdbcTemplate d){fraud=f;db=d;}
 public void inspect(long tx,long account,BigDecimal amount){Integer n=db.queryForObject("SELECT COUNT(*) FROM atm_transactions WHERE account_id=? AND transaction_time>=NOW()-INTERVAL 5 MINUTE AND status='SUCCESS'",Integer.class,account);if(amount.compareTo(new BigDecimal("40000"))>=0)fraud.alert(tx,"HIGH_VALUE_TRANSACTION","Transaction >= 40000");else if(n!=null&&n>=4)fraud.alert(tx,"RAPID_TRANSACTIONS","Rapid transactions in five minutes");}
}
