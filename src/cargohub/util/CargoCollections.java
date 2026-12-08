package cargohub.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * All hand-written data structures for course Step 2, kept together in one
 * existing utility package instead of one new file per requirement.
 *
 * <p>Contents:
 * <ul>
 *   <li>Static arrays: {@link StaticRateTable}, {@link StaticStatusBoard}</li>
 *   <li>Dynamic arrays: {@link DynamicArray}, {@link IntHistory}</li>
 *   <li>Stacks: {@link ManifestStack}, {@link UndoStack}</li>
 *   <li>Queues: {@link SupportQueue}, {@link CustomsQueue}</li>
 *   <li>Deques: {@link RouteDeque}, {@link NotificationDeque}</li>
 * </ul>
 *
 * <p>Each nested class has its own time and space complexity notes at the end.
 * The generic structures ({@link DynamicArray}, {@link CargoStack},
 * {@link CargoQueue}, {@link CargoDeque}) are reused by the CargoHub scenario
 * classes, so the real scenarios drive the same code instead of duplicating it.
 */
public final class CargoCollections {

    private CargoCollections() {
    }



    /**
     * Static array example #1: a fixed table of transport rates.
     *
     * <p>A static array has a size that is known when the program starts and never
     * changes. Here the rows are the transport modes and the columns are the trade
     * zones. CargoHub only offers these few modes/zones, so a fixed table is a good
     * fit: it uses one small block of memory and gives direct index access.</p>
     *
     * <p>A straightforward lookup would walk the name arrays to find a row and a
     * column, which costs O(m + z) on every {@code rate()} call. The implementation
     * below builds two small name-to-index maps once, so a lookup is O(1) average.
     * This is the second time-complexity improvement in the project (the first is
     * the email index in {@code UserRepository}).</p>
     */
    public static final class StaticRateTable {


        private static final String[] MODES = {"road", "rail", "air"};
        private static final String[] ZONES = {"china-uzbekistan", "china-kazakhstan", "local"};
        private static final double[][] RATES = {
                {1200.0, 900.0, 150.0},
                {950.0, 780.0, 120.0},
                {2400.0, 1900.0, 400.0}
        };

        // Improvement: fixed name -> index maps, built once when the class loads.
        private static final Map<String, Integer> MODE_INDEX = buildIndex(MODES);
        private static final Map<String, Integer> ZONE_INDEX = buildIndex(ZONES);

        /** O(1) average with the map; a linear name search would be O(m). */
        public int modeIndex(String mode) {
            if (mode == null) {
                return -1;
            }
            Integer slot = MODE_INDEX.get(mode.trim().toLowerCase(Locale.ROOT));
            return slot == null ? -1 : slot;
        }

        /** O(1) average with the map; a linear name search would be O(z). */
        public int zoneIndex(String zone) {
            if (zone == null) {
                return -1;
            }
            Integer slot = ZONE_INDEX.get(zone.trim().toLowerCase(Locale.ROOT));
            return slot == null ? -1 : slot;
        }

        /**
         * Reads one rate. O(1) average: two hash lookups plus the array read.
         */
        public double rate(String mode, String zone) {
            int row = modeIndex(mode);
            int col = zoneIndex(zone);
            if (row < 0 || col < 0) {
                throw new IllegalArgumentException("unknown mode or zone: " + mode + " / " + zone);
            }
            return RATES[row][col];
        }

        /** Updates one cell in the fixed table. O(1) average, no resizing. */
        public boolean setRate(String mode, String zone, double value) {
            int row = modeIndex(mode);
            int col = zoneIndex(zone);
            if (row < 0 || col < 0 || value < 0) {
                return false;
            }
            RATES[row][col] = value;
            return true;
        }

        /** Adds a column of the table. O(m), touching one cell per mode. */
        public double zoneTotal(String zone) {
            int col = zoneIndex(zone);
            if (col < 0) {
                throw new IllegalArgumentException("unknown zone: " + zone);
            }
            double total = 0.0;
            for (int row = 0; row < MODES.length; row++) {
                total += RATES[row][col];
            }
            return total;
        }

