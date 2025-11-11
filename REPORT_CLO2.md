# Requirements & Design (CLO 2)

## Requirements
- Users can create, read, update, delete (CRUD) tasks.
- Users can set priority: Low, Medium, High.
- Users can mark tasks as completed.
- Users can group tasks into categories.
- Tasks should be sorted primarily by priority (High → Low), then by completion (incomplete first), then by creation time.
- UI uses a black-and-white theme with black as the major color.
- Data persists locally between runs.

## Non-Functional
- Desktop application (Java Swing), responsive UI.
- Clear separation of concerns (model, repository, UI).
- Demonstrate OOP: classes, inheritance, polymorphism.

## High-Level Design
- Model layer: `Task`, `Category`, `Priority`.
- Repository layer: `TaskRepository` (interface), `InMemoryTaskRepository` (concrete), `JsonTaskRepository` (inherits from in-memory and persists to JSON). This shows inheritance and polymorphism via substitutable repository implementations.
- Service layer: `TaskService` (sorting, high-level operations).
- UI layer: `MainFrame` (Swing), with lists for categories/tasks and dialogs for CRUD.

## Persistence
Data is stored as JSON at: `%USERPROFILE%/.black_todo/tasks.json` using a lightweight JSON serializer/deserializer inside the repository.

## Data Structures
- `List<Task>` for tasks; `Map<UUID, Category>` for categories.
- `Task` has: id (UUID), title, description, priority, completed (boolean), createdAt (Instant), dueDate (optional), categoryId (optional).

## Key Flows
1. Add task → dialog → validate → repository.save → refresh list.
2. Edit task → dialog with current values → repository.update → refresh list.
3. Delete task → confirmation → repository.delete → refresh list.
4. Toggle complete → repository.update → refresh list.
5. Change priority → repository.update → refresh sorted view.

## Rationale for Swing
- Swing ships with the JDK, avoiding external dependencies and simplifying setup in constrained environments.


