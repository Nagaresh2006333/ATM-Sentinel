package com.atmsentinel.entity;
public class AuditLog {
 private Long auditId;
 private Long adminId;
 private String action;
 private String entityType;
 private Long entityId;
 private String details;
 public Long getAuditId(){return auditId;} public void setAuditId(Long value){this.auditId=value;}
 public Long getAdminId(){return adminId;} public void setAdminId(Long value){this.adminId=value;}
 public String getAction(){return action;} public void setAction(String value){this.action=value;}
 public String getEntityType(){return entityType;} public void setEntityType(String value){this.entityType=value;}
 public Long getEntityId(){return entityId;} public void setEntityId(Long value){this.entityId=value;}
 public String getDetails(){return details;} public void setDetails(String value){this.details=value;}
}
