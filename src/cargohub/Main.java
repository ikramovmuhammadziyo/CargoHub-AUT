package cargohub;

import cargohub.model.Models.User;
import cargohub.model.exception.AuthException;
import cargohub.model.exception.ValidationException;
import cargohub.repository.ClientRepository;
import cargohub.repository.UserRepository;
import cargohub.service.AuthService;
import cargohub.ui.screens.LoginScreen;
import cargohub.ui.screens.MainMenu;
import cargohub.util.Session;

import java.io.IOException;
import java.io.UncheckedIOException;

public class Main {

    public static void main(String[] args) {
        boolean dataLoaded = false;
        try {
            loadAll();
            dataLoaded = true;
            boolean running = true;
            while (running) {
                User user = loginFlow();
                if (user == null) {
                    break;
                }
                MainMenu menu = new MainMenu(user);
                menu.render();
                if (menu.isQuitRequested()) {
                    running = false;
                } else {
                    AuthService.logout();
                }
            }
        } catch (UncheckedIOException e) {
            String cause = e.getCause() == null ? e.getMessage() : e.getCause().getMessage();
            System.out.println("! " + cause);
        } catch (IOException | NumberFormatException e) {
            System.out.println("! Error: " + e.getMessage());
        } finally {
            if (dataLoaded) {
                saveAll();
            }
            System.out.println("Goodbye.");
        }
    }

    private static User loginFlow() throws IOException {
        LoginScreen loginScreen = new LoginScreen();
        while (true) {
            loginScreen.render();
            if (loginScreen.isQuitRequested()) {
                return null;
            }
            try {
                AuthService.login(loginScreen.getEmail(), loginScreen.getPassword());
            } catch (AuthException | ValidationException e) {
                loginScreen.showError(e.getMessage());
                System.out.println();
                continue;
            }
            User user = Session.currentUser();
            while (user.isMustChangePassword()) {
                loginScreen.renderPasswordChange();
                try {
                    if (!loginScreen.getNewPassword().equals(loginScreen.getRepeatPassword())) {
                        loginScreen.showError("Passwords do not match.");
                        continue;
                    }
                    AuthService.changePassword(user, loginScreen.getNewPassword());
                    loginScreen.info("Password changed.");
                } catch (ValidationException e) {
                    loginScreen.showError(e.getMessage());
                }
            }
            return user;
        }
    }

    private static void loadAll() throws IOException {
        UserRepository.getInstance().load();
        ClientRepository.getInstance().load();
    }

    private static void saveAll() {
        try {
            UserRepository.getInstance().persist();
            ClientRepository.getInstance().persist();
            System.out.println("> Data saved to data\\");
        } catch (IOException e) {
            System.out.println("! Could not save data: " + e.getMessage());
        }
    }
}
