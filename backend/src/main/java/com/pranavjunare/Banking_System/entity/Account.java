package com.pranavjunare.Banking_System.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;

@Getter
@Entity
@Table(name = "accounts", uniqueConstraints = @UniqueConstraint(name = "uk_accounts_number", columnNames = "account_number"))
@org.hibernate.annotations.Check(constraints = "balance >= 0")
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false, unique = true, length = 32)
    private String accountNumber;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(nullable = false, length = 16)
    private String accountType;

    @Version
    private long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, foreignKey = @ForeignKey(name = "fk_accounts_customer"))
    private UserAccount customer;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Account() { }

    public Account(String accountNumber, BigDecimal openingBalance, String accountType, UserAccount customer) {
        this.accountNumber = accountNumber;
        this.balance = openingBalance;
        this.accountType = accountType;
        this.customer = customer;
        this.createdAt = Instant.now();
    }

    public void credit(BigDecimal amount) { balance = balance.add(amount); }
    public void debit(BigDecimal amount) { balance = balance.subtract(amount); }
}
