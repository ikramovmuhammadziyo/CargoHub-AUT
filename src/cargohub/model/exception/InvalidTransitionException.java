package cargohub.model.exception;

public class InvalidTransitionException extends CargoException {
    private final String from;
    private final String to;

    public InvalidTransitionException(String from, String to) {
        super("Illegal transition: " + from + " -> " + to);
        this.from = from;
        this.to = to;
    }

    public InvalidTransitionException(String message) {
        super(message);
        this.from = "";
        this.to = "";
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }
}
