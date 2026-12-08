package cargohub.ds;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Small array-backed stack used by the two stack scenarios in this package.
 *
 * <p>A stack is LIFO: the item that was pushed last is the item that comes out
 * first. That is exactly how a container is unloaded (the last box loaded at the
 * door is the first one taken out) and how an undo history works (the most
 * recent action is undone first). Both scenarios extend this class, so the
 * basic operations are written once.</p>
 */
public class CargoStack<T> {

    private final DynamicArray<T> items = new DynamicArray<>();

    /** Pushes on top. Amortised O(1). */
    public void push(T item) {
        items.add(item);
    }

    /** Removes and returns the top item. O(1). */
    public T pop() {
        if (isEmpty()) {
            throw new NoSuchElementException("stack is empty");
        }
        return items.removeAt(items.size() - 1);
    }

    /** Looks at the top without removing it. O(1). */
    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("stack is empty");
        }
        return items.get(items.size() - 1);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int size() {
        return items.size();
    }

    /** O(n) because every slot is cleared. */
    public void clear() {
        items.clear();
    }

    /** O(n) linear search from the bottom to the top. */
    public boolean contains(T item) {
        return items.contains(item);
    }

    /**
     * Bottom-to-top copy, useful for printing the history.
     * O(n) time and O(n) extra space.
     */
    public List<T> snapshot() {
        List<T> copy = new ArrayList<>(items.size());
        for (T item : items) {
            copy.add(item);
        }
        return copy;
    }
}

/*
=====================================================================
TIME COMPLEXITY - CargoStack
=====================================================================
push(item)   : O(1) amortised. It appends to the dynamic array; the rare
               resize copies the current items.
pop()        : O(1). It removes the last slot, so no shifting is needed.
peek()       : O(1). One read of the last slot.
isEmpty/size : O(1).
clear()      : O(n). It nulls every slot to release references.
contains()   : O(n). It scans from bottom to top.
snapshot()   : O(n). It copies every item into a list.
Overall: the core stack operations are O(1); only searching or copying is O(n).

=====================================================================
SPACE COMPLEXITY - CargoStack
=====================================================================
Main storage : O(n) references to the items (plus the dynamic array's spare
               capacity, kept below 2x by doubling).
push/pop/
peek         : O(1) auxiliary.
contains     : O(1) auxiliary.
clear        : O(1) auxiliary; it edits the array in place.
snapshot     : O(n) auxiliary because it creates a new list.
Overall: O(n) for the stack, O(1) extra for normal operations.
=====================================================================
*/
