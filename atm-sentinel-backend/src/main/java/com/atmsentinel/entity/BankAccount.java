package com.atmsentinel.entity;
public class BankAccount {
 private Long accountId;
 private Long customerId;
 private String accountNumber;
 private String accountType;
 private java.math.BigDecimal balance;
 private String status;
 public Long getAccountId(){return accountId;} public void setAccountId(Long value){this.accountId=value;}
 public Long getCustomerId(){return customerId;} public void setCustomerId(Long value){this.customerId=value;}
 public String getAccountNumber(){return accountNumber;} public void setAccountNumber(String value){this.accountNumber=value;}
 public String getAccountType(){return accountType;} public void setAccountType(String value){this.accountType=value;}
 public java.math.BigDecimal getBalance(){return balance;} public void setBalance(java.math.BigDecimal value){this.balance=value;}
 public String getStatus(){return status;} public void setStatus(String value){this.status=value;}
}
