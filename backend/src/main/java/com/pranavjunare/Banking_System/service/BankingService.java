package com.pranavjunare.Banking_System.service;

import com.pranavjunare.Banking_System.entity.*;
import com.pranavjunare.Banking_System.repo.*;
import com.pranavjunare.Banking_System.dto.*;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class BankingService {
    private static final Logger log = LoggerFactory.getLogger(BankingService.class);
    private static final BigDecimal OPENING_BALANCE = new BigDecimal("1000.00");
    private final AccountRepository accounts;
    private final UserAccountRepository customers;
    private final BankTransactionRepository transactions;
    private final SecureRandom random = new SecureRandom();

    public BankingService(AccountRepository accounts, UserAccountRepository customers, BankTransactionRepository transactions) {
        this.accounts = accounts;
        this.customers = customers;
        this.transactions = transactions;
    }

    @Transactional
    public AccountResponse openDefaultAccount(UserAccount customer) {
        return AccountResponse.from(create(customer, "SAVINGS", OPENING_BALANCE));
    }

    @Transactional
    public AccountResponse openAccount(String email, String type) {
        UserAccount customer = customers.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Customer account required"));
        return AccountResponse.from(create(customer, type, BigDecimal.ZERO.setScale(2)));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> myAccounts(String email) {
        return accounts.findByCustomerEmailIgnoreCaseOrderByCreatedAtDesc(email).stream().map(AccountResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(String email, long accountId) {
        return AccountResponse.from(ownedAccount(email, accountId));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public AccountResponse deposit(String email, long accountId, BigDecimal amount) {
        Account account = lockedAccount(accountId);
        ensureOwner(account, email);
        validateAmount(amount);
        account.credit(amount);
        BankTransaction transaction = transactions.save(new BankTransaction(null, account, amount, "DEPOSIT", email));
        log.info("Completed {} transaction {}", transaction.getType(), transaction.getId());
        return AccountResponse.from(account);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public AccountResponse withdraw(String email, long accountId, BigDecimal amount) {
        Account account = lockedAccount(accountId);
        ensureOwner(account, email);
        validateAmount(amount);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Insufficient funds");
        }
        account.debit(amount);
        BankTransaction transaction = transactions.save(new BankTransaction(account, null, amount, "WITHDRAW", email));
        log.info("Completed {} transaction {}", transaction.getType(), transaction.getId());
        return AccountResponse.from(account);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public TransactionResponse transfer(String email, long fromId, long toId, BigDecimal amount) {
        if (fromId == toId) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Source and destination must differ");
        validateAmount(amount);
        long firstId = Math.min(fromId, toId), secondId = Math.max(fromId, toId);
        Account first = lockedAccount(firstId);
        Account second = lockedAccount(secondId);
        Account from = fromId == firstId ? first : second;
        Account to = toId == firstId ? first : second;
        ensureOwner(from, email);
        if (from.getBalance().compareTo(amount) < 0) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Insufficient funds");
        }
        from.debit(amount);
        to.credit(amount);
        BankTransaction transaction = transactions.save(new BankTransaction(from, to, amount, "TRANSFER", email));
        log.info("Completed {} transaction {}", transaction.getType(), transaction.getId());
        return TransactionResponse.from(transaction);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public AccountResponse adminDeposit(String adminEmail, long accountId, BigDecimal amount) {
        Account account = lockedAccount(accountId);
        validateAmount(amount);
        account.credit(amount);
        BankTransaction transaction = transactions.save(
                new BankTransaction(null, account, amount, "ADMIN_DEPOSIT", adminEmail));
        log.info("Completed {} transaction {}", transaction.getType(), transaction.getId());
        return AccountResponse.from(account);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> history(String email, long accountId, Pageable pageable) {
        ownedAccount(email, accountId);
        return transactions.findByFromAccount_IdOrToAccount_IdOrderByCreatedAtDesc(accountId, accountId, pageable)
                .map(TransactionResponse::from);
    }

    private Account create(UserAccount customer, String type, BigDecimal openingBalance) {
        String accountNumber;
        do { accountNumber = "10" + String.format("%010d", random.nextLong(10_000_000_000L)); }
        while (accounts.existsByAccountNumber(accountNumber));
        return accounts.save(new Account(accountNumber, openingBalance, type, customer));
    }

    private Account lockedAccount(long id) {
        return accounts.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    private Account ownedAccount(String email, long id) {
        return accounts.findByIdAndCustomerEmailIgnoreCase(id, email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    private void ensureOwner(Account account, String email) {
        if (!account.getCustomer().getEmail().equalsIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found");
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0 || amount.scale() > 2 || amount.precision() > 19) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be positive and have at most two decimal places");
        }
    }
}
