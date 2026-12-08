package cargohub.service;

import cargohub.model.Models.Client;
import cargohub.model.Models.CustomerType;
import cargohub.model.Models.Language;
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

    /**
     * Creates a client after validating the required fields.
     * Time: O(1) for the validation and save, plus the fixed cost of writing
     * the whole client file on persist, so one create is O(n) overall.
     */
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

    /**
     * Updates an existing client. The record lookup is O(1) average; the file
     * rewrite is O(n), where n is the number of clients.
     */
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

    /** O(1) average thanks to the repository's hash map. */
    public static Client get(String id) throws NotFoundException {
        Client client = repo().findById(id == null ? "" : id.trim());
        if (client == null) {
            throw new NotFoundException("Client not found: " + id);
        }
        return client;
    }

    /** O(1) lookup + O(n) file rewrite. */
    public static void setActive(Client client, boolean active) throws IOException {
        client.setIsActive(active);
        repo().persist();
    }

    /**
     * Filters and searches the client list.
     *
     * <p>Time: O(n * m) in the worst case, where n is the number of clients and
     * m is the average length of the four searchable fields. Each client is
     * visited once and a few toLowerCase/contains calls are made.</p>
     *
     * <p>Space: O(k) for the result list (k = matches). The viewAll() call is
     * O(1) auxiliary, which replaces the old O(n) copy from findAll().</p>
     */
    public static List<Client> search(String query, String filter) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Client> result = new ArrayList<>();
        // viewAll() is a live read-only view; no O(n) copy is allocated here.
        for (Client c : repo().viewAll()) {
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

/*
=====================================================================
TIME COMPLEXITY - ClientService
=====================================================================
create()        : O(n). Validation and the id lookup are O(1); persist()
                  rewrites the client file, which visits all n clients.
update()        : O(n). get() is O(1) average, then persist() is O(n).
get()           : O(1) average. findById() is a hash-map lookup; the string
                  trim is O(id length), a constant.
setActive()     : O(n) because of persist().
search()        : O(n * m). The loop visits every client once (n) and, for each
                  one, up to four fields are lower-cased and substring-searched
                  (m = average field length). The active/inactive filter checks
                  are O(1) per client. If the searched text grows with the list
                  (m ~ n) the same loop becomes O(n^2), so the honest general
                  form is O(n * m).
contains()      : O(m) for toLowerCase + contains.
trim()          : O(length of the string).
Overall: CRUD operations are dominated by the O(n) file save. Search is O(n*m)
because it is a linear scan with string matching, which is normal for a small
in-memory list.

=====================================================================
SPACE COMPLEXITY - ClientService
=====================================================================
create/update   : O(1) auxiliary for the service itself. The Client object is
                  O(1) and persist() streams lines instead of building a list.
get()           : O(1) auxiliary.
setActive()     : O(1) auxiliary.
search()        : O(k) auxiliary for the result list, where k is the number of
                  matches (k <= n). The loop uses viewAll(), so it does not copy
                  the whole client list. The old findAll() version added an
                  unnecessary O(n) list.
contains()      : O(m) for the lower-cased copy of one field.
Overall: O(k) for a search, O(1) for the other operations (apart from the
objects that are already stored in the repository).
=====================================================================
*/
