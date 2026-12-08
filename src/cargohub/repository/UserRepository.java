package cargohub.repository;

import cargohub.model.Admin;
import cargohub.model.ClientUser;
import cargohub.model.Logist;
import cargohub.model.Role;
import cargohub.model.User;
import cargohub.util.FileStore;
import cargohub.util.IdGenerator;
import cargohub.util.SeedData;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class UserRepository extends AbstractInMemoryRepository<User, String> {
    private static final UserRepository INSTANCE = new UserRepository();
    private static final String FILE = "data/users.txt";

    // Time-complexity improvement: a secondary index from email to user.
    // The old findByEmail() scanned every user (O(n) per login). The map makes
    // the common login lookup O(1) average. It is rebuilt on load and kept in
    // sync by save()/delete().
    private final Map<String, User> byEmail = new HashMap<>();

    private UserRepository() {
    }

    public static UserRepository getInstance() {
        return INSTANCE;
    }

    @Override
    protected String idOf(User entity) {
        return entity.getId();
    }

    @Override
    public String fileName() {
        return FILE;
    }

    @Override
    public void save(User entity) {
        super.save(entity);
        index(entity);
    }

    @Override
    public void delete(String id) {
        User existing = findById(id);
        super.delete(id);
        if (existing != null && existing.getEmail() != null) {
            byEmail.remove(normalise(existing.getEmail()));
        }
    }

    @Override
    public void load() throws IOException {
        // Reloading should not keep stale index entries from a previous run.
        store.clear();
        byEmail.clear();
        try {
            for (String line : FileStore.readLines(FILE)) {
                if (line.isBlank()) {
                    continue;
                }
                try {
                    User user = parse(line);
                    save(user); // save() also fills the email index
                    IdGenerator.noteExisting(user.getId());
                } catch (RuntimeException e) {
                    System.out.println("! Skipped bad line in " + FILE);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("> First run: seeding users (admin / logist / client)...");
            SeedData.seedUsers(this);
        }
        if (store.isEmpty()) {
            SeedData.seedUsers(this);
        }
    }

    private User parse(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 6) {
            throw new IllegalArgumentException("bad user record");
        }
        Role role;
        try {
            role = Role.valueOf(p[4]);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("bad role");
        }
        boolean mustChange = Boolean.parseBoolean(p[5]);
        return switch (role) {
            case ADMIN -> new Admin(p[0], p[1], p[2], p[3], mustChange);
            case LOGIST -> new Logist(p[0], p[1], p[2], p[3], mustChange);
            case CLIENT -> new ClientUser(p[0], p[1], p[2], p[3], mustChange);
        };
    }

    /**
     * O(1) average time with the email index. Returns null for a blank/unknown
     * email. If a user's email is ever edited, call {@link #reindex()} so the
     * map points at the new address.
     */
    public User findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return byEmail.get(normalise(email));
    }

    /** Rebuilds the email index from the store. O(n), used after bulk edits. */
    public void reindex() {
        byEmail.clear();
        for (User user : store.values()) {
            index(user);
        }
    }

    @Override
    public void persist() throws IOException {
        // Stream the lines instead of copying them into a list first, so the
        // auxiliary space stays O(1) rather than O(n).
        FileStore.writeEach(FILE, viewAll(), User::toLine);
    }

    private void index(User user) {
        if (user != null && user.getEmail() != null) {
            byEmail.put(normalise(user.getEmail()), user);
        }
    }

    private static String normalise(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}

/*
=====================================================================
TIME COMPLEXITY - UserRepository
=====================================================================
load()          : O(n * f) where n is the number of lines and f the number of
                  fields per line (6). split() and the switch are constant work
                  per line, so loading is linear in the file size.
parse(line)     : O(f) = O(1) because the field count is fixed.
findByEmail()   : O(1) average. This is the improved version: the class keeps
                  a HashMap from normalised email to User, built during save().
                  The old version looped over store.values() and compared every
                  email, which was O(n) on each login attempt.
save()          : O(1) average. One map put in the main store plus one put in
                  the email index.
delete()        : O(1) average. One lookup, one remove from each map.
reindex()       : O(n). It walks all users once and fills the index.
persist()       : O(n). writeEach() calls User.toLine() once per user.
Overall: the hot login lookup dropped from O(n) to O(1) average. Bulk load and
save remain O(n) because every record must be processed.

=====================================================================
SPACE COMPLEXITY - UserRepository
=====================================================================
Main storage    : O(n) User objects in the inherited map plus O(n) entries in
                  the email index. The index stores references, not copies, so
                  it adds a constant amount per user.
load()          : O(n) for the users plus O(b) for the temporary line list read
                  from the file.
findByEmail()   : O(1) auxiliary.
save()/delete() : O(1) auxiliary.
reindex()       : O(1) auxiliary (it reuses the existing map).
persist()       : O(1) auxiliary because writeEach() streams one line at a time.
Overall: O(n) space for users, plus O(n) for the index (a deliberate time/space
trade-off: a little extra memory to remove a repeated linear scan).
=====================================================================
*/
