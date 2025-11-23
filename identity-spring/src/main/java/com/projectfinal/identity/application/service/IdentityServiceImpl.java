package com.projectfinal.identity.application.service;

import com.projectfinal.identity.application.dto.*;
import com.projectfinal.identity.domain.IUserAccountRepository;
import com.projectfinal.identity.domain.UserAccount;
import com.projectfinal.identity.infrastructure.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IdentityServiceImpl {

    private final IUserAccountRepository repository;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public SignupResponse signup(SignupRequest request) {
        UserAccount user = new UserAccount();
        user.setUsername(request.getUsername());
        user.setPassword(encoder.encode(request.getPassword()));

        UserAccount saved = repository.save(user);

        SignupResponse response = new SignupResponse();
        response.setId(saved.getId());
        response.setUsername(saved.getUsername());
        response.setMessage("User created successfully");
        return response;
    }

    public LoginResponse login(LoginRequest request) {
        UserAccount user = repository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!encoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtService.generateToken(user.getUsername());

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        return response;
    }
}