        /** Averages all cells. O(m * z) and O(1) extra memory. */
        public double averageRate() {
            double total = 0.0;
            int cells = 0;
            for (int row = 0; row < RATES.length; row++) {
                for (int col = 0; col < RATES[row].length; col++) {
                    total += RATES[row][col];
                    cells++;
                }
            }
            return cells == 0 ? 0.0 : total / cells;
        }

        /** Picks the cheapest mode for a zone. O(m * z) in this fixed table. */
        public String cheapestMode(String zone) {
            int col = zoneIndex(zone);
            if (col < 0) {
                throw new IllegalArgumentException("unknown zone: " + zone);
            }
            int bestRow = 0;
            for (int row = 1; row < MODES.length; row++) {
                if (RATES[row][col] < RATES[bestRow][col]) {
                    bestRow = row;
                }
            }
            return MODES[bestRow];
        }

        /** Small helper for the demo screen. O(m * z). */
        public void print() {
            System.out.printf("%-8s", "mode");
            for (String zone : ZONES) {
                System.out.printf("%-20s", zone);
            }
            System.out.println();
            for (int row = 0; row < MODES.length; row++) {
                System.out.printf("%-8s", MODES[row]);
                for (int col = 0; col < ZONES.length; col++) {
                    System.out.printf("%-20.2f", RATES[row][col]);
                }
                System.out.println();
            }
        }

        public String[] modes() {
            return MODES.clone();
        }

        public String[] zones() {
            return ZONES.clone();
        }

        /** Builds a name-to-index map once. O(names.length) time and space. */
        private static Map<String, Integer> buildIndex(String[] names) {
            Map<String, Integer> index = new HashMap<>();
            for (int i = 0; i < names.length; i++) {
                index.put(names[i].toLowerCase(Locale.ROOT), i);
            }
            return index;
        }
    }

    /*
    =====================================================================
    TIME COMPLEXITY - StaticRateTable
    =====================================================================
    buildIndex        : O(m) or O(z), runs once when the class is loaded.
    modeIndex /
    zoneIndex         : O(1) average. The improved version hashes the lower-cased
                        name and reads the position from a map. The old version
                        walked the name array, which was O(m) / O(z) per call.
    rate(mode, zone)  : O(1) average: two constant-time map lookups plus one
                        RATES[row][col] array read. Before the improvement it was
                        O(m + z) because both names were found with loops.
    setRate           : O(1) average; two map lookups and one array write.
    zoneTotal         : O(m); one loop over the rows for the chosen column.
    averageRate       : O(m * z); the nested loops visit every cell once.
    cheapestMode      : O(m); scans one column.
    print             : O(m * z); writes every cell.
    modes/zones       : O(m) / O(z) because clone() copies the array.
    Overall: after the index maps exist, a single rate read/update is O(1) average.
    The reporting methods still scan the fixed grid, so they are O(m * z). m and z
    are small constants here, but the Big-O is written in terms of the dimensions
    to show how the lookup cost changed.

    =====================================================================
    SPACE COMPLEXITY - StaticRateTable
    =====================================================================
    Main storage      : O(m * z) doubles for the rate grid plus O(m + z) strings
                        for the names. That is the whole data set and it never grows.
    Index maps        : O(m + z) entries. They are a deliberate time/space trade-off:
                        a little extra memory to turn repeated name scans into O(1)
                        average lookups.
    rate/setRate      : O(1) auxiliary; only indexes are used.
    zoneTotal/averageRate
    /cheapestMode     : O(1) auxiliary; one total/best variable.
    print             : O(1) auxiliary (String.format may allocate small temporary
                        strings, but not an array of all cells).
    modes()/zones()   : O(m) / O(z) auxiliary because clone() returns a copy.
    Overall: O(m * z + m + z) fixed space, which simplifies to O(m * z) for the
    grid plus linear index maps. Normal operations use O(1) extra memory.
    =====================================================================
    */




