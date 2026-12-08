package cargohub.ds;

import java.util.ArrayList;
import java.util.List;

/**
 * Queue scenario #2: customs clearance line.
 *
 * <p><b>Why a queue?</b> Shipments reach customs in arrival order and officers
 * process them in that same order. Skipping ahead would be unfair and would
 * break the "first arrived, first cleared" rule, so FIFO (a queue) is the right
 * model. A stack would clear the newest arrival first.</p>
 */
public final class CustomsQueue extends CargoQueue<String> {

    /** Adds a shipment reference to the back of the customs line. O(1). */
    public void join(String reference) {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("shipment reference is required");
        }
        enqueue(reference.trim().toUpperCase());
    }

    /** Clears the shipment that has waited longest. O(1). */
    public String clearNext() {
        return dequeue();
    }

    /** Shows the next shipment without clearing it. O(1). */
    public String nextInLine() {
        return peek();
    }

    /** Number of shipments still waiting. O(1). */
    public int pending() {
        return size();
    }

    /** O(n) linear search through the line. */
    public boolean contains(String reference) {
        return indexOf(reference == null ? null : reference.trim().toUpperCase()) >= 0;
    }

    /**
     * How many shipments are ahead of this one. O(n) because it scans from the
     * front and checks every reference.
     */
    public int waitAhead(String reference) {
        String wanted = reference == null ? "" : reference.trim().toUpperCase();
        int position = 0;
        for (String current : toList()) {
            if (current.equals(wanted)) {
                return position;
            }
            position++;
        }
        return -1;
    }

    /** O(n) snapshot for the screen. */
    public List<String> lineSnapshot() {
        return new ArrayList<>(toList());
    }

    /** Empties the line. O(n). */
    public void clearAll() {
        clear();
    }
}

/*
=====================================================================
TIME COMPLEXITY - CustomsQueue
=====================================================================
join()          : O(1) amortised. Normalises the reference and enqueues it.
clearNext()     : O(1). Dequeues the front.
nextInLine()    : O(1). Peeks the front.
pending()       : O(1).
contains()      : O(n). indexOf() walks the live queue.
waitAhead()     : O(n). toList() copies n references and the loop checks them
                  one by one.
lineSnapshot()  : O(n) to copy the queue.
clearAll()      : O(n) to clear the backing array.
Overall: joining and clearing shipments is O(1), so the customs line keeps
moving at the same speed no matter how long it is.

=====================================================================
SPACE COMPLEXITY - CustomsQueue
=====================================================================
Main storage    : O(n) reference strings plus the queue's spare capacity.
join/clearNext/
nextInLine      : O(1) auxiliary.
pending         : O(1).
contains        : O(1) auxiliary.
waitAhead       : O(n) auxiliary because of the toList() copy.
lineSnapshot()  : O(n) auxiliary (returned to the caller).
clearAll()      : O(1) auxiliary.
Overall: O(n) for the line, O(1) extra for the normal operations.
=====================================================================
*/
