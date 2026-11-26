package com.atmsentinel.entity;
public class Customer {
 private Long customerId;
 private String fullName;
 private String email;
 private String phone;
 private String address;
 private String status;
 public Long getCustomerId(){return customerId;} public void setCustomerId(Long value){this.customerId=value;}
 public String getFullName(){return fullName;} public void setFullName(String value){this.fullName=value;}
 public String getEmail(){return email;} public void setEmail(String value){this.email=value;}
 public String getPhone(){return phone;} public void setPhone(String value){this.phone=value;}
 public String getAddress(){return address;} public void setAddress(String value){this.address=value;}
 public String getStatus(){return status;} public void setStatus(String value){this.status=value;}
}
