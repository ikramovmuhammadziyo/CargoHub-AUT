package cargohub.service;

import cargohub.model.Models.User;
import cargohub.model.exception.AuthException;
import cargohub.model.exception.ValidationException;
import cargohub.repository.UserRepository;
import cargohub.util.Session;

import java.io.IOException;

public final class AuthService {
    private AuthService() {
    }

    public static User login(String email, String password) throws AuthException, ValidationException {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new ValidationException("Email and password are required.");
        }
        User user = UserRepository.getInstance().findByEmail(email);
        if (user == null || !password.equals(user.getPassword())) {
            throw new AuthException("Invalid email or password.");
        }
        Session.login(user);
        return user;
    }

    public static void logout() {
        Session.logout();
    }

    public static void changePassword(User user, String newPassword) throws ValidationException, IOException {
        if (newPassword == null || newPassword.length() < 8) {
            throw new ValidationException("Password must be at least 8 characters.");
        }
        user.setPassword(newPassword);
        user.setMustChangePassword(false);
        UserRepository.getInstance().persist();
    }
}
