package cargohub.util;

import java.util.HashMap;
import java.util.Map;

public final class IdGenerator {
    private static final Map<String, Integer> counters = new HashMap<>();

    private IdGenerator() {
    }

    public static String next(String prefix) {
        int n = counters.merge(prefix, 1, Integer::sum);
        return prefix + String.format("-%04d", n);
    }

    public static void noteExisting(String id) {
        if (id == null) {
            return;
        }
        int i = id.lastIndexOf('-');
        if (i < 1) {
            return;
        }
        try {
            int n = Integer.parseInt(id.substring(i + 1));
            counters.merge(id.substring(0, i), n, Math::max);
        } catch (NumberFormatException ignored) {
            // not an id we manage
        }
    }
}
