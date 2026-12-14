package com.pranavjunare.Banking_System.controller;

import com.pranavjunare.Banking_System.dto.AccountResponse;
import com.pranavjunare.Banking_System.dto.MoneyRequest;
import com.pranavjunare.Banking_System.dto.OpenAccountRequest;
import com.pranavjunare.Banking_System.dto.TransactionResponse;
import com.pranavjunare.Banking_System.service.BankingService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.security.Principal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@SecurityRequirement(name = "bearerAuth")
public class AccountController {
    private final BankingService bankingService;

    public AccountController(BankingService bankingService) { this.bankingService = bankingService; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse open(@Valid @RequestBody OpenAccountRequest request, Principal principal) {
        return bankingService.openAccount(principal.getName(), request.getAccountType());
    }

    @GetMapping
    public List<AccountResponse> mine(Principal principal) {
        return bankingService.myAccounts(principal.getName());
    }

    @GetMapping("/{id}")
    public AccountResponse get(@PathVariable long id, Principal principal) {
        return bankingService.getAccount(principal.getName(), id);
    }

    @PostMapping("/{id}/deposit")
    public AccountResponse deposit(@PathVariable long id, @Valid @RequestBody MoneyRequest request, Principal principal) {
        return bankingService.deposit(principal.getName(), id, request.getAmount());
    }

    @PostMapping("/{id}/withdraw")
    public AccountResponse withdraw(@PathVariable long id, @Valid @RequestBody MoneyRequest request, Principal principal) {
        return bankingService.withdraw(principal.getName(), id, request.getAmount());
    }

    @GetMapping("/{id}/transactions")
    public Page<TransactionResponse> history(@PathVariable long id, Principal principal,
            @PageableDefault(size = 20, sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return bankingService.history(principal.getName(), id, pageable);
    }
}
