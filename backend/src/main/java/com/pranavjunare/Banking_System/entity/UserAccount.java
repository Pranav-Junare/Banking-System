package com.pranavjunare.Banking_System.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "user_accounts", uniqueConstraints =
        @UniqueConstraint(name = "uk_user_accounts_email", columnNames = "email"))
public class UserAccount extends AppUser {
    protected UserAccount() { }

    public UserAccount(String name, String email, String password) {
        super(name, email, password, "USER");
    }
}
