package com.pranavjunare.Banking_System.dto;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;

public class OpenAccountRequest {
    @NotBlank @Pattern(regexp = "SAVINGS|CURRENT", message = "accountType must be SAVINGS or CURRENT")
    private String accountType;
    public OpenAccountRequest() { }
    public OpenAccountRequest(String accountType) { this.accountType = accountType; }
    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }
}
