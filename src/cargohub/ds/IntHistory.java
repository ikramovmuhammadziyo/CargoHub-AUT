package cargohub.ds;

import java.util.Arrays;

/**
 * Dynamic array example #2: a growable array of primitive ints.
 *
 * <p>It stores one count per day (for example shipments created each day). Using
 * an {@code int[]} instead of an {@code ArrayList<Integer>} avoids one wrapper
 * object per value, which is a real memory saving when the history gets long.</p>
 */
public final class IntHistory {

    private int[] data;
    private int size;

    public IntHistory() {
        this(8);
    }

    public IntHistory(int initialCapacity) {
        this.data = new int[Math.max(initialCapacity, 1)];
        this.size = 0;
    }

    /** Appends a count. Amortised O(1) thanks to doubling. */
    public void add(int value) {
        if (size == data.length) {
            data = Arrays.copyOf(data, data.length * 2);
        }
        data[size] = value;
        size++;
    }

    /** O(1) read. */
    public int get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("index " + index + " size " + size);
        }
        return data[index];
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int capacity() {
        return data.length;
    }

    /** O(n): every stored value is added once. */
    public int sum() {
        int total = 0;
        for (int i = 0; i < size; i++) {
            total += data[i];
        }
        return total;
    }

    /** O(n): one pass looking for the biggest value. */
    public int max() {
        if (size == 0) {
            return 0;
        }
        int best = data[0];
        for (int i = 1; i < size; i++) {
            if (data[i] > best) {
                best = data[i];
            }
        }
        return best;
    }

    /** O(n): sum() scans the array, then one division. */
    public double average() {
        if (size == 0) {
            return 0.0;
        }
        return (double) sum() / size;
    }

    /**
     * Returns the newest {@code n} values in old-to-new order.
     * O(k) time and O(k) space where k = min(n, size).
     */
    public int[] last(int n) {
        int count = Math.min(Math.max(n, 0), size);
        int[] result = new int[count];
        int start = size - count;
        for (int i = 0; i < count; i++) {
            result[i] = data[start + i];
        }
        return result;
    }

    /** O(n) because the tail shifts left. */
    public int removeAt(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("index " + index + " size " + size);
        }
        int old = data[index];
        int moved = size - index - 1;
        if (moved > 0) {
            System.arraycopy(data, index + 1, data, index, moved);
        }
        size--;
        return old;
    }

    /** O(n) copy; useful after a big shrink. */
    public void trimToSize() {
        if (data.length != size) {
            data = Arrays.copyOf(data, Math.max(size, 1));
        }
    }
}

/*
=====================================================================
TIME COMPLEXITY - IntHistory
=====================================================================
add(value)        : O(1) amortised. Usually one write; when the array is full
                    it doubles and copies the current size.
get(index)        : O(1). A single primitive array read.
sum()             : O(n). One loop over all stored counts.
max()             : O(n). One loop; the first value is the starting best.
average()         : O(n) because it calls sum(), then divides by size.
last(n)           : O(k) where k = min(n, size); it reads only the tail.
removeAt(index)   : O(n) because the values after the index move left.
trimToSize()      : O(n) to copy the live values into a smaller array.
size/isEmpty      : O(1).
Overall: appending is cheap (O(1) amortised); the statistics need one full
scan, so they are O(n). Nothing here is worse than O(n).

=====================================================================
SPACE COMPLEXITY - IntHistory
=====================================================================
Main storage      : O(n) ints. Each int is 4 bytes, so this is much smaller
                    than an ArrayList<Integer> (object header + reference).
add/get           : O(1) auxiliary.
sum/max/average   : O(1) auxiliary; they keep one running total / best value.
last(n)           : O(k) auxiliary because a new int array is returned.
removeAt          : O(1) auxiliary, moves happen in place.
trimToSize        : O(n) temporary during the copy.
Overall: O(n) for the structure and O(1) extra for the normal operations.
The unused capacity is kept below 2x size by the doubling rule.
=====================================================================
*/
