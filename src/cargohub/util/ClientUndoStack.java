package cargohub.util;

import cargohub.model.Client;

import java.util.Stack;

/**
 * Undo of client edits is LIFO: the last save you made is the first one to roll back.
 */
public final class ClientUndoStack {
    private static final ClientUndoStack INSTANCE = new ClientUndoStack();
    private final Stack<Client> edits = new Stack<>();

    private ClientUndoStack() {
    }

    public static ClientUndoStack get() {
        return INSTANCE;
    }

    public void push(Client snapshot) {
        edits.push(snapshot);
    }

    public Client pop() {
        return edits.empty() ? null : edits.pop();
    }

    public Client peek() {
        return edits.empty() ? null : edits.peek();
    }

    public boolean empty() {
        return edits.empty();
    }

    public int search(String clientId) {
        if (clientId == null) {
            return -1;
        }
        for (Client c : edits) {
            if (clientId.equals(c.getId())) {
                return edits.search(c);
            }
        }
        return -1;
    }

    public int size() {
        return edits.size();
    }
}
