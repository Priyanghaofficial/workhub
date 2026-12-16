package workhub.dao;

import java.util.List;
import java.util.function.Supplier;
import workhub.entity.Entity;

public interface Store<T extends Entity> {
    T find(int id);
    List<T> all();
    T add(T item);
    void update(T item);
    void delete(int id);

    default <R> R transaction(Supplier<R> action) {
        return action.get();
    }
}
