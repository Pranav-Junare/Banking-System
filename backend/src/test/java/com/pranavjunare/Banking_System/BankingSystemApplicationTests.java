package com.pranavjunare.Banking_System;

import static org.assertj.core.api.Assertions.assertThat;

import com.pranavjunare.Banking_System.dto.AccountResponse;
import com.pranavjunare.Banking_System.service.BankingService;
import com.pranavjunare.Banking_System.entity.UserAccount;
import com.pranavjunare.Banking_System.repo.UserAccountRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
class BankingSystemApplicationTests {
    @Autowired BankingService bankingService;
    @Autowired UserAccountRepository customers;
    @Autowired PasswordEncoder passwordEncoder;

    @Test
    void concurrentTransfersDoNotLoseBalanceUpdates() throws Exception {
        UserAccount customer = customers.save(new UserAccount("Test Customer", "customer@example.com", passwordEncoder.encode("test-password")));
        AccountResponse source = bankingService.openDefaultAccount(customer);
        AccountResponse destination = bankingService.openAccount(customer.getEmail(), "SAVINGS");

        int transferCount = 20;
        CountDownLatch ready = new CountDownLatch(transferCount);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(transferCount);
        List<Future<?>> requests = new ArrayList<>();
        for (int i = 0; i < transferCount; i++) {
            requests.add(pool.submit(() -> {
                ready.countDown();
                start.await();
                bankingService.transfer(customer.getEmail(), source.getId(), destination.getId(), new BigDecimal("10.00"));
                return null;
            }));
        }

        ready.await();
        start.countDown();
        try {
            for (Future<?> request : requests) request.get();
        } finally {
            pool.shutdownNow();
        }

        assertThat(bankingService.getAccount(customer.getEmail(), source.getId()).getBalance()).isEqualByComparingTo("800.00");
        assertThat(bankingService.getAccount(customer.getEmail(), destination.getId()).getBalance()).isEqualByComparingTo("200.00");
    }
}
