package com.atmsentinel.entity;
public class Atm {
 private Long atmId;
 private String atmCode;
 private String location;
 private String city;
 private String status;
 public Long getAtmId(){return atmId;} public void setAtmId(Long value){this.atmId=value;}
 public String getAtmCode(){return atmCode;} public void setAtmCode(String value){this.atmCode=value;}
 public String getLocation(){return location;} public void setLocation(String value){this.location=value;}
 public String getCity(){return city;} public void setCity(String value){this.city=value;}
 public String getStatus(){return status;} public void setStatus(String value){this.status=value;}
}
