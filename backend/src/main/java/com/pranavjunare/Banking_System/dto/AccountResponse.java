package com.pranavjunare.Banking_System.dto;
import com.pranavjunare.Banking_System.entity.Account;

import java.math.BigDecimal;
import java.time.Instant;

public class AccountResponse {
    private Long id;
    private String accountNumber;
    private BigDecimal balance;
    private String accountType;
    private Instant createdAt;

    public AccountResponse() { }
    public AccountResponse(Long id, String accountNumber, BigDecimal balance, String accountType, Instant createdAt) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.accountType = accountType;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getAccountNumber() { return accountNumber; }
    public BigDecimal getBalance() { return balance; }
    public String getAccountType() { return accountType; }
    public Instant getCreatedAt() { return createdAt; }

    public static AccountResponse from(Account account) {
        return new AccountResponse(account.getId(), account.getAccountNumber(), account.getBalance(), account.getAccountType(), account.getCreatedAt());
    }
}
