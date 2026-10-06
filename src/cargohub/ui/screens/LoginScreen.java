package cargohub.ui.screens;

import cargohub.ui.AbstractScreen;

public class LoginScreen extends AbstractScreen {
    private String email = "";
    private String password = "";
    private String newPassword = "";
    private String repeatPassword = "";
    private boolean quitRequested = false;

    @Override
    public void render() {
        quitRequested = false;
        printHeader("CargoHub - Sign in");
        email = prompt("Email:    ");
        if ("q".equalsIgnoreCase(email) || "quit".equalsIgnoreCase(email)) {
            quitRequested = true;
            return;
        }
        System.out.print("Password: ");
        password = IN.readPassword();
    }

    public void renderPasswordChange() {
        printHeader("Change your password");
        System.out.println(" First login: you must set a new password (min 8 chars).");
        System.out.print(" New password: ");
        newPassword = IN.readPassword();
        System.out.print(" Repeat:      ");
        repeatPassword = IN.readPassword();
        System.out.println();
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public String getRepeatPassword() {
        return repeatPassword;
    }

    public boolean isQuitRequested() {
        return quitRequested;
    }
}
