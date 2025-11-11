package com.todoapp;

import com.todoapp.controller.TaskController;
import com.todoapp.repo.JsonTaskRepository;
import com.todoapp.service.TaskService;
import com.todoapp.ui.MainFrame;

import javax.swing.*;
import java.nio.file.Path;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Path data = Path.of(System.getProperty("user.home"), ".black_todo", "tasks.json");
            var repo = new JsonTaskRepository(data);
            var service = new TaskService(repo);
            var controller = new TaskController(service);
            var frame = new MainFrame(controller);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}


