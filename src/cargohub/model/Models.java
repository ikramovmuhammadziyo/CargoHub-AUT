package cargohub.model;

import cargohub.model.exception.ValidationException;
import cargohub.repository.Persistable;

import java.util.Locale;


public final class Models {

    private Models() {
    }



    public enum Role {
        ADMIN,
        LOGIST,
        CLIENT
    }

    public enum CustomerType {
        B2B,
        B2C;

        /** Parses user input, defaulting to B2C. O(1) time and space. */
        public static CustomerType parse(String raw) throws ValidationException {
            if (raw == null || raw.isBlank()) {
                return B2C;
            }
            try {
                return valueOf(raw.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                throw new ValidationException("Type must be b2b or b2c.");
            }
        }
    }

    public enum Language {
        UZ,
        RU,
        EN;

        /** Parses user input, defaulting to RU. O(1) time and space. */
        public static Language parse(String raw) throws ValidationException {
            if (raw == null || raw.isBlank()) {
                return RU;
            }
            try {
                return valueOf(raw.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                throw new ValidationException("Language must be uz, ru or en.");
            }
        }

        public String code() {
            return name().toLowerCase(Locale.ROOT);
        }
    }


    public static class Person {
        private String id;
        private String fullName;

        public Person(String id, String fullName) {
            this.id = id;
            this.fullName = fullName;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        @Override
        public String toString() {
            return id + " " + fullName;
        }
    }

    public abstract static class User extends Person {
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

    public static class Admin extends User {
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

    public static class Logist extends User {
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

    public static class ClientUser extends User {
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



    public static class Client implements Persistable {
        private String id;
        private String fullName;
        private String companyName;
        private CustomerType customerType;
        private String phone;
        private String email;
        private Language language;
        private Boolean isActive;
        private Double creditLimit;
        private Double outstandingBalance;
        private String createdAt;

        public Client() {
        }

        public Client(String id, String fullName, String companyName, CustomerType customerType,
                      String phone, String email, Language language, Double creditLimit, String createdAt) {
            this.id = id;
            this.fullName = fullName;
            this.companyName = companyName;
            this.customerType = customerType;
            this.phone = phone;
            this.email = email;
            this.language = language;
            this.creditLimit = creditLimit;
            this.createdAt = createdAt;
            this.isActive = Boolean.TRUE;
            this.outstandingBalance = 0.0;
        }


        @Override
        public String toLine() {
            return String.join("|",
                    clean(id), clean(fullName), clean(companyName),
                    customerType == null ? "" : customerType.name(),
                    clean(phone), clean(email),
                    language == null ? "" : language.name(),
                    String.valueOf(Boolean.TRUE.equals(isActive)),
                    String.valueOf(creditLimit == null ? 0.0 : creditLimit),
                    String.valueOf(outstandingBalance == null ? 0.0 : outstandingBalance),
                    clean(createdAt));
        }

        /**
         * Rebuilds the client from one saved line.
         * Time O(f) for split + assignments, so O(1) for a fixed 11-field record.
         * Space O(f) for the temporary array of field strings.
         */
        @Override
        public void fromLine(String line) {
            String[] p = line.split("\\|", -1);
            if (p.length < 11) {
                throw new IllegalArgumentException("bad client record: " + line);
            }
            this.id = p[0];
            this.fullName = p[1];
            this.companyName = p[2];
            this.customerType = CustomerType.valueOf(p[3].isBlank() ? "B2C" : p[3]);
            this.phone = p[4];
            this.email = p[5];
            this.language = p[6].isBlank() ? Language.RU : Language.valueOf(p[6]);
            this.isActive = Boolean.parseBoolean(p[7]);
            this.creditLimit = Double.parseDouble(p[8]);
            this.outstandingBalance = Double.parseDouble(p[9]);
            this.createdAt = p[10];
        }

        @Override
        public String fileName() {
            return "data/clients.txt";
        }

        private static String clean(String s) {
            return s == null ? "" : s.replace("|", "-").replace("\n", " ");
        }

        public String getId() {
            return id;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        public String getCompanyName() {
            return companyName;
        }

        public void setCompanyName(String companyName) {
            this.companyName = companyName;
        }

        public CustomerType getCustomerType() {
            return customerType;
        }

        public void setCustomerType(CustomerType customerType) {
            this.customerType = customerType;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public Language getLanguage() {
            return language;
        }

        public void setLanguage(Language language) {
            this.language = language;
        }

        public Boolean getIsActive() {
            return isActive;
        }

        public void setIsActive(Boolean active) {
            isActive = active;
        }

        public Double getCreditLimit() {
            return creditLimit;
        }

        public void setCreditLimit(Double creditLimit) {
            this.creditLimit = creditLimit;
        }

        public Double getOutstandingBalance() {
            return outstandingBalance;
        }

        public void setOutstandingBalance(Double outstandingBalance) {
            this.outstandingBalance = outstandingBalance;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        /** O(1): one null/blank check and one field read. */
        public String displayName() {
            return companyName != null && !companyName.isBlank() ? companyName : fullName;
        }

        /** O(1): builds a short string from fields already in memory. */
        @Override
        public String toString() {
            return id + " " + displayName() + " (" + (phone == null ? "-" : phone) + ")"
                    + (Boolean.TRUE.equals(isActive) ? "" : " [inactive]");
        }
    }
}


