package com.blogger.blogger.api.controller;

import com.blogger.blogger.api.dto.auth.LoginRequest;
import com.blogger.blogger.api.dto.auth.RegisterRequest;
import com.blogger.blogger.api.dto.auth.TokenPair;
import com.blogger.blogger.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService auth;

    @PostMapping("/register")
    public TokenPair register(@Valid @RequestBody RegisterRequest r) {
        return auth.register(r);
    }

    @PostMapping("/login")
    public TokenPair login(@Valid @RequestBody LoginRequest r) {
        return auth.login(r);
    }

    @PostMapping("/refresh")
    public TokenPair refresh(@RequestHeader("Authorization") String authz) {
        String token = authz != null && authz.startsWith("Bearer ") ? authz.substring(7) : "";
        return auth.refresh(token);
    }
}
