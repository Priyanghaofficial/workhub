package workhub.service.implementation;

import workhub.dao.Store;

import workhub.entity.Entity;
import workhub.exception.EmployeeNotFoundException;

abstract class Service<T extends Entity> {
    protected final Store<T> store;
    private final String name;

    Service(Store<T> store, String name) {
        this.store = store;
        this.name = name;
    }

    T find(int id) {
        T item = store.find(id);
        if (item != null) return item;
        if (name.equals("Employee")) throw new EmployeeNotFoundException("Employee " + id + " was not found.");
        throw new IllegalArgumentException(name + " " + id + " was not found.");
    }

    T add(T item) {
        return store.transaction(() -> {
            validate(item);
            return store.add(item);
        });
    }

    void update(T item) {
        store.transaction(() -> {
            T previous = find(item.getId());
            validateUpdate(item, previous);
            store.update(item);
            return null;
        });
    }

    void delete(int id) {
        store.transaction(() -> {
            find(id);
            store.delete(id);
            return null;
        });
    }

    void validate(T item) {
    }

    void validateUpdate(T item, T previous) {
        validate(item);
    }
}
