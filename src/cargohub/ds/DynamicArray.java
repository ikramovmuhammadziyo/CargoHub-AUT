package cargohub.ds;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Dynamic array example #1: a growable object array written by hand.
 *
 * <p>The class starts with a small array and doubles it when it is full. Unlike
 * {@code java.util.ArrayList} this version is deliberately simple so the cost of
 * each operation is easy to see. It is used as the backing store for the stack
 * in this package.</p>
 *
 * <p>Why a dynamic array fits CargoHub: the number of shipments, clients or
 * manifest items is not known when the program starts, so a fixed array would
 * either be too small or waste a lot of memory. A dynamic array keeps the fast
 * index access of an array while growing on demand.</p>
 */
public class DynamicArray<T> implements Iterable<T> {

    private static final int DEFAULT_CAPACITY = 8;

    private Object[] data;
    private int size;

    public DynamicArray() {
        this(DEFAULT_CAPACITY);
    }

    public DynamicArray(int initialCapacity) {
        if (initialCapacity < 1) {
            initialCapacity = DEFAULT_CAPACITY;
        }
        this.data = new Object[initialCapacity];
        this.size = 0;
    }

    /** Adds one value at the end. Amortised O(1) because resizing is rare. */
    public void add(T value) {
        ensureCapacity(size + 1);
        data[size] = value;
        size++;
    }

    /**
     * Inserts at a position and shifts the tail right.
     * O(n) time in the worst case because up to n values move.
     */
    public void add(int index, T value) {
        checkIndexForAdd(index);
        ensureCapacity(size + 1);
        int moved = size - index;
        if (moved > 0) {
            System.arraycopy(data, index, data, index + 1, moved);
        }
        data[index] = value;
        size++;
    }

    /** Direct array read, O(1) time and O(1) extra memory. */
    @SuppressWarnings("unchecked")
    public T get(int index) {
        checkIndex(index);
        return (T) data[index];
    }

    /** Replaces a value, O(1) time and O(1) extra memory. */
    @SuppressWarnings("unchecked")
    public T set(int index, T value) {
        checkIndex(index);
        T old = (T) data[index];
        data[index] = value;
        return old;
    }

    /**
     * Removes a value and closes the gap.
     * O(n) time because the elements after {@code index} shift left.
     */
    @SuppressWarnings("unchecked")
    public T removeAt(int index) {
        checkIndex(index);
        T old = (T) data[index];
        int moved = size - index - 1;
        if (moved > 0) {
            System.arraycopy(data, index + 1, data, index, moved);
        }
        data[size - 1] = null; // let the garbage collector take it
        size--;
        return old;
    }

    /** Linear search, O(n) time and O(1) extra memory. */
    public int indexOf(T value) {
        if (value == null) {
            for (int i = 0; i < size; i++) {
                if (data[i] == null) {
                    return i;
                }
            }
        } else {
            for (int i = 0; i < size; i++) {
                if (value.equals(data[i])) {
                    return i;
                }
            }
        }
        return -1;
    }

    public boolean contains(T value) {
        return indexOf(value) >= 0;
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

    /**
     * Drops unused slots. O(n) time because the live values are copied, but it
     * saves memory when the array shrank a lot after many removals.
     */
    public void trimToSize() {
        if (data.length != size) {
            data = Arrays.copyOf(data, Math.max(size, 1));
        }
    }

    /** Clears every slot so references can be collected. O(n) time. */
    public void clear() {
        Arrays.fill(data, 0, size, null);
        size = 0;
    }

    /** Copy of the live part only. O(n) time and O(n) extra space. */
    public Object[] toArray() {
        return Arrays.copyOf(data, size);
    }

    /**
     * Sorts the live part in place.
     * Time O(n log n) comparisons. Java uses TimSort for object arrays, whose
     * worst-case temporary space is O(n), so this is not a low-memory sort.
     */
    @SuppressWarnings("unchecked")
    public void sort(Comparator<? super T> comparator) {
        if (size < 2) {
            return;
        }
        Arrays.sort((T[]) data, 0, size, comparator);
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private int cursor = 0;

            @Override
            public boolean hasNext() {
                return cursor < size;
            }

            @Override
            @SuppressWarnings("unchecked")
            public T next() {
                if (cursor >= size) {
                    throw new NoSuchElementException("no more elements");
                }
                return (T) data[cursor++];
            }
        };
    }

    /**
     * Grows the array by doubling. Copying n values costs O(n), but it only
     * happens after 1, 2, 4, 8 ... adds, so the cost spread over all adds is
     * O(1) amortised per add.
     */
    private void ensureCapacity(int needed) {
        if (needed <= data.length) {
            return;
        }
        int newCapacity = Math.max(data.length * 2, needed);
        data = Arrays.copyOf(data, newCapacity);
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("index " + index + " size " + size);
        }
    }

    private void checkIndexForAdd(int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("index " + index + " size " + size);
        }
    }
}

/*
=====================================================================
TIME COMPLEXITY - DynamicArray
=====================================================================
add(value)          : O(1) amortised. The common path writes one slot; the
                      resize copies the old array, and doubling means those
                      copies are spread over many adds.
add(index, value)   : O(n). System.arraycopy moves the tail right, and in the
                      worst case (index 0) all n live values move.
get(index)          : O(1). One array read, no loop.
set(index, value)   : O(1). One array write.
removeAt(index)     : O(n). The tail shifts left; removing the head moves n-1
                      values.
indexOf / contains  : O(n). Both scan the live prefix from 0 to size-1.
size / isEmpty /
capacity            : O(1). They only read a field.
trimToSize          : O(n). Arrays.copyOf visits all live values once.
clear               : O(n). Arrays.fill writes every live slot.
toArray             : O(n). Copies size elements.
sort(comparator)    : O(n log n). TimSort splits and merges the live part; each
                      level of merging does O(n) comparisons over O(log n)
                      levels. Auxiliary space is O(n) in the worst case.
iterator            : O(1) to create, O(n) to walk. next() is O(1).
ensureCapacity     : O(n) when a resize happens, O(1) otherwise.
Overall: a read-heavy workload is O(1) per access; insertion/removal in the
middle is O(n) because of shifting.

=====================================================================
SPACE COMPLEXITY - DynamicArray
=====================================================================
Main storage       : O(n) live elements plus up to the same amount of unused
                     capacity, so the array itself is O(n). Doubling means
                     capacity is always < 2 * size after a resize.
add / get / set    : O(1) auxiliary. No temporary collections are created.
add(index) /
removeAt           : O(1) auxiliary. System.arraycopy moves data in place.
trimToSize         : O(n) temporary during the copy, then the old buffer is
                     dropped, so the steady state shrinks.
toArray            : O(n) auxiliary because a fresh copy is returned.
sort               : O(n) auxiliary in the worst case for TimSort's temporary
                     merge buffer.
iterator           : O(1) auxiliary; it keeps only a cursor index.
Overall: O(n) space for the structure, O(1) extra space for the normal
single-element operations. The doubling rule keeps the slack below 2x.
=====================================================================
*/
