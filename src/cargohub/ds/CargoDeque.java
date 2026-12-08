package cargohub.ds;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Circular array deque used by the two deque scenarios.
 *
 * <p>A deque (double-ended queue) allows adding and removing at both ends in
 * O(1). The circular buffer keeps a {@code head} index (first element) and a
 * {@code tail} index (next free slot at the back), so neither end needs to
 * shift the other elements.</p>
 */
public class CargoDeque<T> {

    private static final int DEFAULT_CAPACITY = 8;

    private Object[] data;
    private int head;
    private int tail;
    private int size;

    public CargoDeque() {
        this(DEFAULT_CAPACITY);
    }

    public CargoDeque(int initialCapacity) {
        this.data = new Object[Math.max(initialCapacity, 1)];
        this.head = 0;
        this.tail = 0;
        this.size = 0;
    }

    /** Inserts at the front. O(1) amortised. */
    public void addFirst(T value) {
        if (size == data.length) {
            grow();
        }
        head = (head - 1 + data.length) % data.length;
        data[head] = value;
        size++;
    }

    /** Inserts at the back. O(1) amortised. */
    public void addLast(T value) {
        if (size == data.length) {
            grow();
        }
        data[tail] = value;
        tail = (tail + 1) % data.length;
        size++;
    }

    /** Removes the front element. O(1). */
    @SuppressWarnings("unchecked")
    public T removeFirst() {
        if (isEmpty()) {
            throw new NoSuchElementException("deque is empty");
        }
        T value = (T) data[head];
        data[head] = null;
        head = (head + 1) % data.length;
        size--;
        return value;
    }

    /** Removes the back element. O(1). */
    @SuppressWarnings("unchecked")
    public T removeLast() {
        if (isEmpty()) {
            throw new NoSuchElementException("deque is empty");
        }
        tail = (tail - 1 + data.length) % data.length;
        T value = (T) data[tail];
        data[tail] = null;
        size--;
        return value;
    }

    /** Reads the front element. O(1). */
    @SuppressWarnings("unchecked")
    public T peekFirst() {
        if (isEmpty()) {
            throw new NoSuchElementException("deque is empty");
        }
        return (T) data[head];
    }

    /** Reads the back element. O(1). */
    @SuppressWarnings("unchecked")
    public T peekLast() {
        if (isEmpty()) {
            throw new NoSuchElementException("deque is empty");
        }
        int last = (tail - 1 + data.length) % data.length;
        return (T) data[last];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    /** O(n) search from front to back. */
    public boolean contains(T value) {
        return indexOf(value) >= 0;
    }

    /** O(n) search from front to back; returns -1 when absent. */
    public int indexOf(T value) {
        for (int i = 0; i < size; i++) {
            Object current = data[(head + i) % data.length];
            if (value == null ? current == null : value.equals(current)) {
                return i;
            }
        }
        return -1;
    }

    /** Front-to-back copy. O(n) time and O(n) extra space. */
    public List<T> toList() {
        List<T> copy = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            @SuppressWarnings("unchecked")
            T value = (T) data[(head + i) % data.length];
            copy.add(value);
        }
        return copy;
    }

    /** O(n): clears every slot. */
    public void clear() {
        for (int i = 0; i < data.length; i++) {
            data[i] = null;
        }
        head = 0;
        tail = 0;
        size = 0;
    }

    /** Doubles the buffer and copies the live elements in order. O(n). */
    private void grow() {
        Object[] bigger = new Object[data.length * 2];
        for (int i = 0; i < size; i++) {
            bigger[i] = data[(head + i) % data.length];
        }
        data = bigger;
        head = 0;
        tail = size;
    }
}

/*
=====================================================================
TIME COMPLEXITY - CargoDeque
=====================================================================
addFirst/addLast   : O(1) amortised. Index arithmetic plus one write; the
                     occasional grow() copies n elements.
removeFirst/
removeLast         : O(1). Only head or tail moves, no shifting.
peekFirst/peekLast : O(1). Direct index read.
isEmpty/size       : O(1).
contains/indexOf   : O(n). Walks the live elements from front to back.
toList             : O(n). Copies every live element.
clear              : O(n). Nulls every backing slot.
grow               : O(n), only when the buffer is full.
Overall: both ends are O(1) amortised, which is what a deque promises. Searching
is O(n), as it must be for an unsorted structure.

=====================================================================
SPACE COMPLEXITY - CargoDeque
=====================================================================
Main storage       : O(n) references plus at most O(n) spare capacity.
add/remove/peek    : O(1) auxiliary.
contains/indexOf   : O(1) auxiliary.
toList             : O(n) auxiliary (returned copy).
grow               : O(n) temporary during the copy.
Overall: O(n) for the deque, O(1) extra for the normal operations.
=====================================================================
*/
