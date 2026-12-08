package cargohub.util;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Pickup dispatch is a deque: urgent B2B jobs go to the front, normal B2C to the back.
 * Warehouse staff always take from the front; they can cancel the last normal job from the back.
 */
public final class DispatchBoard {
    private static final DispatchBoard INSTANCE = new DispatchBoard();
    private final Deque<String> board = new ArrayDeque<>();

    private DispatchBoard() {
    }

    public static DispatchBoard get() {
        return INSTANCE;
    }

    public void addFirst(String job) {
        board.addFirst(job);
    }

    public void addLast(String job) {
        board.addLast(job);
    }

    public String removeFirst() {
        return board.pollFirst();
    }

    public String removeLast() {
        return board.pollLast();
    }

    public String peekFirst() {
        return board.peekFirst();
    }

    public String peekLast() {
        return board.peekLast();
    }

    public boolean isEmpty() {
        return board.isEmpty();
    }

    public int size() {
        return board.size();
    }
}
