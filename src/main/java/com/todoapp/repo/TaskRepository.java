package com.todoapp.repo;

import com.todoapp.model.Task;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository {
    Task save(Task task);
    Optional<Task> findById(UUID id);
    List<Task> findAll();
    Task update(Task task);
    boolean deleteById(UUID id);
}


