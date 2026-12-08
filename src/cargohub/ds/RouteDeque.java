package cargohub.ds;

import java.util.List;

/**
 * Deque scenario #1: a delivery route that can change at both ends.
 *
 * <p><b>Why a deque?</b> A route is a sequence of stops. During the day the
 * planner may insert an urgent pickup at the front, append a new drop at the
 * back, remove the first stop after delivery, or remove the last stop when it
 * is cancelled. Both ends change constantly, which is exactly what a deque
 * supports in O(1). A plain queue only handles the back/front pair, and an
 * array list would shift all stops for a front insertion.</p>
 */
public final class RouteDeque extends CargoDeque<String> {

    /** Adds a normal stop at the end of the route. O(1) amortised. */
    public void addStop(String city) {
        addLast(normalise(city));
    }

    /** Inserts an urgent stop at the front. O(1) amortised. */
    public void addUrgentStop(String city) {
        addFirst(normalise(city));
    }

    /** Removes the first stop after it has been served. O(1). */
    public String removeFirstStop() {
        return removeFirst();
    }

    /** Removes the last stop when the plan changes. O(1). */
    public String removeLastStop() {
        return removeLast();
    }

    /** Next stop to drive to. O(1). */
    public String firstStop() {
        return peekFirst();
    }

    /** Last stop on the route. O(1). */
    public String lastStop() {
        return peekLast();
    }

    /** Number of stops left. O(1). */
    public int stopCount() {
        return size();
    }

    /** O(n) search over the stops. */
    public boolean containsStop(String city) {
        return contains(normalise(city));
    }

    /** O(n) copy for the screen. */
    public List<String> route() {
        return toList();
    }

    private String normalise(String city) {
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("city is required");
        }
        return city.trim();
    }
}

/*
=====================================================================
TIME COMPLEXITY - RouteDeque
=====================================================================
addStop()          : O(1) amortised. addLast() writes at the back.
addUrgentStop()    : O(1) amortised. addFirst() writes at the front.
removeFirstStop()  : O(1). Moves head forward.
removeLastStop()   : O(1). Moves tail backward.
firstStop()        : O(1). Reads the front.
lastStop()         : O(1). Reads the back.
stopCount()        : O(1).
containsStop()     : O(n). Linear scan of the live stops.
route()            : O(n). Copies the route for display.
normalise()        : O(1) (trim() is O(length of the city name)).
Overall: every route edit at either end is O(1), which is the reason to use a
deque here instead of shifting an array.

=====================================================================
SPACE COMPLEXITY - RouteDeque
=====================================================================
Main storage       : O(n) city strings plus spare buffer capacity.
add/remove/peek    : O(1) auxiliary.
containsStop()     : O(1) auxiliary.
route()            : O(n) auxiliary because it returns a copy.
Overall: O(n) for the route, O(1) extra for edits.
=====================================================================
*/