    public static final class StaticStatusBoard {


        private static final String[] STATUSES = {
                "quote_requested", "quote_confirmed", "booked",
                "picked_up_china", "in_transit", "at_customs",
                "cleared", "out_for_delivery", "delivered", "cancelled"
        };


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
    public static class DynamicArray<T> implements Iterable<T> {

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
            data[size - 1] = null;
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




    public static final class IntHistory {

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




    public static class CargoStack<T> {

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
    public static final class ManifestStack extends CargoStack<ManifestStack.Item> {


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



    /**
     * Stack scenario #2: undoing the last change in a screen.
     *
     * <p><b>Why a stack?</b> Undo always reverses the most recent action. If a user
     * edits three clients and presses undo, the third edit should be reverted first.
     * That is LIFO, so a stack is the natural structure. A queue would undo the
     * oldest action first, which is not what users expect.</p>
     */
    public static final class UndoStack extends CargoStack<String> {

        /** Records one action that can still be undone. O(1) amortised. */
        public void record(String action) {
            if (action == null || action.isBlank()) {
                return;
            }
            push(action.trim());
        }

        /** Reverts the newest action and returns its description. O(1). */
        public String undo() {
            return pop();
        }

        /** Shows what undo() would revert. O(1). */
        public String peekLast() {
            return peek();
        }

        public boolean canUndo() {
            return !isEmpty();
        }

        public int historySize() {
            return size();
        }

        /** Throws the whole undo history away. O(n). */
        public void clearHistory() {
            clear();
        }

        /**
         * Newest-first list of the last {@code n} actions. O(k) time and space
         * where k = min(n, size).
         */
        public List<String> recent(int n) {
            List<String> all = snapshot();
            int count = Math.min(Math.max(n, 0), all.size());
            List<String> result = new ArrayList<>(count);
            for (int i = all.size() - 1; i >= all.size() - count; i--) {
                result.add(all.get(i));
            }
            return result;
        }
    }

    /*
    =====================================================================
    TIME COMPLEXITY - UndoStack
    =====================================================================
    record()        : O(1) amortised. Validation plus one push.
    undo()          : O(1). Pops the newest action.
    peekLast()      : O(1). Reads the top.
    canUndo()       : O(1). checks isEmpty().
    historySize()   : O(1).
    clearHistory()  : O(n). Clears every stored slot.
    recent(n)       : O(k + n) = O(n) because snapshot() copies the whole stack,
                      then only k entries are read. With k <= n this is O(n).
    Overall: the undo/record pair is O(1), which is the point of the structure.
    Only bulk inspection is O(n).

    =====================================================================
    SPACE COMPLEXITY - UndoStack
    =====================================================================
    Main storage    : O(n) strings (each action).
    record/undo/
    peekLast        : O(1) auxiliary.
    clearHistory    : O(1) auxiliary.
    recent(n)       : O(n) auxiliary for the snapshot plus O(k) for the result.
    Overall: O(n) for the history, O(1) extra for the normal undo operations. If
    the history must be bounded, the caller can trim it; this class keeps all
    actions because the demo is small.
    =====================================================================
    */



    /**
     * Circular array queue used by the two queue scenarios.
     *
     * <p>A queue is FIFO: the item that waited longest leaves first. A plain array
     * would waste the slots at the front after a few dequeues, so the indexes wrap
     * around with {@code % data.length}. That keeps enqueue and dequeue O(1)
     * without moving any elements.</p>
     */
    public static class CargoQueue<T> {

        private static final int DEFAULT_CAPACITY = 8;

        private Object[] data;
        private int head;
        private int tail;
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


    /**
     * Queue scenario #1: client support tickets.
     *
     * <p><b>Why a queue?</b> Support requests must be answered in the order they
     * arrived; otherwise a client could wait forever while newer tickets jump
     * ahead. FIFO is exactly a queue, so the oldest request is handled next.</p>
     */
    public static final class SupportQueue extends CargoQueue<SupportQueue.Ticket> {


