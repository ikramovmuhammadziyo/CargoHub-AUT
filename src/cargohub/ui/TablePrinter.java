package cargohub.ui;

import java.util.List;

public final class TablePrinter {
    private TablePrinter() {
    }

    public static void print(String[] headers, List<String[]> rows) {
        print(headers, rows, null);
    }

    public static void print(String[] headers, List<String[]> rows, boolean[] rightAlign) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        int cols = headers.length;
        int[] width = new int[cols];
        for (int i = 0; i < cols; i++) {
            width[i] = headers[i].length();
        }
        for (String[] row : rows) {
            for (int i = 0; i < cols && i < row.length; i++) {
                width[i] = Math.max(width[i], row[i].length());
            }
        }
        String sep = separator(width);
        System.out.println(sep);
        printRow(headers, width, rightAlign);
        System.out.println(sep);
        for (String[] row : rows) {
            printRow(row, width, rightAlign);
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
