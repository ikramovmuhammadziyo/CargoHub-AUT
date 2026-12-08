package cargohub.repository;

import cargohub.model.Models.Client;
import cargohub.util.FileStore;
import cargohub.util.IdGenerator;

import java.io.FileNotFoundException;
import java.io.IOException;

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
        // Improvement: stream each client line to the file instead of building
        // a full List<String> first. Time is still O(n); auxiliary space is O(1).
        FileStore.writeEach(FILE, viewAll(), Client::toLine);
    }
}

/*
=====================================================================
TIME COMPLEXITY - ClientRepository
=====================================================================
load()     : O(n * f) where n is the number of saved lines and f is the number
             of fields per line (11). split() and the field assignments each
             cost O(f), so the whole load is linear in the file size. A bad line
             is caught and skipped, which does not change the bound.
persist()  : O(n). writeEach() calls Client.toLine() once per client and writes
             it; toLine() joins 11 fields, a constant amount of work.
idOf()     : O(1). It just returns a field.
fileName() : O(1).
Overall: load and save are O(n), and individual lookups inherited from the
abstract repository are O(1) average.

=====================================================================
SPACE COMPLEXITY - ClientRepository
=====================================================================
Main storage : O(n) Client objects in the inherited LinkedHashMap.
load()       : O(n) for the parsed clients plus O(b) for the temporary list of
               lines returned by FileStore.readLines().
persist()    : O(1) auxiliary with respect to n. The new writeEach() path writes
               one line at a time; the old path built an O(n) List<String>.
Overall: O(n) for the loaded data, O(1) extra for saving.
=====================================================================
*/
