package cargohub.util;

import cargohub.model.User;

public final class Session {
    private static User currentUser;

    private Session() {
    }

    public static void login(User user) {
        currentUser = user;
    }

    public static void logout() {
        if (currentUser != null) {
            AuditLog.get().addLast("Logout " + currentUser.getEmail());
        }
        currentUser = null;
    }

    public static User currentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
