package com.todoapp.controller;

import com.todoapp.model.Priority;
import com.todoapp.model.Task;
import com.todoapp.service.TaskService;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = Objects.requireNonNull(taskService, "taskService");
    }

    public List<Task> loadTasks() {
        return taskService.getTasksSorted();
    }

    public Task add(Task task) {
        return taskService.addTask(task);
    }

    public Task update(Task task) {
        return taskService.updateTask(task);
    }

    public boolean delete(UUID id) {
        return taskService.deleteTask(id);
    }

    public Task toggleCompleted(Task task) {
        task.setCompleted(!task.isCompleted());
        return taskService.updateTask(task);
    }

    public Task changePriority(Task task, Priority priority) {
        task.setPriority(priority);
        return taskService.updateTask(task);
    }
}


