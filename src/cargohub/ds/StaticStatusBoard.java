package cargohub.ds;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Static array example #2: a fixed-size counter board for shipment statuses.
 *
 * <p>The set of statuses never changes, so the counts live in one fixed
 * {@code int[]}. A small name-to-index map is built once, which lets an update
 * jump straight to the right slot instead of scanning the status names. The
 * same idea appears in the email index of {@code UserRepository} and the
 * rate-name index of {@code StaticRateTable}.</p>
 */
public final class StaticStatusBoard {

    /** Status order is fixed, exactly like the shipment state machine. */
    private static final String[] STATUSES = {
            "quote_requested", "quote_confirmed", "booked",
            "picked_up_china", "in_transit", "at_customs",
            "cleared", "out_for_delivery", "delivered", "cancelled"
    };

    // Fixed array: one counter per status. This is the static array.
    private final int[] counts = new int[STATUSES.length];

    // Improvement: name -> array position, built once. Without this map we
    // would scan STATUSES on every increment (O(s) per operation).
    private final Map<String, Integer> index = new HashMap<>();

    public StaticStatusBoard() {
        for (int i = 0; i < STATUSES.length; i++) {
            index.put(STATUSES[i], i);
        }
    }

    /**
     * Adds one to a status. O(1) average thanks to the index map; the old
     * linear version was O(s) because it compared every status name.
     */
    public boolean increment(String status) {
        Integer slot = slotOf(status);
        if (slot == null) {
            return false;
        }
        counts[slot]++;
        return true;
    }

    /** Reads one count. O(1) average, plus O(1) array access. */
    public int count(String status) {
        Integer slot = slotOf(status);
        return slot == null ? 0 : counts[slot];
    }

    /** Resets one status counter. O(1) average. */
    public boolean reset(String status) {
        Integer slot = slotOf(status);
        if (slot == null) {
            return false;
        }
        counts[slot] = 0;
        return true;
    }

    /** Resets every counter. O(s) because the whole array is visited. */
    public void resetAll() {
        for (int i = 0; i < counts.length; i++) {
            counts[i] = 0;
        }
    }

    /** Total shipments counted. O(s), one pass over the fixed array. */
    public int total() {
        int sum = 0;
        for (int value : counts) {
            sum += value;
        }
        return sum;
    }

    /** Most common status. O(s) to scan all counters and pick the max. */
    public String mostCommon() {
        int best = -1;
        int bestIndex = -1;
        for (int i = 0; i < counts.length; i++) {
            if (counts[i] > best) {
                best = counts[i];
                bestIndex = i;
            }
        }
        return bestIndex < 0 ? "none" : STATUSES[bestIndex];
    }

    /** Share of a status in percent. O(s) because total() scans the array. */
    public double share(String status) {
        int all = total();
        if (all == 0) {
            return 0.0;
        }
        return 100.0 * count(status) / all;
    }

    /** Returns a copy of the fixed status list. O(s). */
    public String[] statuses() {
        return STATUSES.clone();
    }

    private Integer slotOf(String status) {
        if (status == null) {
            return null;
        }
        return index.get(status.trim().toLowerCase(Locale.ROOT));
    }
}

/*
=====================================================================
TIME COMPLEXITY - StaticStatusBoard
=====================================================================
increment(status) : O(1) average. The hash map turns the name into an array
                    position, then counts[slot]++ is one step. A linear name
                    search would be O(s) on every update; the map avoids it.
count(status)     : O(1) average for the map lookup + O(1) array read.
reset(status)     : O(1) average. One map lookup and one write.
resetAll()        : O(s). One pass over the fixed counter array.
total()           : O(s). Adds every counter once.
mostCommon()      : O(s). Scans the counters to find the maximum.
share(status)     : O(s) because it calls total(); the division is O(1).
statuses()        : O(s) to clone the name array.
Overall: the hot operation (increment/count) is O(1) on average. The reporting
methods still need O(s), but s is a fixed 10-status list. The improvement
changed the per-event work from O(s) to O(1).

=====================================================================
SPACE COMPLEXITY - StaticStatusBoard
=====================================================================
Main storage      : O(s) ints for counts plus O(s) entries in the index map.
                    Both are bounded by the fixed number of statuses.
increment/count   : O(1) auxiliary.
total/mostCommon  : O(1) auxiliary (one running sum / best).
share             : O(1) auxiliary.
statuses()        : O(s) auxiliary because a copy is returned.
Overall: O(s) space, and since s is fixed at 10 this is effectively O(1).
The index map costs a little extra memory but turns the repeated name scans
into constant-time jumps.
=====================================================================
*/
