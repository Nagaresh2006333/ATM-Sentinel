package com.atmsentinel.dto.request;
public record SetupAdminRequest(@jakarta.validation.constraints.NotBlank String username,@jakarta.validation.constraints.NotBlank String password,@jakarta.validation.constraints.NotBlank String fullName){}
