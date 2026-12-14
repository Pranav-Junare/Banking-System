package com.pranavjunare.Banking_System.controller;

import com.pranavjunare.Banking_System.service.BankingService;
import com.pranavjunare.Banking_System.dto.TransferRequest;
import com.pranavjunare.Banking_System.dto.TransactionResponse;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.security.Principal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
@SecurityRequirement(name = "bearerAuth")
public class TransferController {
    private final BankingService bankingService;
    public TransferController(BankingService bankingService) { this.bankingService = bankingService; }

    @PostMapping
    public TransactionResponse transfer(@Valid @RequestBody TransferRequest request, Principal principal) {
        return bankingService.transfer(principal.getName(), request.getFromAccountId(), request.getToAccountId(), request.getAmount());
    }
}
