package com.atmsentinel.entity;
public class LedgerEntry {
 private Long entryId;
 private Long transactionId;
 private Long ledgerAccountId;
 private String entryType;
 private java.math.BigDecimal amount;
 public Long getEntryId(){return entryId;} public void setEntryId(Long value){this.entryId=value;}
 public Long getTransactionId(){return transactionId;} public void setTransactionId(Long value){this.transactionId=value;}
 public Long getLedgerAccountId(){return ledgerAccountId;} public void setLedgerAccountId(Long value){this.ledgerAccountId=value;}
 public String getEntryType(){return entryType;} public void setEntryType(String value){this.entryType=value;}
 public java.math.BigDecimal getAmount(){return amount;} public void setAmount(java.math.BigDecimal value){this.amount=value;}
}
