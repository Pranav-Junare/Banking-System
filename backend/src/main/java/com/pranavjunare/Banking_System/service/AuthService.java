package com.pranavjunare.Banking_System.service;

import com.pranavjunare.Banking_System.entity.*;
import com.pranavjunare.Banking_System.repo.*;
import com.pranavjunare.Banking_System.dto.*;
import com.pranavjunare.Banking_System.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserAccountRepository users;
    private final AdminAccountRepository admins;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final BankingService bankingService;

    public AuthService(UserAccountRepository users, AdminAccountRepository admins,
                       PasswordEncoder passwordEncoder, JwtService jwtService, BankingService bankingService) {
        this.users = users;
        this.admins = admins;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.bankingService = bankingService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request, String role) {
        String email = request.getEmail().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email) || admins.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        AppUser user = "ADMIN".equals(role)
                ? admins.save(new AdminAccount(request.getName().trim(), email, encodedPassword))
                : users.save(new UserAccount(request.getName().trim(), email, encodedPassword));
        if (user instanceof UserAccount customer) bankingService.openDefaultAccount(customer);
        return response(user);
    }

    public AuthResponse login(LoginRequest request, String requiredRole) {
        AppUser user = findByEmail(request.getEmail().trim(), requiredRole)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        return response(user);
    }

    public java.util.Optional<? extends AppUser> findByEmail(String email, String role) {
        return "ADMIN".equals(role) ? admins.findByEmailIgnoreCase(email) : users.findByEmailIgnoreCase(email);
    }

    private AuthResponse response(AppUser user) {
        return new AuthResponse(jwtService.generateToken(user), "Bearer", jwtService.getExpirationMs(),
                user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
