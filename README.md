# Black TODO (Java Swing)

A minimalist, beautiful TODO desktop application with a black-and-white theme. Built with Java 17 and Swing, showcasing OOP concepts (classes, inheritance, polymorphism) and clean architecture.

## Run

- Prereqs: Java 17+, Maven
- Build: `mvn -q -DskipTests package`
- Run: `java -jar target/black-todo-1.0.0.jar`

Alternatively, open in IntelliJ/Eclipse as a Maven project and run `com.todoapp.App`.

## Features
- CRUD: Add, read, edit, delete tasks
- Priorities: Low, Medium, High
- Categories: Group tasks
- Sort by priority and completion status
- Dark theme (black as primary color)
- Persistence: data saved to a file in your user folder

## OOP Highlights
- `Task`, `Category`, `Priority` model classes
- `TaskRepository` interface with two implementations:
  - `InMemoryTaskRepository`
  - `FileTaskRepository` (extends in-memory, adds persistence)
- Polymorphism used through the repository interface

## Persistence
Data is stored as JSON at: `%USERPROFILE%/.black_todo/tasks.json`

## Git Quick Start
```bash
git init
git add .
git commit -m "feat: initial black todo app"
```


