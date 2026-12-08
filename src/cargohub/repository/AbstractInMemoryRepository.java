package cargohub.repository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class AbstractInMemoryRepository<T, ID> implements Repository<T, ID> {
    protected final Map<ID, T> store = new LinkedHashMap<>();

    @Override
    public T findById(ID id) {
        return id == null ? null : store.get(id);
    }

    @Override
    public List<T> findAll() {
        // Dynamic array #1 — grows/shrinks with save()/delete(), unlike a fixed T[].
        return new ArrayList<>(store.values());
    }

    @Override
    public void save(T entity) {
        store.put(idOf(entity), entity);
    }

    @Override
    public void delete(ID id) {
        if (id != null) {
            store.remove(id);
        }
    }

    public boolean exists(ID id) {
        return id != null && store.containsKey(id);
    }

    public int count() {
        return store.size();
    }

    protected abstract ID idOf(T entity);

    public abstract String fileName();

    public abstract void load() throws IOException;

    public abstract void persist() throws IOException;
}
