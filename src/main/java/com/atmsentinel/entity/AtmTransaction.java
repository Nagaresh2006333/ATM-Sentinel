package com.atmsentinel.entity;
public class AtmTransaction {
 private Long transactionId;
 private String transactionRef;
 private Long accountId;
 private Long atmId;
 private String transactionType;
 private java.math.BigDecimal amount;
 private String status;
 private String description;
 public Long getTransactionId(){return transactionId;} public void setTransactionId(Long value){this.transactionId=value;}
 public String getTransactionRef(){return transactionRef;} public void setTransactionRef(String value){this.transactionRef=value;}
 public Long getAccountId(){return accountId;} public void setAccountId(Long value){this.accountId=value;}
 public Long getAtmId(){return atmId;} public void setAtmId(Long value){this.atmId=value;}
 public String getTransactionType(){return transactionType;} public void setTransactionType(String value){this.transactionType=value;}
 public java.math.BigDecimal getAmount(){return amount;} public void setAmount(java.math.BigDecimal value){this.amount=value;}
 public String getStatus(){return status;} public void setStatus(String value){this.status=value;}
 public String getDescription(){return description;} public void setDescription(String value){this.description=value;}
}
