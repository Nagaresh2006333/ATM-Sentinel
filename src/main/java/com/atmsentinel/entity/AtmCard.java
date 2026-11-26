package com.atmsentinel.entity;
public class AtmCard {
 private Long cardId;
 private Long accountId;
 private String cardNumber;
 private String pinHash;
 private Integer failedAttempts;
 private String status;
 public Long getCardId(){return cardId;} public void setCardId(Long value){this.cardId=value;}
 public Long getAccountId(){return accountId;} public void setAccountId(Long value){this.accountId=value;}
 public String getCardNumber(){return cardNumber;} public void setCardNumber(String value){this.cardNumber=value;}
 public String getPinHash(){return pinHash;} public void setPinHash(String value){this.pinHash=value;}
 public Integer getFailedAttempts(){return failedAttempts;} public void setFailedAttempts(Integer value){this.failedAttempts=value;}
 public String getStatus(){return status;} public void setStatus(String value){this.status=value;}
}
