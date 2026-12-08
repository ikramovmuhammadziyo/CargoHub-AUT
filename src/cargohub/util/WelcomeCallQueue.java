package cargohub.util;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Welcome calls are FIFO: the client who registered first is called first.
 */
public final class WelcomeCallQueue {
    private static final WelcomeCallQueue INSTANCE = new WelcomeCallQueue();
    private final Queue<String> waiting = new LinkedList<>();

    private WelcomeCallQueue() {
    }

    public static WelcomeCallQueue get() {
        return INSTANCE;
    }

    public boolean offer(String clientLabel) {
        if (clientLabel == null || clientLabel.isBlank()) {
            return false;
        }
        return waiting.offer(clientLabel);
    }

    public String poll() {
        return waiting.poll();
    }

    public String peek() {
        return waiting.peek();
    }

    public boolean isEmpty() {
        return waiting.isEmpty();
    }

    public int size() {
        return waiting.size();
    }
}
