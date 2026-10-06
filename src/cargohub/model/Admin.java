package cargohub.model;

public class Admin extends User {
    public Admin(String id, String fullName, String email, String password) {
        super(id, fullName, email, password, Role.ADMIN, false);
    }

    public Admin(String id, String fullName, String email, String password, boolean mustChangePassword) {
        super(id, fullName, email, password, Role.ADMIN, mustChangePassword);
    }

    @Override
    public boolean canManageClients() {
        return true;
    }
}
