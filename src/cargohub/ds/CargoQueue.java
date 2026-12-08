package cargohub.ds;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Circular array queue used by the two queue scenarios.
 *
 * <p>A queue is FIFO: the item that waited longest leaves first. A plain array
 * would waste the slots at the front after a few dequeues, so the indexes wrap
 * around with {@code % data.length}. That keeps enqueue and dequeue O(1)
 * without moving any elements.</p>
 */
public class CargoQueue<T> {

    private static final int DEFAULT_CAPACITY = 8;

    private Object[] data;
    private int head;   // index of the first element
    private int tail;   // index where the next element goes
    private int size;

    public CargoQueue() {
        this(DEFAULT_CAPACITY);
    }

    public CargoQueue(int initialCapacity) {
        this.data = new Object[Math.max(initialCapacity, 1)];
        this.head = 0;
        this.tail = 0;
        this.size = 0;
    }

    /** Joins the back of the line. O(1) amortised. */
    public void enqueue(T value) {
        if (size == data.length) {
            grow();
        }
        data[tail] = value;
        tail = (tail + 1) % data.length;
        size++;
    }

    /** Removes the front item. O(1) because no elements shift. */
    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (isEmpty()) {
            throw new NoSuchElementException("queue is empty");
        }
        T value = (T) data[head];
        data[head] = null;
        head = (head + 1) % data.length;
        size--;
        return value;
    }

    /** Reads the front item without removing it. O(1). */
    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("queue is empty");
        }
        return (T) data[head];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    /** Empties the queue. O(n) to clear the references. */
    public void clear() {
        for (int i = 0; i < data.length; i++) {
            data[i] = null;
        }
        head = 0;
        tail = 0;
        size = 0;
    }

    /** Linear search from front to back. O(n). */
    public boolean contains(T value) {
        for (int i = 0; i < size; i++) {
            Object current = data[(head + i) % data.length];
            if (value == null ? current == null : value.equals(current)) {
                return true;
            }
        }
        return false;
    }

    /** Position from the front (0 = next), or -1 when absent. O(n). */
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

    /**
     * Copies the live elements into a larger array in logical order, then
     * resets head/tail. O(n).
     */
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
TIME COMPLEXITY - CargoQueue
=====================================================================
enqueue(value) : O(1) amortised. One write plus the wrap-around index update;
                 the grow() copy is O(n) but happens rarely (doubling).
dequeue()      : O(1). It reads data[head], clears the slot and moves head.
peek()         : O(1).
isEmpty/size   : O(1).
clear()        : O(n). It nulls every slot in the backing array.
contains()     : O(n). It walks the live elements from front to back.
indexOf()      : O(n). Same walk, returns the first match.
toList()       : O(n). Copies every live element.
grow()         : O(n), called only when the array is full.
Overall: the two main operations are O(1) amortised, which is the reason for
using a circular buffer instead of shifting an array on every dequeue.

=====================================================================
SPACE COMPLEXITY - CargoQueue
=====================================================================
Main storage   : O(n) references plus at most O(n) spare capacity (doubling).
enqueue/dequeue/
peek           : O(1) auxiliary.
contains/indexOf : O(1) auxiliary.
clear          : O(1) auxiliary.
toList         : O(n) auxiliary because it builds a new list.
grow()         : O(n) temporary during the copy.
Overall: O(n) for the queue, O(1) extra for ordinary operations.
=====================================================================
*/
