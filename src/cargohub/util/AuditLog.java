package cargohub.util;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Audit trail is a deque: critical events are inserted at the front so staff see them first,
 * everyday events append at the back. Oldest entries can be archived from the front.
 */
public final class AuditLog {
    private static final AuditLog INSTANCE = new AuditLog();
    private final Deque<String> events = new ArrayDeque<>();

    private AuditLog() {
    }

    public static AuditLog get() {
        return INSTANCE;
    }

    public void addFirst(String event) {
        events.addFirst(stamp("CRITICAL", event));
    }

    public void addLast(String event) {
        events.addLast(stamp("INFO", event));
    }

    public String pollFirst() {
        return events.pollFirst();
    }

    public String peekLast() {
        return events.peekLast();
    }

    public String peekFirst() {
        return events.peekFirst();
    }

    public boolean isEmpty() {
        return events.isEmpty();
    }

    public int size() {
        return events.size();
    }

    public Deque<String> snapshot() {
        return new ArrayDeque<>(events);
    }

    private static String stamp(String level, String event) {
        return TimeUtil.now() + " [" + level + "] " + event;
    }
}
