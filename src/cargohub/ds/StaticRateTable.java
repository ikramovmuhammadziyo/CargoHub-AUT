package cargohub.ds;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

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
public final class StaticRateTable {

    // These arrays are created once and their length never changes.
    private static final String[] MODES = {"road", "rail", "air"};
    private static final String[] ZONES = {"china-uzbekistan", "china-kazakhstan", "local"};
    private static final double[][] RATES = {
            {1200.0, 900.0, 150.0},   // road
            {950.0, 780.0, 120.0},    // rail
            {2400.0, 1900.0, 400.0}   // air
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
