package cargohub.ds;

/**
 * Deque scenario #2: a bounded list of recent notifications.
 *
 * <p><b>Why a deque?</b> Notifications are shown newest-first, and only the last
 * few are kept. New alerts go to the front, and when the list is full the oldest
 * alert is removed from the back. Both operations touch an end, so a deque is a
 * natural fit, and it doubles as a bounded history without any shifting.</p>
 */
public final class NotificationDeque {

    private final CargoDeque<String> items = new CargoDeque<>();
    private final int capacity;

    public NotificationDeque(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be at least 1");
        }
        this.capacity = capacity;
    }

    /** Adds a new notification at the front and drops the oldest if full. O(1). */
    public void push(String message) {
        if (message == null || message.isBlank()) {
            return;
        }
        items.addFirst(message.trim());
        if (items.size() > capacity) {
            items.removeLast();
        }
    }

    /** Newest notification. O(1). */
    public String newest() {
        return items.peekFirst();
    }

    /** Oldest notification still kept. O(1). */
    public String oldest() {
        return items.peekLast();
    }

    /** Removes and returns the oldest notification. O(1). */
    public String dropOldest() {
        return items.removeLast();
    }

    /** Number of stored notifications. O(1). */
    public int count() {
        return items.size();
    }

    /** True when the history has reached its limit. O(1). */
    public boolean isFull() {
        return items.size() == capacity;
    }

    /** O(n) because the underlying deque clears every slot. */
    public void clear() {
        items.clear();
    }
}

/*
=====================================================================
TIME COMPLEXITY - NotificationDeque
=====================================================================
push()        : O(1). addFirst() is O(1) amortised and at most one
                removeLast() runs, also O(1).
newest()      : O(1). peekFirst().
oldest()      : O(1). peekLast().
dropOldest()  : O(1). removeLast().
count()       : O(1).
isFull()      : O(1).
clear()       : O(n) to clear the backing deque slots.
Overall: the notification feed stays O(1) per alert even though it is bounded.

=====================================================================
SPACE COMPLEXITY - NotificationDeque
=====================================================================
Main storage  : O(k) messages where k = capacity (a constant chosen by the
                caller). The deque may keep up to 2k spare slots because of
                doubling, which is still O(k).
push/newest/
oldest        : O(1) auxiliary.
dropOldest    : O(1) auxiliary.
clear         : O(1) auxiliary.
Overall: O(k) space, effectively O(1) because the capacity is fixed by the
caller. The bound is what keeps memory from growing with the session length.
=====================================================================
*/
