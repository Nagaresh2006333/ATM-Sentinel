package com.atmsentinel.entity;
public class LedgerAccount {
 private Long ledgerAccountId;
 private String accountCode;
 private String accountName;
 private String accountType;
 private Long customerAccountId;
 private Long atmId;
 public Long getLedgerAccountId(){return ledgerAccountId;} public void setLedgerAccountId(Long value){this.ledgerAccountId=value;}
 public String getAccountCode(){return accountCode;} public void setAccountCode(String value){this.accountCode=value;}
 public String getAccountName(){return accountName;} public void setAccountName(String value){this.accountName=value;}
 public String getAccountType(){return accountType;} public void setAccountType(String value){this.accountType=value;}
 public Long getCustomerAccountId(){return customerAccountId;} public void setCustomerAccountId(Long value){this.customerAccountId=value;}
 public Long getAtmId(){return atmId;} public void setAtmId(Long value){this.atmId=value;}
}
