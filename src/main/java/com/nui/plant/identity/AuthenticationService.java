package com.nui.plant.identity;

import com.nui.plant.config.JwtTokenService;
import com.nui.plant.shared.DomainException;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthenticationService {
    private final UserRepository users;
    private final JwtTokenService tokens;

    public AuthenticationService(UserRepository users, JwtTokenService tokens) {
        this.users = users;
        this.tokens = tokens;
    }

    public Map<String, Object> login(String username, String password) {
        User u = users.findByCredentials(username, password)
                .orElseThrow(() -> new DomainException("AUTH_FAILED", "Invalid credentials",
                        org.springframework.http.HttpStatus.UNAUTHORIZED));
        String token = tokens.issue(u.id(), u.username(), u.role(), u.displayName());
        return Map.of("token", token, "user", u.toPublic());
    }
}
