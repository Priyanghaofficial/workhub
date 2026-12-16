package workhub.dao;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import workhub.entity.Entity;

public class MemoryStore<T extends Entity> implements Store<T> {
    private final Map<Integer, T> rows = new LinkedHashMap<>();
    private int nextId = 1;

    public T find(int id) {
        return rows.get(id);
    }

    public List<T> all() {
        return List.copyOf(rows.values());
    }

    public T add(T item) {
        item.setId(nextId++);
        rows.put(item.getId(), item);
        return item;
    }

    public void update(T item) {
        rows.put(item.getId(), item);
    }

    public void delete(int id) {
        rows.remove(id);
    }
}
