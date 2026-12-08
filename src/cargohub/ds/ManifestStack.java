package cargohub.ds;

import java.util.ArrayList;
import java.util.List;

/**
 * Stack scenario #1: unloading a container.
 *
 * <p><b>Why a stack?</b> A container is loaded through one door. The box that
 * goes in last sits nearest the door, so it must come out first. That is exactly
 * LIFO, and a stack models it directly. If we used a queue, the oldest box (the
 * one at the far end) would be removed first, which is physically wrong.</p>
 *
 * <p>The class keeps the manifest operations in CargoHub terms instead of
 * exposing generic push/pop only, but it still inherits the five basic stack
 * methods from {@link CargoStack}.</p>
 */
public final class ManifestStack extends CargoStack<ManifestStack.Item> {

    /** One line on the container manifest. */
    public static final class Item {
        private final String reference;
        private final double weightKg;

        public Item(String reference, double weightKg) {
            this.reference = reference;
            this.weightKg = weightKg;
        }

        public String reference() {
            return reference;
        }

        public double weightKg() {
            return weightKg;
        }

        @Override
        public String toString() {
            return reference + " (" + weightKg + " kg)";
        }
    }

    /** Loads one box on top of the pile. O(1) amortised. */
    public void load(String reference, double weightKg) {
        if (reference == null || reference.isBlank() || weightKg <= 0) {
            throw new IllegalArgumentException("reference and positive weight are required");
        }
        push(new Item(reference.trim(), weightKg));
    }

    /** Takes the next box out of the door. O(1). */
    public Item unloadNext() {
        return pop();
    }

    /** Shows which box is at the door without removing it. O(1). */
    public Item nextAtDoor() {
        return peek();
    }

    public int boxCount() {
        return size();
    }

    /** O(n): one pass over a copy of the manifest to add the weights. */
    public double totalWeight() {
        double total = 0.0;
        for (Item item : snapshot()) {
            total += item.weightKg();
        }
        return total;
    }

    /** O(n): linear search through the current stack. */
    public Item find(String reference) {
        String wanted = reference == null ? "" : reference.trim();
        for (Item item : snapshot()) {
            if (item.reference().equalsIgnoreCase(wanted)) {
                return item;
            }
        }
        return null;
    }

    /**
     * Unloads everything, returning the order in which the boxes came out.
     * O(n) time and O(n) extra space for the result list.
     */
    public List<Item> unloadAll() {
        List<Item> order = new ArrayList<>(size());
        while (!isEmpty()) {
            order.add(unloadNext());
        }
        return order;
    }
}

/*
=====================================================================
TIME COMPLEXITY - ManifestStack
=====================================================================
load()          : O(1) amortised. It validates two fields and pushes one item.
unloadNext()    : O(1). Removes the top of the stack, no shifting.
nextAtDoor()    : O(1). Reads the top.
boxCount()      : O(1). Delegates to size().
totalWeight()   : O(n). snapshot() copies n items, then the loop adds n weights.
find()          : O(n). snapshot() is O(n) and the lookup scans the copy.
unloadAll()     : O(n). Each pop is O(1) and exactly n items are popped.
Overall: the normal load/unload work is O(1); inspecting the whole manifest is
O(n), which is unavoidable because every item has to be looked at.

=====================================================================
SPACE COMPLEXITY - ManifestStack
=====================================================================
Main storage    : O(n) Item references. Each Item holds a reference string and
                  a double, so the object data itself is O(n).
load/unload/
nextAtDoor      : O(1) auxiliary.
totalWeight()   : O(n) auxiliary because snapshot() builds a list copy.
find()          : O(n) auxiliary for the snapshot; the loop itself is O(1).
unloadAll()     : O(n) auxiliary for the result list; the stack itself is
                  emptied as a side effect.
Overall: O(n) for the structure, O(1) extra for load/unload, O(n) when a full
copy is requested.
=====================================================================
*/
