package com.pranavjunare.Banking_System.controller;

import com.pranavjunare.Banking_System.dto.AccountResponse;
import com.pranavjunare.Banking_System.dto.MoneyRequest;
import com.pranavjunare.Banking_System.service.BankingService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/accounts")
@SecurityRequirement(name = "bearerAuth")
public class AdminAccountController {
    private final BankingService bankingService;

    public AdminAccountController(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    @PostMapping("/{id}/deposit")
    public AccountResponse addMoney(@PathVariable long id, @Valid @RequestBody MoneyRequest request,
                                    Principal principal) {
        return bankingService.adminDeposit(principal.getName(), id, request.getAmount());
    }
}
