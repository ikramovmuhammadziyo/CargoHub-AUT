package cargohub.util;

import cargohub.model.Admin;
import cargohub.model.ClientUser;
import cargohub.model.Logist;
import cargohub.repository.UserRepository;

public final class SeedData {
    public static final String DEFAULT_PASSWORD = "Passw0rd!";

    /** Static array #1 — fixed demo accounts (length never grows). */
    public static final String[] SEEDED_EMAILS = {
            "admin@cargohub.uz",
            "logist@cargohub.uz",
            "client@test.com"
    };

    private SeedData() {
    }

    public static boolean isSeededEmail(String email) {
        if (email == null) {
            return false;
        }
        for (int i = 0; i < SEEDED_EMAILS.length; i++) {
            if (SEEDED_EMAILS[i].equalsIgnoreCase(email.trim())) {
                return true;
            }
        }
        return false;
    }

    public static String seededEmailAt(int index) {
        return SEEDED_EMAILS[index];
    }

    public static int seededCount() {
        return SEEDED_EMAILS.length;
    }

    public static void seedUsers(UserRepository repo) {
        repo.save(new Admin("U-0001", "Admin", seededEmailAt(0), DEFAULT_PASSWORD));
        repo.save(new Logist("U-0002", "Logist", seededEmailAt(1), DEFAULT_PASSWORD));
        repo.save(new ClientUser("U-0003", "Test Client", seededEmailAt(2), DEFAULT_PASSWORD));
        IdGenerator.noteExisting("U-0001");
        IdGenerator.noteExisting("U-0002");
        IdGenerator.noteExisting("U-0003");
    }
}
