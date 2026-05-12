package com.nui.plant.identity;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UserRepository {
    private final List<User> users = List.of(
            new User("U-001", "operator",   "plant1234", "ONSHORE_OPERATOR", "Onshore Operator"),
            new User("U-002", "supervisor", "plant1234", "SUPERVISOR",       "Shift Supervisor"),
            new User("U-003", "admin",      "plant1234", "SYSTEM_ADMIN",     "System Admin")
    );

    public Optional<User> findByCredentials(String username, String password) {
        return users.stream()
                .filter(u -> u.username().equals(username) && u.password().equals(password))
                .findFirst();
    }

    public List<User.PublicView> listPublic() {
        return users.stream().map(User::toPublic).toList();
    }
}
