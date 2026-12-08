package cargohub.util;

import cargohub.model.Models.Admin;
import cargohub.model.Models.ClientUser;
import cargohub.model.Models.Logist;
import cargohub.repository.UserRepository;

public final class SeedData {
    public static final String DEFAULT_PASSWORD = "Passw0rd!";

    private SeedData() {
    }

    public static void seedUsers(UserRepository repo) {
        repo.save(new Admin("U-0001", "Admin", "admin@cargohub.uz", DEFAULT_PASSWORD));
        repo.save(new Logist("U-0002", "Logist", "logist@cargohub.uz", DEFAULT_PASSWORD));
        repo.save(new ClientUser("U-0003", "Test Client", "client@test.com", DEFAULT_PASSWORD));
        IdGenerator.noteExisting("U-0001");
        IdGenerator.noteExisting("U-0002");
        IdGenerator.noteExisting("U-0003");
    }
}