        public static final class Ticket {
            private final String id;
            private final String clientName;
            private final String subject;

            public Ticket(String id, String clientName, String subject) {
                this.id = id;
                this.clientName = clientName;
                this.subject = subject;
            }

            public String id() {
                return id;
            }

            public String clientName() {
                return clientName;
            }

            public String subject() {
                return subject;
            }

            @Override
            public String toString() {
                return id + " from " + clientName + ": " + subject;
            }
        }

        /** Adds a ticket at the back of the line. O(1) amortised. */
        public Ticket submit(String id, String clientName, String subject) {
            if (id == null || id.isBlank() || clientName == null || clientName.isBlank()) {
                throw new IllegalArgumentException("ticket id and client name are required");
            }
            Ticket ticket = new Ticket(id.trim(), clientName.trim(),
                    subject == null ? "(no subject)" : subject.trim());
            enqueue(ticket);
            return ticket;
        }

        /** Handles the oldest ticket. O(1). */
        public Ticket next() {
            return dequeue();
        }

        /** Shows the ticket that will be handled next. O(1). */
        public Ticket peekNext() {
            return peek();
        }

        /** How many clients are still waiting. O(1). */
        public int waiting() {
            return size();
        }

        public boolean hasWaiting() {
            return !isEmpty();
        }

        /** Position in the line (0 = next), or -1. O(n). */
        public int positionOf(String ticketId) {
            int position = 0;
            for (Ticket ticket : toList()) {
                if (ticket.id().equalsIgnoreCase(ticketId)) {
                    return position;
                }
                position++;
            }
            return -1;
        }

        /** Drops all waiting tickets. O(n). */
        public void clearAll() {
            clear();
        }
    }

    /*
    =====================================================================
    TIME COMPLEXITY - SupportQueue
    =====================================================================
    submit()        : O(1) amortised. Validation plus one enqueue.
    next()          : O(1). Dequeues the front ticket.
    peekNext()      : O(1). Reads the front.
    waiting()       : O(1).
    hasWaiting()    : O(1).
    positionOf()    : O(n). toList() copies n tickets, then the loop scans them.
    clearAll()      : O(n). Clears every backing-array slot.
    Overall: normal ticket handling is O(1), so the support desk does not slow
    down as the line grows. Looking up an arbitrary ticket is O(n).

    =====================================================================
    SPACE COMPLEXITY - SupportQueue
    =====================================================================
    Main storage    : O(n) Ticket references. Each Ticket holds three strings, so
                      the payload is O(n) as well.
    submit/next/
    peekNext        : O(1) auxiliary.
    waiting         : O(1).
    positionOf()    : O(n) auxiliary because toList() builds a copy.
    clearAll()      : O(1) auxiliary.
    Overall: O(n) space, O(1) extra for the normal queue operations.
    =====================================================================
    */



    /**
     * Queue scenario #2: customs clearance line.
     *
     * <p><b>Why a queue?</b> Shipments reach customs in arrival order and officers
     * process them in that same order. Skipping ahead would be unfair and would
     * break the "first arrived, first cleared" rule, so FIFO (a queue) is the right
     * model. A stack would clear the newest arrival first.</p>
     */
    public static final class CustomsQueue extends CargoQueue<String> {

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



    /**
     * Circular array deque used by the two deque scenarios.
     *
     * <p>A deque (double-ended queue) allows adding and removing at both ends in
     * O(1). The circular buffer keeps a {@code head} index (first element) and a
     * {@code tail} index (next free slot at the back), so neither end needs to
     * shift the other elements.</p>
     */
    public static class CargoDeque<T> {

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
    public static final class RouteDeque extends CargoDeque<String> {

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


