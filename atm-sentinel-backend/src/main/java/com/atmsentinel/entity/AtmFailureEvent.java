package com.atmsentinel.entity;
public class AtmFailureEvent {
 private Long failureId;
 private Long atmId;
 private Long componentId;
 private String failureType;
 private String description;
 private String status;
 public Long getFailureId(){return failureId;} public void setFailureId(Long value){this.failureId=value;}
 public Long getAtmId(){return atmId;} public void setAtmId(Long value){this.atmId=value;}
 public Long getComponentId(){return componentId;} public void setComponentId(Long value){this.componentId=value;}
 public String getFailureType(){return failureType;} public void setFailureType(String value){this.failureType=value;}
 public String getDescription(){return description;} public void setDescription(String value){this.description=value;}
 public String getStatus(){return status;} public void setStatus(String value){this.status=value;}
}
