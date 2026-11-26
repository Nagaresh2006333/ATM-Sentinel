package com.atmsentinel.entity;
public class AtmComponent {
 private Long componentId;
 private Long atmId;
 private String componentName;
 private String status;
 public Long getComponentId(){return componentId;} public void setComponentId(Long value){this.componentId=value;}
 public Long getAtmId(){return atmId;} public void setAtmId(Long value){this.atmId=value;}
 public String getComponentName(){return componentName;} public void setComponentName(String value){this.componentName=value;}
 public String getStatus(){return status;} public void setStatus(String value){this.status=value;}
}