    /**
     * Deque scenario #2: a bounded list of recent notifications.
     *
     * <p><b>Why a deque?</b> Notifications are shown newest-first, and only the last
     * few are kept. New alerts go to the front, and when the list is full the oldest
     * alert is removed from the back. Both operations touch an end, so a deque is a
     * natural fit, and it doubles as a bounded history without any shifting.</p>
     */
    public static final class NotificationDeque {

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


    public static void demoAll() {
        System.out.println("\n[1] Static array: rate table");
        demoRateTable();
        System.out.println("\n[2] Static array: status board");
        demoStatusBoard();
        System.out.println("\n[3] Dynamic array: shipment references");
        demoDynamicArray();
        System.out.println("\n[4] Dynamic array: daily shipment counts");
        demoIntHistory();
        System.out.println("\n[5] Stack: container manifest");
        demoManifestStack();
        System.out.println("\n[6] Stack: undo history");
        demoUndoStack();
        System.out.println("\n[7] Queue: support tickets");
        demoSupportQueue();
        System.out.println("\n[8] Queue: customs clearance");
        demoCustomsQueue();
        System.out.println("\n[9] Deque: delivery route");
        demoRouteDeque();
        System.out.println("\n[10] Deque: notifications");
        demoNotificationDeque();
    }

    private static void demoRateTable() {
        StaticRateTable table = new StaticRateTable();
        table.print();
        System.out.println(" road / china-uzbekistan = " + table.rate("road", "china-uzbekistan"));
        System.out.println(" cheapest mode for china-uzbekistan = " + table.cheapestMode("china-uzbekistan"));
        System.out.println(" zone total = " + table.zoneTotal("china-uzbekistan"));
        System.out.printf(" average rate = %.2f%n", table.averageRate());
    }

    private static void demoStatusBoard() {
        StaticStatusBoard board = new StaticStatusBoard();
        board.increment("booked");
        board.increment("booked");
        board.increment("in_transit");
        board.increment("delivered");
        for (String status : board.statuses()) {
            int count = board.count(status);
            if (count > 0) {
                System.out.printf(" %-16s %d (%.1f%%)%n", status, count, board.share(status));
            }
        }
        System.out.println(" total = " + board.total());
        System.out.println(" most common = " + board.mostCommon());
    }

    private static void demoDynamicArray() {
        DynamicArray<String> refs = new DynamicArray<>(2);
        refs.add("CH-0042");
        refs.add("CH-0043");
        refs.add("CH-0044");
        refs.add(1, "CH-0045");
        System.out.println(" values = " + join(refs));
        System.out.println(" size = " + refs.size() + ", capacity = " + refs.capacity());
        System.out.println(" get(2) = " + refs.get(2));
        System.out.println(" indexOf(CH-0044) = " + refs.indexOf("CH-0044"));
        System.out.println(" removeAt(0) = " + refs.removeAt(0));
        System.out.println(" values after remove = " + join(refs));
        System.out.println(" contains(CH-0045) = " + refs.contains("CH-0045"));
        refs.sort(String::compareTo);
        System.out.println(" sorted = " + join(refs));
        refs.trimToSize();
        System.out.println(" capacity after trimToSize = " + refs.capacity());
    }

    private static void demoIntHistory() {
        IntHistory history = new IntHistory();
        history.add(4);
        history.add(7);
        history.add(2);
        history.add(9);
        System.out.println(" days = " + history.size() + ", last 2 = " + join(history.last(2)));
        System.out.println(" sum = " + history.sum());
        System.out.println(" max = " + history.max());
        System.out.printf(" average = %.2f%n", history.average());
        System.out.println(" removeAt(1) = " + history.removeAt(1) + ", size now = " + history.size());
    }

