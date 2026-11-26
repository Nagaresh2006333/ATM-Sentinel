package com.atmsentinel.dto.request;
public record TransferRequest(@jakarta.validation.constraints.NotBlank String destinationAccountNumber,@jakarta.validation.constraints.NotNull @jakarta.validation.constraints.DecimalMin("100.00") java.math.BigDecimal amount,@jakarta.validation.constraints.NotBlank String idempotencyKey){}
