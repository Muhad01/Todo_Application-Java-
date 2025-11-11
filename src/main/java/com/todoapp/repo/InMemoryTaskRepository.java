package com.todoapp.repo;

import com.todoapp.model.Task;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryTaskRepository implements TaskRepository {
    protected final Map<UUID, Task> storage = new ConcurrentHashMap<>();

    @Override
    public Task save(Task task) {
        storage.put(task.getId(), task);
        return task;
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Task update(Task task) {
        storage.put(task.getId(), task);
        return task;
    }

    @Override
    public boolean deleteById(UUID id) {
        return storage.remove(id) != null;
    }
}


