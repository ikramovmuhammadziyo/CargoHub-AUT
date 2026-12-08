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

    /**
     * Serialises the client to one file line.
     * Time O(f) where f = 11 fields, which is O(1) because the field count is
     * fixed. The join allocates one string of O(line length) space.
     */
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

/*
=====================================================================
TIME COMPLEXITY - Client
=====================================================================
Getters / setters          : O(1). Each reads or writes one field; no loops.
Client(...)                : O(1). It copies references and sets two defaults.
toLine()                   : O(f) = O(1) for f = 11 fixed fields. String.join
                             walks the 11 values and the clean() helper scans
                             each field's characters, so the real cost is the
                             line length, which is bounded by the field sizes.
fromLine(line)             : O(f + L) where L is the line length. split() scans
                             the line once, then 11 field conversions happen,
                             each O(1) apart from the string parsing itself.
displayName()              : O(1). One blank check and one field read.
toString()                 : O(1) with respect to n (there is no n here); it
                             concatenates a constant number of fields.
Overall: every operation on a single Client is O(1) in the number of clients.
The string operations are linear in the record's own size, not in the size of
the client list. Searching/printing a list of clients is where O(n) appears
(see ClientService and ClientScreen).

=====================================================================
SPACE COMPLEXITY - Client
=====================================================================
Object fields              : O(1) per client: 11 references plus two Double /
                             Boolean wrappers. The actual characters in the
                             strings are O(record size), also constant-bounded.
Constructors               : O(1) auxiliary.
toLine()                   : O(L) auxiliary for the new line string, where L is
                             that record's line length. It does not depend on the
                             number of clients.
fromLine()                 : O(f) auxiliary for the String[] of 11 fields.
getters/setters/toString   : O(1) auxiliary.
Overall: one Client is O(1) space. A collection of n clients is O(n) because
each record contributes a constant amount of storage.
=====================================================================
*/
