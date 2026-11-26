package com.atmsentinel.entity;
public class FraudAlert {
 private Long alertId;
 private Long transactionId;
 private String alertType;
 private String description;
 private String severity;
 private String status;
 public Long getAlertId(){return alertId;} public void setAlertId(Long value){this.alertId=value;}
 public Long getTransactionId(){return transactionId;} public void setTransactionId(Long value){this.transactionId=value;}
 public String getAlertType(){return alertType;} public void setAlertType(String value){this.alertType=value;}
 public String getDescription(){return description;} public void setDescription(String value){this.description=value;}
 public String getSeverity(){return severity;} public void setSeverity(String value){this.severity=value;}
 public String getStatus(){return status;} public void setStatus(String value){this.status=value;}
}
