package com.atmsentinel.dto.request;
public record CustomerLoginRequest(@jakarta.validation.constraints.NotBlank String cardNumber,@jakarta.validation.constraints.NotBlank String pin){}
