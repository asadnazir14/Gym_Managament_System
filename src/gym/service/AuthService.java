package gym.service;

import gym.model.Role;

import java.util.Map;
import java.util.Optional;

/**
 * Role-based login. Demo accounts are hard-coded; a real deployment would
 * keep hashed passwords in the database.
 */
public class AuthService {

    private record Credential(String password, Role role) {
    }

    private final Map<String, Credential> users = Map.of(
            "admin", new Credential("admin123", Role.ADMIN),
            "trainer", new Credential("trainer123", Role.TRAINER));

    public Optional<Role> login(String username, String password) {
        Credential credential = users.get(username == null ? "" : username.trim().toLowerCase());
        if (credential != null && credential.password().equals(password)) {
            return Optional.of(credential.role());
        }
        return Optional.empty();
    }
}
