package cargohub.ui.screens;

import cargohub.model.Models.User;
import cargohub.ui.AbstractScreen;
import cargohub.util.CargoCollections;

public class MainMenu extends AbstractScreen {
    private final User user;
    private boolean quitRequested = false;

    public MainMenu(User user) {
        this.user = user;
    }

    @Override
    public void render() {
        while (true) {
            printHeader("CargoHub - " + user.getRole() + " (" + user.getEmail() + ")");
            if (user.isStaff()) {
                System.out.println(" [c] Clients");
            } else {
                System.out.println(" (client modules arrive with Shipments - Phase 1)");
            }
            System.out.println(" [p] My profile");
            System.out.println(" [t] Data structures demo");
            System.out.println("------------------------");
            System.out.println(" [l] Log out    [q] Quit");
            String cmd = prompt("> ");
            switch (cmd.toLowerCase()) {
                case "c" -> {
                    if (!user.isStaff()) {
                        showError("Unknown option.");
                        continue;
                    }
                    AbstractScreen screen = new ClientScreen(user);
                    screen.render();
                }
                case "p" -> showProfile();
                case "t" -> {
                    CargoCollections.demoAll();
                    pause();
                }
                case "l" -> {
                    return;
                }
                case "q" -> {
                    quitRequested = true;
                    return;
                }
                default -> showError("Unknown option.");
            }
        }
    }

    private void showProfile() {
        printHeader("My profile");
        System.out.println(" ID        : " + user.getId());
        System.out.println(" Name      : " + user.getFullName());
        System.out.println(" Email     : " + user.getEmail());
        System.out.println(" Role      : " + user.getRole());
        System.out.println(" Can manage clients: " + user.canManageClients());
        pause();
    }

    public boolean isQuitRequested() {
        return quitRequested;
    }
}
