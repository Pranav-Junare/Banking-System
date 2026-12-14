package com.pranavjunare.Banking_System.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class MoneyRequest {
    @NotNull @DecimalMin(value = "0.01") @Digits(integer = 17, fraction = 2)
    private BigDecimal amount;
    public MoneyRequest() { }
    public MoneyRequest(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
