package com.nui.plant.identity;

import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationService auth;
    private final UserRepository users;

    public AuthController(AuthenticationService auth, UserRepository users) {
        this.auth = auth;
        this.users = users;
    }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest req) {
        return auth.login(req.username(), req.password());
    }

    @GetMapping("/users/demo-list")
    public List<User.PublicView> demoList() {
        return users.listPublic();
    }
}
