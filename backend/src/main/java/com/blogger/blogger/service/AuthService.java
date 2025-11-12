package com.blogger.blogger.service;

import com.blogger.blogger.api.dto.auth.LoginRequest;
import com.blogger.blogger.api.dto.auth.RegisterRequest;
import com.blogger.blogger.api.dto.auth.TokenPair;
import com.blogger.blogger.model.User;
import com.blogger.blogger.repo.UserRepo;
import com.blogger.blogger.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepo users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public TokenPair register(RegisterRequest r) {
        users.findByEmail(r.getEmail()).ifPresent(u -> {
            throw new IllegalArgumentException("Email already registered");
        });
        var user = User.builder()
                .email(r.getEmail())
                .passwordHash(encoder.encode(r.getPassword()))
                .name(r.getName())
                .build();
        users.save(user);
        return tokensFor(user);
    }

    public TokenPair login(LoginRequest r) {
        var user = users.findByEmail(r.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!encoder.matches(r.getPassword(), user.getPasswordHash()))
            throw new IllegalArgumentException("Invalid credentials");
        return tokensFor(user);
    }

    public TokenPair refresh(String refreshToken) {
        var claims = jwt.parse(refreshToken).getBody();
        if (!"refresh".equals(claims.get("typ")))
            throw new IllegalArgumentException("Not a refresh token");
        var userId = claims.getSubject();
        var user = users.findById(userId).orElseThrow();
        return tokensFor(user);
    }

    private TokenPair tokensFor(User user) {
        var roles = user.getRoles().toArray(String[]::new);
        var access = jwt.createAccessToken(user.getId(), user.getEmail(), roles);
        var refresh = jwt.createRefreshToken(user.getId());
        return new TokenPair(access, refresh);
    }
}
