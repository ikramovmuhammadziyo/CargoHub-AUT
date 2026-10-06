package cargohub.model;

public class ClientUser extends User {
    public ClientUser(String id, String fullName, String email, String password) {
        super(id, fullName, email, password, Role.CLIENT, false);
    }

    public ClientUser(String id, String fullName, String email, String password, boolean mustChangePassword) {
        super(id, fullName, email, password, Role.CLIENT, mustChangePassword);
    }

    @Override
    public boolean canManageClients() {
        return false;
    }
}
