package cargohub.repository;

public interface Persistable {
    String toLine();

    void fromLine(String line);

    String fileName();
}
