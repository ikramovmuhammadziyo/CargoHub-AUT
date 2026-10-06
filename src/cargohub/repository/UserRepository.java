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
import java.util.ArrayList;
import java.util.List;

public final class UserRepository extends AbstractInMemoryRepository<User, String> {
    private static final UserRepository INSTANCE = new UserRepository();
    private static final String FILE = "data/users.txt";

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
    public void load() throws IOException {
        try {
            for (String line : FileStore.readLines(FILE)) {
                if (line.isBlank()) {
                    continue;
                }
                try {
                    User user = parse(line);
                    save(user);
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

    public User findByEmail(String email) {
        if (email == null) {
            return null;
        }
        for (User u : store.values()) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) {
                return u;
            }
        }
        return null;
    }

    @Override
    public void persist() throws IOException {
        List<String> lines = new ArrayList<>();
        for (User u : findAll()) {
            lines.add(u.toLine());
        }
        FileStore.writeLines(FILE, lines);
    }
}
