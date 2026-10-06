package cargohub.model;

public abstract class User extends Person {
    private String email;
    private String password;
    private final Role role;
    private boolean mustChangePassword;

    protected User(String id, String fullName, String email, String password,
                   Role role, boolean mustChangePassword) {
        super(id, fullName);
        this.email = email;
        this.password = password;
        this.role = role;
        this.mustChangePassword = mustChangePassword;
    }

    public abstract boolean canManageClients();

    public boolean isStaff() {
        return role != Role.CLIENT;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    public void setMustChangePassword(boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }

    public String toLine() {
        return String.join("|",
                nullSafe(getId()), nullSafe(getFullName()), nullSafe(email),
                nullSafe(password), role.name(), String.valueOf(mustChangePassword));
    }

    protected static String nullSafe(String s) {
        return s == null ? "" : s.replace("|", "-").replace("\n", " ");
    }

    @Override
    public String toString() {
        return getFullName() + " <" + email + "> [" + role + "]";
    }
}
