package com.atmsentinel.service;
import com.atmsentinel.repository.LedgerRepository;import org.springframework.stereotype.Service;import java.math.BigDecimal;
@Service public class LedgerService {
 private final LedgerRepository r;public LedgerService(LedgerRepository r){this.r=r;}
 public void customerDebit(long tx,long account,BigDecimal a){r.entry(tx,r.customer(account),"DEBIT",a);}
 public void customerCredit(long tx,long account,BigDecimal a){r.entry(tx,r.customer(account),"CREDIT",a);}
 public void atmDebit(long tx,long atm,BigDecimal a){r.entry(tx,r.atm(atm),"DEBIT",a);}
 public void atmCredit(long tx,long atm,BigDecimal a){r.entry(tx,r.atm(atm),"CREDIT",a);}
 public void vaultDebit(long tx,BigDecimal a){r.entry(tx,r.vault(),"DEBIT",a);}
}
