package cargohub.ui;

import java.io.EOFException;
import java.io.UncheckedIOException;
import java.util.Scanner;

public final class InputReader {
    private final Scanner scanner = new Scanner(System.in);

    public String readLine() {
        if (!scanner.hasNextLine()) {
            throw new UncheckedIOException(new EOFException("Input closed."));
        }
        return scanner.nextLine().trim();
    }

    public String readPassword() {
        if (System.console() != null) {
            char[] chars = System.console().readPassword();
            if (chars == null) {
                throw new UncheckedIOException(new EOFException("Input closed."));
            }
            System.out.println();
            return new String(chars);
        }
        return readLine();
    }
}
