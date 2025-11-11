package com.todoapp.model;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class Task implements Serializable {
    private final UUID id;
    private String title;
    private String description;
    private Priority priority;
    private boolean completed;
    private final Instant createdAt;
    private LocalDate dueDate;
    private UUID categoryId;

    public Task(String title, String description, Priority priority) {
        this(UUID.randomUUID(), title, description, priority, false, Instant.now(), null, null);
    }

    public Task(UUID id, String title, String description, Priority priority, boolean completed,
                Instant createdAt, LocalDate dueDate, UUID categoryId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.completed = completed;
        this.createdAt = createdAt == null ? Instant.now() : createdAt;
        this.dueDate = dueDate;
        this.categoryId = categoryId;
    }

    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public Instant getCreatedAt() { return createdAt; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public UUID getCategoryId() { return categoryId; }
    public void setCategoryId(UUID categoryId) { this.categoryId = categoryId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Task)) return false;
        Task task = (Task) o;
        return Objects.equals(id, task.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() { return title; }
}


