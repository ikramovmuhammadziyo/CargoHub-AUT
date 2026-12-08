package cargohub.util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.function.Function;

public final class FileStore {
    private FileStore() {
    }

    public static List<String> readLines(String fileName) throws IOException {
        Path path = Paths.get(fileName);
        if (!Files.exists(path)) {
            throw new java.io.FileNotFoundException(fileName + " not found (first run?)");
        }
        return Files.readAllLines(path, StandardCharsets.UTF_8);
    }

    public static void writeLines(String fileName, List<String> lines) throws IOException {
        Path path = Paths.get(fileName);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.write(path, lines, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    /**
     * Writes one line at a time instead of building a List first.
     *
     * <p>This is the second space-complexity improvement. The old save path was
     * {@code new ArrayList<>() -> add every line -> Files.write(list)}, which
     * held the whole file in memory (O(n) extra). Here the data is streamed
     * straight to the file, so the extra memory is only the fixed buffer inside
     * {@link BufferedWriter} (O(1) with respect to n).</p>
     */
    public static <T> void writeEach(String fileName, Iterable<T> items,
                                     Function<T, String> toLine) throws IOException {
        Path path = Paths.get(fileName);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (T item : items) {
                writer.write(toLine.apply(item));
                writer.newLine();
            }
        }
    }
}

/*
=====================================================================
TIME COMPLEXITY - FileStore
=====================================================================
readLines()  : O(b) where b is the number of bytes in the file. Files.readAllLines
               reads and splits the whole file once.
writeLines() : O(b). Files.write writes every line.
writeEach()  : O(n) lines / O(b) bytes. The loop calls toLine() once per item
               and writes it, so the work is proportional to the file size.
Overall: file I/O is linear in the file size, which is the best possible bound
because every byte must be read or written.

=====================================================================
SPACE COMPLEXITY - FileStore
=====================================================================
readLines()  : O(n) auxiliary because it returns every line as a list of strings.
writeLines() : O(1) auxiliary in this method, but the caller already built an
               O(n) list of lines before calling it.
writeEach()  : O(1) auxiliary with respect to the number of records. Only the
               writer's fixed internal buffer and one line string at a time are
               in memory. This is the improvement over writeLines().
Overall: readLines is O(n) by nature; writeEach reduces the save path from
O(n) extra memory to O(1).
=====================================================================
*/
