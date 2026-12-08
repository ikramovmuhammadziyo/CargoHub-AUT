package cargohub.model;

import cargohub.repository.Persistable;

public class Client implements Persistable {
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

    public Client copy() {
        Client copy = new Client(id, fullName, companyName, customerType, phone, email,
                language, creditLimit, createdAt);
        copy.setIsActive(isActive);
        copy.setOutstandingBalance(outstandingBalance);
        return copy;
    }

    public void restoreFrom(Client src) {
        this.fullName = src.fullName;
        this.companyName = src.companyName;
        this.customerType = src.customerType;
        this.phone = src.phone;
        this.email = src.email;
        this.language = src.language;
        this.isActive = src.isActive;
        this.creditLimit = src.creditLimit;
        this.outstandingBalance = src.outstandingBalance;
        this.createdAt = src.createdAt;
    }

    public String displayName() {
        return companyName != null && !companyName.isBlank() ? companyName : fullName;
    }

    @Override
    public String toString() {
        return id + " " + displayName() + " (" + (phone == null ? "-" : phone) + ")"
                + (Boolean.TRUE.equals(isActive) ? "" : " [inactive]");
    }
}
