package cargohub.repository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class AbstractInMemoryRepository<T, ID> implements Repository<T, ID> {

    // LinkedHashMap keeps insertion order, so findAll() and file saves stay
    // stable and easy to read. Hashing gives O(1) average get/put/remove.
    protected final Map<ID, T> store = new LinkedHashMap<>();

    @Override
    public T findById(ID id) {
        // O(1) average: one hash lookup in the map.
        return id == null ? null : store.get(id);
    }

    @Override
    public List<T> findAll() {
        // O(n) time and O(n) extra space: this is a defensive copy, so callers
        // cannot modify the repository by changing the returned list.
        return new ArrayList<>(store.values());
    }

    /**
     * Read-only live view over the stored values.
     *
     * <p>Space improvement: the old code called {@code findAll()} in read-only
     * paths (search, save, render) and paid a full O(n) copy every time. This
     * view wraps the existing map values, so creating it is O(1) and iterating
     * it is O(n) with no extra storage. It is unmodifiable, so callers cannot
     * break the repository through it.</p>
     */
    public Collection<T> viewAll() {
        return Collections.unmodifiableCollection(store.values());
    }

    @Override
    public void save(T entity) {
        // O(1) average. An existing id is replaced instead of duplicated.
        store.put(idOf(entity), entity);
    }

    @Override
    public void delete(ID id) {
        // O(1) average; a null id is ignored.
        if (id != null) {
            store.remove(id);
        }
    }

    public boolean exists(ID id) {
        // O(1) average hash check.
        return id != null && store.containsKey(id);
    }

    public int count() {
        // O(1): the map already tracks its size.
        return store.size();
    }

    protected abstract ID idOf(T entity);

    public abstract String fileName();

    public abstract void load() throws IOException;

    public abstract void persist() throws IOException;
}

/*
=====================================================================
TIME COMPLEXITY - AbstractInMemoryRepository
=====================================================================
findById(id) : O(1) average. LinkedHashMap.get() hashes the id once and goes
               straight to the bucket; the null check is O(1). Worst case is
               O(n) only if every key collides, which the id strings do not do.
findAll()    : O(n) because the ArrayList constructor copies all n values.
viewAll()    : O(1) to create the unmodifiable wrapper. Walking the view is
               O(n), but the caller only pays for the elements it visits.
save(entity) : O(1) average. put() replaces or inserts one entry.
delete(id)   : O(1) average. remove() unlinks one entry.
exists(id)   : O(1) average. containsKey() hashes the id.
count()      : O(1). size() is stored by the map.
Overall: all single-record operations are O(1) average. Only whole-collection
operations (findAll) are O(n), which is unavoidable because they touch every
record. The earlier findAll() copies in search/save paths were the extra cost
removed by viewAll().

=====================================================================
SPACE COMPLEXITY - AbstractInMemoryRepository
=====================================================================
Main storage : O(n) entries. Each entry stores a key reference, a value
               reference and a LinkedHashMap node, so the overhead is linear.
findById /
save / delete /
exists / count : O(1) auxiliary.
findAll()    : O(n) auxiliary because a new list of n references is returned.
viewAll()    : O(1) auxiliary. The wrapper holds one reference to the map's
               value collection; it does not copy the values. This is the space
               improvement over findAll().
Overall: O(n) for the repository itself, O(1) extra for single-record work.
Read-only screens should use viewAll() so they do not allocate a second O(n)
list on every render.
=====================================================================
*/