    private static void demoManifestStack() {
        ManifestStack manifest = new ManifestStack();
        manifest.load("BOX-001", 12.5);
        manifest.load("BOX-002", 8.0);
        manifest.load("BOX-003", 20.0);
        System.out.println(" boxes = " + manifest.boxCount() + ", total kg = " + manifest.totalWeight());
        System.out.println(" at the door = " + manifest.nextAtDoor());
        System.out.println(" find(BOX-002) = " + manifest.find("BOX-002"));
        System.out.println(" unloadNext() = " + manifest.unloadNext());
        System.out.println(" unload order = " + manifest.unloadAll());
        System.out.println(" empty after unload = " + manifest.isEmpty());
    }

    private static void demoUndoStack() {
        UndoStack undo = new UndoStack();
        undo.record("Created client CL-0001");
        undo.record("Changed phone of CL-0001");
        undo.record("Deactivated CL-0002");
        System.out.println(" canUndo = " + undo.canUndo() + ", history = " + undo.historySize());
        System.out.println(" peekLast = " + undo.peekLast());
        System.out.println(" recent(2) = " + undo.recent(2));
        System.out.println(" undo() = " + undo.undo());
        System.out.println(" history after undo = " + undo.historySize());
        undo.clearHistory();
        System.out.println(" history after clear = " + undo.historySize());
    }

    private static void demoSupportQueue() {
        SupportQueue queue = new SupportQueue();
        queue.submit("T-001", "Aziz Karimov", "Change delivery address");
        queue.submit("T-002", "Tashkent Trade", "Invoice copy");
        queue.submit("T-003", "Dilnoza", "Track shipment CH-0042");
        System.out.println(" waiting = " + queue.waiting() + ", next = " + queue.peekNext());
        System.out.println(" position of T-003 = " + queue.positionOf("T-003"));
        System.out.println(" next() = " + queue.next());
        System.out.println(" next() = " + queue.next());
        System.out.println(" waiting now = " + queue.waiting());
    }

    private static void demoCustomsQueue() {
        CustomsQueue queue = new CustomsQueue();
        queue.join("ch-0042");
        queue.join("CH-0043");
        queue.join("CH-0044");
        System.out.println(" pending = " + queue.pending() + ", next = " + queue.nextInLine());
        System.out.println(" contains(CH-0044) = " + queue.contains("CH-0044"));
        System.out.println(" waitAhead(CH-0044) = " + queue.waitAhead("CH-0044"));
        System.out.println(" clearNext() = " + queue.clearNext());
        System.out.println(" pending now = " + queue.pending());
    }

    private static void demoRouteDeque() {
        RouteDeque route = new RouteDeque();
        route.addStop("Guangzhou");
        route.addStop("Almaty");
        route.addStop("Tashkent");
        route.addUrgentStop("Yiwu");
        System.out.println(" route = " + route.route());
        System.out.println(" first = " + route.firstStop() + ", last = " + route.lastStop());
        System.out.println(" stops = " + route.stopCount() + ", contains Almaty = " + route.containsStop("Almaty"));
        System.out.println(" served = " + route.removeFirstStop());
        System.out.println(" cancelled = " + route.removeLastStop());
        System.out.println(" route now = " + route.route());
    }

    private static void demoNotificationDeque() {
        NotificationDeque notes = new NotificationDeque(3);
        notes.push("Shipment CH-0042 booked");
        notes.push("Payment received for INV-2026-0001");
        notes.push("Client CL-0001 updated");
        notes.push("Invoice INV-2026-0002 issued");
        System.out.println(" count = " + notes.count() + ", full = " + notes.isFull());
        System.out.println(" newest = " + notes.newest());
        System.out.println(" oldest = " + notes.oldest());
        System.out.println(" dropOldest() = " + notes.dropOldest());
        System.out.println(" oldest now = " + notes.oldest());
        notes.clear();
        System.out.println(" count after clear = " + notes.count());
    }

    private static String join(DynamicArray<String> values) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (String value : values) {
            if (!first) {
                sb.append(", ");
            }
            sb.append(value);
            first = false;
        }
        return sb.append(']').toString();
    }

    private static String join(int[] values) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(values[i]);
        }
        return sb.append(']').toString();
    }
}
