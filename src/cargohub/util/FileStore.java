package cargohub.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;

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
}
