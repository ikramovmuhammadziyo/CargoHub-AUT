package cargohub.ui;

import java.util.List;

public final class TablePrinter {
    private TablePrinter() {
    }

    /**
     * A table that is read row by row instead of being built in memory first.
     *
     * <p>This exists for the space improvement in ClientScreen: the old code
     * built a {@code List<String[]>} holding every cell of the table (O(rows x
     * cols) extra memory) before printing. This interface lets the printer ask
     * for one cell twice — once to measure, once to print — so only the column
     * widths are kept (O(cols)).</p>
     */
    public interface TableSource {
        int rowCount();

        String cell(int row, int column);

        default boolean rightAlign(int column) {
            return false;
        }
    }

    public static void print(String[] headers, List<String[]> rows) {
        print(headers, rows, null);
    }

    public static void print(String[] headers, List<String[]> rows, boolean[] alignRight) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        // Wrap the already-built rows in a source so the width/printing logic
        // lives in one place.
        print(headers, new TableSource() {
            @Override
            public int rowCount() {
                return rows.size();
            }

            @Override
            public String cell(int row, int column) {
                String[] cells = rows.get(row);
                return column < cells.length ? cells[column] : "";
            }

            @Override
            public boolean rightAlign(int column) {
                return alignRight != null && column < alignRight.length && alignRight[column];
            }
        });
    }

    /**
     * Prints a table directly from a source. Time O(rows * cols); auxiliary
     * space O(cols) for the width array (plus the current output line).
     */
    public static void print(String[] headers, TableSource source) {
        if (source == null || source.rowCount() == 0) {
            return;
        }
        int cols = headers.length;
        int[] width = new int[cols];
        for (int i = 0; i < cols; i++) {
            width[i] = headers[i].length();
        }
        // First pass: measure every column without storing the cells.
        int rowCount = source.rowCount();
        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < cols; c++) {
                String cell = source.cell(r, c);
                int length = cell == null ? 0 : cell.length();
                if (length > width[c]) {
                    width[c] = length;
                }
            }
        }
        String sep = separator(width);
        System.out.println(sep);
        printRow(headers, width, null);
        System.out.println(sep);
        // Second pass: print row by row. No table-sized buffer is created.
        for (int r = 0; r < rowCount; r++) {
            printRow(r, source, width);
        }
        System.out.println(sep);
    }

    private static String separator(int[] width) {
        StringBuilder sb = new StringBuilder("+");
        for (int w : width) {
            sb.append("-".repeat(w + 2)).append("+");
        }
        return sb.toString();
    }

    private static void printRow(String[] cells, int[] width, boolean[] rightAlign) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < width.length; i++) {
            String cell = i < cells.length && cells[i] != null ? cells[i] : "";
            boolean right = rightAlign != null && i < rightAlign.length && rightAlign[i];
            String padded = right ? padLeft(cell, width[i]) : pad(cell, width[i]);
            sb.append(' ').append(padded).append(" |");
        }
        System.out.println(sb);
    }

    private static void printRow(int rowIndex, TableSource source, int[] width) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < width.length; i++) {
            String cell = source.cell(rowIndex, i);
            if (cell == null) {
                cell = "";
            }
            String padded = source.rightAlign(i) ? padLeft(cell, width[i]) : pad(cell, width[i]);
            sb.append(' ').append(padded).append(" |");
        }
        System.out.println(sb);
    }

    private static String pad(String s, int w) {
        if (s.length() >= w) {
            return s;
        }
        return s + " ".repeat(w - s.length());
    }

    private static String padLeft(String s, int w) {
        if (s.length() >= w) {
            return s;
        }
        return " ".repeat(w - s.length()) + s;
    }

    public static String money(Double value) {
        java.math.BigDecimal d = java.math.BigDecimal.valueOf(value == null ? 0.0 : value)
                .setScale(2, java.math.RoundingMode.HALF_UP);
        String plain = d.toPlainString();
        int dot = plain.indexOf('.');
        String whole = plain.substring(0, dot);
        String frac = plain.substring(dot);
        if (whole.startsWith("-")) {
            return "-" + groupDigits(whole.substring(1)) + frac;
        }
        return groupDigits(whole) + frac;
    }

    private static String groupDigits(String digits) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < digits.length(); i++) {
            if (i > 0 && (digits.length() - i) % 3 == 0) {
                sb.append(' ');
            }
            sb.append(digits.charAt(i));
        }
        return sb.toString();
    }
}

/*
=====================================================================
TIME COMPLEXITY - TablePrinter
=====================================================================
print(headers, rows, align) : O(rows * cols). It measures every cell, then
                              prints every cell, so each cell is visited twice
                              (constant factor). The list wrapper is O(1).
print(headers, source)      : O(rows * cols). The first pass measures each
                              column, the second pass prints the rows. Calling
                              source.cell() twice per cell is still O(1) per
                              cell, so the constant factor is 2.
separator(width)            : O(cols * maxWidth). repeat() builds the dashes.
printRow(...)               : O(cols * maxWidth) for the current line.
money(value)                : O(digits) for BigDecimal formatting and the
                              digit-group loop.
groupDigits(digits)         : O(d) where d is the number of digits.
Overall: printing a table is linear in the number of cells, which is the best
possible bound because every cell must be written to the screen.

=====================================================================
SPACE COMPLEXITY - TablePrinter
=====================================================================
print(headers, rows, ...)   : O(1) auxiliary for the wrapper; the caller already
                              owns the O(rows * cols) row list.
print(headers, source)      : O(cols) auxiliary for the width array, plus the
                              current output line. It does NOT build a table-
                              sized copy. This is the improvement: the old
                              ClientScreen built an O(rows * cols) List<String[]>.
separator()                 : O(cols * maxWidth) for the separator string, which
                              is part of the output anyway.
printRow()                  : O(cols * maxWidth) for one line's StringBuilder.
money()                     : O(digits) for the formatted string.
Overall: O(cols) auxiliary (ignoring the unavoidable output strings), compared
with O(rows * cols) before. For 1000 clients and 7 columns that is a real drop
from thousands of array references to a 7-int array.
=====================================================================
*/
