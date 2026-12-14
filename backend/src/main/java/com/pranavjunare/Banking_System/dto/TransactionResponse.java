package com.pranavjunare.Banking_System.dto;
import com.pranavjunare.Banking_System.entity.BankTransaction;

import java.math.BigDecimal;
import java.time.Instant;

public class TransactionResponse {
    private Long id;
    private Long fromAccountId;
    private Long toAccountId;
    private BigDecimal amount;
    private String type;
    private String status;
    private String initiatedBy;
    private Instant createdAt;

    public TransactionResponse() { }
    public TransactionResponse(Long id, Long fromAccountId, Long toAccountId, BigDecimal amount,
            String type, String status, String initiatedBy, Instant createdAt) {
        this.id = id;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.type = type;
        this.status = status;
        this.initiatedBy = initiatedBy;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public Long getFromAccountId() { return fromAccountId; }
    public Long getToAccountId() { return toAccountId; }
    public BigDecimal getAmount() { return amount; }
    public String getType() { return type; }
    public String getStatus() { return status; }
    public String getInitiatedBy() { return initiatedBy; }
    public Instant getCreatedAt() { return createdAt; }

    public static TransactionResponse from(BankTransaction transaction) {
        return new TransactionResponse(transaction.getId(),
                transaction.getFromAccount() == null ? null : transaction.getFromAccount().getId(),
                transaction.getToAccount() == null ? null : transaction.getToAccount().getId(),
                transaction.getAmount(), transaction.getType(), transaction.getStatus(), transaction.getInitiatedBy(), transaction.getCreatedAt());
    }
}
