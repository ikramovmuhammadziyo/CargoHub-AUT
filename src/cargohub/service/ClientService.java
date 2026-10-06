package cargohub.service;

import cargohub.model.Client;
import cargohub.model.CustomerType;
import cargohub.model.Language;
import cargohub.model.exception.NotFoundException;
import cargohub.model.exception.ValidationException;
import cargohub.repository.ClientRepository;
import cargohub.util.IdGenerator;
import cargohub.util.TimeUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ClientService {
    private ClientService() {
    }

    private static ClientRepository repo() {
        return ClientRepository.getInstance();
    }

    public static Client create(String fullName, String companyName, String phone, String email,
                                Language language, CustomerType type, Double creditLimit)
            throws ValidationException, IOException {
        if (fullName == null || fullName.isBlank()) {
            throw new ValidationException("Full name is required.");
        }
        if (phone == null || phone.isBlank()) {
            throw new ValidationException("Phone is required.");
        }
        Client client = new Client(IdGenerator.next("CL"), fullName.trim(),
                trim(companyName), type, phone.trim(), trim(email), language,
                creditLimit == null ? 0.0 : creditLimit, TimeUtil.now());
        repo().save(client);
        repo().persist();
        return client;
    }

    public static Client update(String id, String fullName, String companyName, String phone,
                                String email, Language language, CustomerType type, Double creditLimit)
            throws NotFoundException, ValidationException, IOException {
        Client client = get(id);
        if (fullName == null || fullName.isBlank()) {
            throw new ValidationException("Full name is required.");
        }
        if (phone == null || phone.isBlank()) {
            throw new ValidationException("Phone is required.");
        }
        client.setFullName(fullName.trim());
        client.setCompanyName(trim(companyName));
        client.setPhone(phone.trim());
        client.setEmail(trim(email));
        client.setLanguage(language);
        client.setCustomerType(type);
        client.setCreditLimit(creditLimit == null ? 0.0 : creditLimit);
        repo().persist();
        return client;
    }

    public static Client get(String id) throws NotFoundException {
        Client client = repo().findById(id == null ? "" : id.trim());
        if (client == null) {
            throw new NotFoundException("Client not found: " + id);
        }
        return client;
    }

    public static void setActive(Client client, boolean active) throws IOException {
        client.setIsActive(active);
        repo().persist();
    }

    public static List<Client> search(String query, String filter) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Client> result = new ArrayList<>();
        for (Client c : repo().findAll()) {
            if ("active".equals(filter) && !Boolean.TRUE.equals(c.getIsActive())) {
                continue;
            }
            if ("inactive".equals(filter) && Boolean.TRUE.equals(c.getIsActive())) {
                continue;
            }
            if (!q.isEmpty()
                    && !contains(c.getFullName(), q)
                    && !contains(c.getCompanyName(), q)
                    && !contains(c.getPhone(), q)
                    && !contains(c.getEmail(), q)) {
                continue;
            }
            result.add(c);
        }
        return result;
    }

    private static boolean contains(String value, String q) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(q);
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
