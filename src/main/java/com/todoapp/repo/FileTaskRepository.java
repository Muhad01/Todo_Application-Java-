package com.todoapp.repo;

import com.todoapp.model.Task;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FileTaskRepository extends InMemoryTaskRepository {
    private final Path dataFile;

    public FileTaskRepository(Path dataFile) {
        this.dataFile = dataFile;
        loadFromDisk();
    }

    @Override
    public Task save(Task task) {
        Task t = super.save(task);
        persist();
        return t;
    }

    @Override
    public Task update(Task task) {
        Task t = super.update(task);
        persist();
        return t;
    }

    @Override
    public boolean deleteById(UUID id) {
        boolean removed = super.deleteById(id);
        if (removed) persist();
        return removed;
    }

    public synchronized void persist() {
        try {
            Files.createDirectories(dataFile.getParent());
            try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(dataFile))) {
                oos.writeObject(new ArrayList<>(storage.values()));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private synchronized void loadFromDisk() {
        if (!Files.exists(dataFile)) return;
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(dataFile))) {
            Object obj = ois.readObject();
            if (obj instanceof List<?>) {
                for (Object o : (List<?>) obj) {
                    if (o instanceof Task) {
                        Task t = (Task) o;
                        storage.put(t.getId(), t);
                    }
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            // If corrupt, start clean
            try { Files.deleteIfExists(dataFile); } catch (IOException ignored) {}
        }
    }
}


