package com.pranavjunare.Banking_System.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "admin_accounts", uniqueConstraints =
        @UniqueConstraint(name = "uk_admin_accounts_email", columnNames = "email"))
public class AdminAccount extends AppUser {
    protected AdminAccount() { }

    public AdminAccount(String name, String email, String password) {
        super(name, email, password, "ADMIN");
    }
}
