package com.blogger.blogger.security;

import com.blogger.blogger.model.User;
import com.blogger.blogger.repo.UserRepo;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepo userRepo;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (!StringUtils.hasText(auth) || !auth.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        String token = auth.substring(7);
        try {
            Jws<io.jsonwebtoken.Claims> jws = jwtService.parse(token);
            Claims c = jws.getBody();

            // Require an access token
            String typ = c.get("typ", String.class);
            if (!"access".equals(typ)) {
                chain.doFilter(request, response);
                return;
            }

            String userId = c.getSubject();
            User user = userRepo.findById(userId).orElse(null);
            if (user == null || !"ACTIVE".equals(user.getStatus())) {
                chain.doFilter(request, response);
                return;
            }

            // Extract roles as List or String
            List<SimpleGrantedAuthority> authorities = new ArrayList<>();
            Object rolesClaim = c.get("roles");
            if (rolesClaim instanceof List<?> list) {
                for (Object r : list) {
                    authorities.add(new SimpleGrantedAuthority(String.valueOf(r)));
                }
            } else if (rolesClaim instanceof String s) {
                authorities.add(new SimpleGrantedAuthority(s));
            }

            var authToken = new UsernamePasswordAuthenticationToken(user.getId(), null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authToken);

        } catch (Exception ignored) {
            // invalid/expired token -> remain unauthenticated
        }

        chain.doFilter(request, response);
    }
}
