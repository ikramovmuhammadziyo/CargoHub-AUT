package cargohub.util;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Failed logins are FIFO: the earliest attempt is reviewed first (security desk).
 */
public final class FailedLoginQueue {
    private static final FailedLoginQueue INSTANCE = new FailedLoginQueue();
    private final Queue<String> attempts = new LinkedList<>();

    private FailedLoginQueue() {
    }

    public static FailedLoginQueue get() {
        return INSTANCE;
    }

    public boolean offer(String email) {
        String label = (email == null || email.isBlank() ? "(blank)" : email.trim())
                + " @ " + TimeUtil.now();
        return attempts.offer(label);
    }

    public String poll() {
        return attempts.poll();
    }

    public String peek() {
        return attempts.peek();
    }

    public boolean isEmpty() {
        return attempts.isEmpty();
    }

    public int size() {
        return attempts.size();
    }
}
