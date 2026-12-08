package cargohub.ui.screens;

import cargohub.model.Client;
import cargohub.model.CustomerType;
import cargohub.model.Language;
import cargohub.model.User;
import cargohub.model.exception.NotFoundException;
import cargohub.model.exception.ValidationException;
import cargohub.service.ClientService;
import cargohub.ui.AbstractScreen;
import cargohub.ui.TablePrinter;
import cargohub.util.RecentClientStack;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ClientScreen extends AbstractScreen {
    /** Static array #2 — table columns are fixed at compile time. */
    private static final String[] HEADERS =
            {"ID", "Client", "Contact", "Outstanding", "Lang", "Status", "Since"};
    private static final boolean[] RIGHT_COLS = {false, false, false, true, false, false, false};

    public static int headerIndex(String name) {
        for (int i = 0; i < HEADERS.length; i++) {
            if (HEADERS[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    public static int headerCount() {
        return HEADERS.length;
    }

    public static String headerAt(int index) {
        return HEADERS[index];
    }

    private final User user;
    private String search = "";
    private String filter = "all";

    public ClientScreen(User user) {
        this.user = user;
    }

    @Override
    public void render() {
        while (true) {
            printHeader("Clients");
            List<Client> rows = ClientService.search(search, filter);
            if (rows.isEmpty()) {
                if (!search.isEmpty() || !"all".equals(filter)) {
                    System.out.println(" Try clearing the search or filter.");
                } else {
                    System.out.println(" No clients yet - create your first one with [n].");
                }
            } else {
                List<String[]> table = new ArrayList<>();
                for (Client c : rows) {
                    table.add(new String[]{
                            c.getId(),
                            c.displayName(),
                            c.getPhone() == null ? "-" : c.getPhone(),
                            TablePrinter.money(c.getOutstandingBalance()),
                            c.getLanguage() == null ? "-" : c.getLanguage().code(),
                            Boolean.TRUE.equals(c.getIsActive()) ? "active" : "inactive",
                            c.getCreatedAt() == null ? "-" : c.getCreatedAt().substring(0, Math.min(10, c.getCreatedAt().length()))
                    });
                }
                TablePrinter.print(HEADERS, table, RIGHT_COLS);
                System.out.println(" " + rows.size() + " client(s)"
                        + (search.isEmpty() ? "" : "  search: \"" + search + "\"")
                        + ("all".equals(filter) ? "" : "  filter: " + filter));
            }
            System.out.println(commands());
            String cmd = prompt("> ");
            switch (cmd.toLowerCase(Locale.ROOT)) {
                case "n" -> {
                    if (!user.canManageClients()) {
                        showError("Access denied: read-only role.");
                    } else {
                        form(null);
                    }
                }
                case "e" -> {
                    if (!user.canManageClients()) {
                        showError("Access denied: read-only role.");
                    } else {
                        editClient();
                    }
                }
                case "d" -> {
                    if (!user.canManageClients()) {
                        showError("Access denied: read-only role.");
                    } else {
                        toggleActive();
                    }
                }
                case "v" -> viewClient();
                case "u" -> undoEdit();
                case "h" -> reopenLastViewed();
                case "w" -> nextWelcomeCall();
                case "x" -> nextDispatch();
                case "s" -> {
                    search = prompt("Search (name, phone or email): ");
                }
                case "f" -> changeFilter();
                case "c" -> {
                    search = "";
                    filter = "all";
                }
                case "b" -> {
                    return;
                }
                default -> showError("Unknown option.");
            }
        }
    }

    private String commands() {
        StringBuilder sb = new StringBuilder(" ");
        if (user.canManageClients()) {
            sb.append("[n] New  [e] Edit  [d] Toggle active  ");
        }
        sb.append("[v] View  [u] Undo  [h] Last viewed  [w] Welcome call  [x] Dispatch  ");
        sb.append("[s] Search  [f] Filter  [c] Clear  [b] Back");
        return sb.toString();
    }

    private void undoEdit() {
        try {
            Client restored = ClientService.undoLastEdit();
            if (restored == null) {
                info("Nothing to undo (stack is empty).");
            } else {
                info("Undid last edit on " + restored.getId() + " " + restored.displayName() + ".");
            }
        } catch (IOException e) {
            showError("Could not write data file: " + e.getMessage());
        }
        pause();
    }

    private void reopenLastViewed() {
        RecentClientStack history = RecentClientStack.get();
        if (history.empty()) {
            info("No recently viewed clients.");
            pause();
            return;
        }
        String id = history.pop();
        try {
            Client c = ClientService.get(id);
            info("Reopened last viewed: " + c);
        } catch (NotFoundException e) {
            showError(e.getMessage());
        }
        pause();
    }

    private void nextWelcomeCall() {
        String next = ClientService.processNextWelcomeCall();
        if (next == null) {
            info("Welcome-call queue is empty.");
        } else {
            info("Calling next new client: " + next);
        }
        pause();
    }

    private void nextDispatch() {
        String next = ClientService.dispatchNextJob();
        if (next == null) {
            info("Dispatch board is empty.");
        } else {
            info("Warehouse takes next job: " + next);
        }
        pause();
    }

    private void changeFilter() {
        String value = prompt("Filter [all|active|inactive]: ").toLowerCase(Locale.ROOT);
        if (value.equals("all") || value.equals("active") || value.equals("inactive")) {
            filter = value;
        } else if (value.isEmpty()) {
            filter = "all";
        } else {
            showError("Filter must be all, active or inactive.");
        }
    }

    private void viewClient() {
        try {
            String id = prompt("Client id: ");
            Client c = ClientService.get(id);
            RecentClientStack.get().push(c.getId());
            printHeader(c.displayName() + " (" + c.getId() + ")");
            System.out.println(" Full name   : " + value(c.getFullName()));
            System.out.println(" Company     : " + value(c.getCompanyName()));
            System.out.println(" Type        : " + (c.getCustomerType() == null ? "-" : c.getCustomerType()));
            System.out.println(" Phone       : " + value(c.getPhone()));
            System.out.println(" Email       : " + value(c.getEmail()));
            System.out.println(" Language    : " + (c.getLanguage() == null ? "-" : c.getLanguage().code()));
            System.out.println(" Status      : " + (Boolean.TRUE.equals(c.getIsActive()) ? "active" : "inactive"));
            System.out.println(" Credit limit: " + TablePrinter.money(c.getCreditLimit()));
            System.out.println(" Outstanding : " + TablePrinter.money(c.getOutstandingBalance()));
            System.out.println(" Since       : " + value(c.getCreatedAt()));
        } catch (NotFoundException e) {
            showError(e.getMessage());
        }
        pause();
    }

    private void editClient() {
        try {
            String id = prompt("Client id to edit: ");
            form(ClientService.get(id));
        } catch (NotFoundException e) {
            showError(e.getMessage());
            pause();
        }
    }

    private void form(Client existing) {
        try {
            boolean edit = existing != null;
            printHeader(edit ? "Edit " + existing.getFullName() : "New client");
            String fullName = promptDefault(" Full name * : ",
                    edit ? existing.getFullName() : "");
            String company = promptDefault(" Company     : ",
                    edit ? value(existing.getCompanyName()) : "");
            String phone = promptDefault(" Phone *     : ",
                    edit ? value(existing.getPhone()) : "");
            String email = promptDefault(" Email       : ",
                    edit ? value(existing.getEmail()) : "");
            String langRaw = promptDefault(" Language [uz|ru|en]: ",
                    edit && existing.getLanguage() != null ? existing.getLanguage().code() : "");
            String typeRaw = promptDefault(" Type [b2b|b2c]     : ",
                    edit && existing.getCustomerType() != null
                            ? existing.getCustomerType().name().toLowerCase(Locale.ROOT) : "");
            String creditRaw = promptDefault(" Credit limit       : ",
                    edit && existing.getCreditLimit() != null
                            ? String.valueOf(existing.getCreditLimit().longValue()) : "");
            Double creditLimit = creditRaw.isBlank() ? 0.0 : Double.parseDouble(creditRaw.trim());
            Language language = Language.parse(langRaw);
            CustomerType type = CustomerType.parse(typeRaw);
            if (existing == null) {
                Client created = ClientService.create(fullName, company, phone, email,
                        language, type, creditLimit);
                info("Client created: " + created.getId());
            } else {
                ClientService.update(existing.getId(), fullName, company, phone, email,
                        language, type, creditLimit);
                info("Client saved.");
            }
        } catch (NotFoundException e) {
            showError(e.getMessage());
        } catch (ValidationException e) {
            showError(e.getMessage());
        } catch (NumberFormatException e) {
            showError("Credit limit is not a number: " + e.getMessage());
        } catch (IOException e) {
            showError("Could not write data file: " + e.getMessage());
        }
        pause();
    }

    private void toggleActive() {
        try {
            String id = prompt("Client id: ");
            Client c = ClientService.get(id);
            boolean newState = !Boolean.TRUE.equals(c.getIsActive());
            ClientService.setActive(c, newState);
            info("Client " + c.getId() + " is now " + (newState ? "active" : "inactive") + ".");
        } catch (NotFoundException e) {
            showError(e.getMessage());
        } catch (IOException e) {
            showError("Could not write data file: " + e.getMessage());
        }
        pause();
    }

    private static String value(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }
}
