package com.atmsentinel.dto.response;
public record TransactionResponse(long transactionId,String status,java.math.BigDecimal amount,java.math.BigDecimal newBalance){}
