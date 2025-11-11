package com.todoapp.service;

import com.todoapp.model.Priority;
import com.todoapp.model.Task;
import com.todoapp.repo.TaskRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

public class TaskService {
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public List<Task> getTasksSorted() {
        return repository.findAll().stream()
                .sorted(Comparator
                        .comparing(Task::isCompleted)
                        .thenComparing((Task t) -> t.getPriority() == null ? 0 : t.getPriority().getWeight())
                        .reversed()
                        .thenComparing(Task::getCreatedAt))
                .collect(Collectors.toList());
    }

    public Task addTask(Task task) {
        Objects.requireNonNull(task, "task");
        if (task.getPriority() == null) task.setPriority(Priority.MEDIUM);
        return repository.save(task);
    }

    public Task updateTask(Task task) { return repository.update(task); }

    public boolean deleteTask(UUID id) { return repository.deleteById(id); }
}


