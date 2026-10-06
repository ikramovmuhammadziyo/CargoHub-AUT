package cargohub.repository;

import cargohub.model.Client;
import cargohub.util.FileStore;
import cargohub.util.IdGenerator;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class ClientRepository extends AbstractInMemoryRepository<Client, String> {
    private static final ClientRepository INSTANCE = new ClientRepository();
    private static final String FILE = "data/clients.txt";

    private ClientRepository() {
    }

    public static ClientRepository getInstance() {
        return INSTANCE;
    }

    @Override
    protected String idOf(Client entity) {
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
                    Client client = new Client();
                    client.fromLine(line);
                    save(client);
                    IdGenerator.noteExisting(client.getId());
                } catch (RuntimeException e) {
                    System.out.println("! Skipped bad line in " + FILE);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("> No clients file yet - client list starts empty.");
        }
    }

    @Override
    public void persist() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Client c : findAll()) {
            lines.add(c.toLine());
        }
        FileStore.writeLines(FILE, lines);
    }
}
