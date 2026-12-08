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

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class ClientScreen extends AbstractScreen {
    private static final String[] HEADERS =
            {"ID", "Client", "Contact", "Outstanding", "Lang", "Status", "Since"};
    private static final boolean[] RIGHT_COLS = {false, false, false, true, false, false, false};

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
                // Space improvement: do not build a List<String[]> for the whole
                // table. The source is asked for one cell at a time, so only the
                // column widths are kept in memory.
                TablePrinter.print(HEADERS, new TablePrinter.TableSource() {
                    @Override
                    public int rowCount() {
                        return rows.size();
                    }

                    @Override
                    public String cell(int row, int column) {
                        return clientCell(rows.get(row), column);
                    }

                    @Override
                    public boolean rightAlign(int column) {
                        return RIGHT_COLS[column];
                    }
                });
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
        sb.append("[v] View  [s] Search  [f] Filter  [c] Clear  [b] Back");
        return sb.toString();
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

    private static String clientCell(Client c, int column) {
        // O(1) per cell: a switch and a field read. The substring only copies
        // at most 10 characters of the timestamp.
        return switch (column) {
            case 0 -> c.getId();
            case 1 -> c.displayName();
            case 2 -> c.getPhone() == null ? "-" : c.getPhone();
            case 3 -> TablePrinter.money(c.getOutstandingBalance());
            case 4 -> c.getLanguage() == null ? "-" : c.getLanguage().code();
            case 5 -> Boolean.TRUE.equals(c.getIsActive()) ? "active" : "inactive";
            case 6 -> c.getCreatedAt() == null ? "-"
                    : c.getCreatedAt().substring(0, Math.min(10, c.getCreatedAt().length()));
            default -> "";
        };
    }

    private static String value(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }
}

/*
=====================================================================
TIME COMPLEXITY - ClientScreen
=====================================================================
render()        : O(n * m + n * c) per loop iteration, where n is the number of
                  clients, m the average field length and c the number of
                  columns. search() scans and matches the clients (O(n * m)),
                  then the table prints n rows with c cells each (O(n * c)).
                  After printing, the method waits for input, which is O(1).
commands()      : O(1). It appends a fixed set of command labels.
changeFilter()  : O(1).
viewClient()    : O(1) average for the lookup + O(1) field printing.
editClient()    : O(1) average lookup, then form().
form()          : O(1) for the entered strings; create/update call persist(),
                  which is O(n). The try/catch blocks do not change the bound.
toggleActive()  : O(1) lookup + O(n) persist.
clientCell()    : O(1). A switch selects one field; money() is O(digits).
value()         : O(length of the string).
Overall: one screen refresh is O(n * (m + c)), dominated by scanning and
printing the client list. User actions that save data add the O(n) file write.

=====================================================================
SPACE COMPLEXITY - ClientScreen
=====================================================================
Fields (search/filter/user) : O(1).
render()        : O(n) for the search result list (n = visible clients) plus
                  O(c) for the TablePrinter width array. The improvement removed
                  the old O(n * c) List<String[]> that held every cell; now each
                  cell is produced on demand.
viewClient()    : O(1) auxiliary; it prints fields directly.
form()          : O(1) auxiliary for the entered values.
toggleActive()  : O(1) auxiliary.
Overall: O(n + c) auxiliary per refresh, where n is the result size. Before the
improvement it was O(n * c) because the whole table was materialised.
=====================================================================
*/
