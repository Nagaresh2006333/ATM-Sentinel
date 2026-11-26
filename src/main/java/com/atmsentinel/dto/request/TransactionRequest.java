package com.atmsentinel.dto.request;
public record TransactionRequest(@jakarta.validation.constraints.NotNull Long atmId,@jakarta.validation.constraints.NotNull @jakarta.validation.constraints.DecimalMin("100.00") java.math.BigDecimal amount,@jakarta.validation.constraints.NotBlank String idempotencyKey){}
