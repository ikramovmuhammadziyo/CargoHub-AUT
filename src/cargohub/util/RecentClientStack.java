package cargohub.util;

import java.util.Stack;

/**
 * Recently viewed clients are LIFO: Back should reopen the client you looked at last.
 */
public final class RecentClientStack {
    private static final RecentClientStack INSTANCE = new RecentClientStack();
    private final Stack<String> views = new Stack<>();

    private RecentClientStack() {
    }

    public static RecentClientStack get() {
        return INSTANCE;
    }

    public void push(String clientId) {
        if (clientId == null || clientId.isBlank()) {
            return;
        }
        views.push(clientId.trim());
    }

    public String pop() {
        return views.empty() ? null : views.pop();
    }

    public String peek() {
        return views.empty() ? null : views.peek();
    }

    public boolean empty() {
        return views.empty();
    }

    public int search(String clientId) {
        if (clientId == null) {
            return -1;
        }
        return views.search(clientId);
    }

    public int size() {
        return views.size();
    }
}
