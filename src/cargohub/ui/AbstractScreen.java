package cargohub.ui;

public abstract class AbstractScreen {
    protected static final InputReader IN = new InputReader();

    public abstract void render();

    protected void printHeader(String title) {
        System.out.println("========================================");
        System.out.println("  " + title);
        System.out.println("========================================");
    }

    protected String prompt(String label) {
        System.out.print(label);
        return IN.readLine();
    }

    protected String promptDefault(String label, String defaultValue) {
        String value = prompt(label);
        return value.isEmpty() ? defaultValue : value;
    }

    public void showError(String message) {
        System.out.println("! " + message);
    }

    public void info(String message) {
        System.out.println("> " + message);
    }

    protected void pause() {
        System.out.print("Press ENTER to continue...");
        IN.readLine();
    }
}
