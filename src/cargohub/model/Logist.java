package cargohub.model;

public class Logist extends User {
    public Logist(String id, String fullName, String email, String password) {
        super(id, fullName, email, password, Role.LOGIST, false);
    }

    public Logist(String id, String fullName, String email, String password, boolean mustChangePassword) {
        super(id, fullName, email, password, Role.LOGIST, mustChangePassword);
    }

    @Override
    public boolean canManageClients() {
        return false;
    }
}
