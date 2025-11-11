package com.todoapp.ui;

import com.todoapp.controller.TaskController;
import com.todoapp.model.Priority;
import com.todoapp.model.Task;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class MainFrame extends JFrame {
    private final TaskController taskController;
    private final DefaultListModel<Task> taskListModel = new DefaultListModel<>();
    private final JList<Task> taskList = new JList<>(taskListModel);
    private final JLabel statusLabel = new JLabel();
    // classic UI doesn't expose search/filters
    private List<Task> allTasks;

    // Modern professional color scheme
    private final Color COLOR_BG = new Color(255, 255, 255);
    private final Color COLOR_PANEL = new Color(250, 250, 250);
    private final Color COLOR_TEXT = new Color(30, 30, 30);
    private final Color COLOR_ACCENT = new Color(70, 130, 180);
    private final Color COLOR_BORDER = new Color(220, 220, 220);
    private final Color COLOR_STATUS_BAR = new Color(50, 50, 50);
    private final Color COLOR_BUTTON = new Color(240, 240, 240);
    private final Color COLOR_BUTTON_HOVER = new Color(230, 230, 230);
    private final Color COLOR_HIGH_PRIORITY = new Color(220, 53, 69);
    private final Color COLOR_MEDIUM_PRIORITY = new Color(255, 193, 7);
    private final Color COLOR_LOW_PRIORITY = new Color(40, 167, 69);

    public MainFrame(TaskController taskController) {
        this.taskController = taskController;
        setTitle("TODO List Application - Professional Edition");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        initUi();
        refreshTasks();
    }

    private void initUi() {
        getContentPane().setBackground(COLOR_BG);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        header.setBackground(COLOR_BG);
        header.setBorder(new EmptyBorder(8, 8, 4, 8));
        JButton addBtn = createButton("Add Task");
        JButton editBtn = createButton("Edit Task");
        JButton delBtn = createButton("Delete Task");
        JButton toggleBtn = createButton("Mark Done");
        JButton sortBtn = createButton("Sort by Priority");
        header.add(addBtn);
        header.add(editBtn);
        header.add(delBtn);
        header.add(toggleBtn);
        header.add(sortBtn);
        add(header, BorderLayout.NORTH);

        taskList.setCellRenderer(new TaskCellRenderer());
        taskList.setBackground(COLOR_PANEL);
        taskList.setForeground(COLOR_TEXT);
        taskList.setSelectionBackground(new Color(225, 235, 255));
        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.getViewport().setBackground(COLOR_PANEL);
        // Enclose the list in a titled border labeled "Tasks"
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(COLOR_BG);
        javax.swing.border.TitledBorder titledBorder =
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(Color.BLACK),
                        "Tasks",
                        javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP);
        center.setBorder(titledBorder);
        center.add(scrollPane, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(Color.WHITE);
        statusBar.setBorder(new CompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDER), new EmptyBorder(8, 12, 8, 12)));
        statusLabel.setForeground(new Color(90, 90, 90));
        statusBar.add(statusLabel, BorderLayout.WEST);
        add(statusBar, BorderLayout.SOUTH);

        // Wire actions
        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        delBtn.addActionListener(e -> onDelete());
        toggleBtn.addActionListener(e -> onToggleComplete());
        sortBtn.addActionListener(e -> sortByPriority());
    }

    private JButton createButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(Color.WHITE);
        b.setForeground(COLOR_ACCENT);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        return b;
    }

    private void refreshTasks() {
        allTasks = taskController.loadTasks();
        applyFilters();
    }

    private void applyFilters() {
        List<Task> items = allTasks == null ? java.util.List.of() : allTasks;
        taskListModel.clear();
        for (Task t : items) taskListModel.addElement(t);
        updateStatusBar();
    }

    private void sortByPriority() {
        if (allTasks == null) return;
        allTasks = allTasks.stream()
                .sorted(java.util.Comparator.comparing((Task t) -> t.getPriority() == null ? 0 : t.getPriority().getWeight()).reversed())
                .collect(Collectors.toList());
        applyFilters();
    }

    private void updateStatusBar() {
        long total = allTasks == null ? 0 : allTasks.size();
        long done = allTasks == null ? 0 : allTasks.stream().filter(Task::isCompleted).count();
        long pending = total - done;
        statusLabel.setText("Total tasks: " + total + " | Done: " + done + " | Pending: " + pending);
    }

    private void onAdd() {
        TaskDialog dialog = new TaskDialog(this, null);
        Task t = dialog.showDialog();
        if (t != null) {
            taskController.add(t);
            refreshTasks();
        }
    }

    private Task getSelectedOrWarn() {
        Task t = taskList.getSelectedValue();
        if (t == null) JOptionPane.showMessageDialog(this, "Select a task first.", "Info", JOptionPane.INFORMATION_MESSAGE);
        return t;
    }

    private void onEdit() {
        Task selected = getSelectedOrWarn();
        if (selected == null) return;
        TaskDialog dialog = new TaskDialog(this, selected);
        Task updated = dialog.showDialog();
        if (updated != null) {
            taskController.update(updated);
            refreshTasks();
        }
    }

    private void onDelete() {
        Task selected = getSelectedOrWarn();
        if (selected == null) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this task?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            taskController.delete(selected.getId());
            refreshTasks();
        }
    }

    private void onToggleComplete() {
        Task selected = getSelectedOrWarn();
        if (selected == null) return;
        taskController.toggleCompleted(selected);
        refreshTasks();
    }

    private void onChangePriority() {
        Task selected = getSelectedOrWarn();
        if (selected == null) return;
        Priority[] values = Priority.values();
        Priority p = (Priority) JOptionPane.showInputDialog(this, "Select priority", "Priority",
                JOptionPane.PLAIN_MESSAGE, null, values, selected.getPriority());
        if (p != null) {
            taskController.changePriority(selected, p);
            refreshTasks();
        }
    }

    private class TaskCellRenderer extends JPanel implements ListCellRenderer<Task> {
        private final JLabel title = new JLabel();
        private final JLabel meta = new JLabel();
        private final JLabel actions = new JLabel();

        TaskCellRenderer() {
            setLayout(new BorderLayout());
            setBorder(new CompoundBorder(BorderFactory.createLineBorder(Color.BLACK),
                    new EmptyBorder(10, 12, 10, 12)));
            setBackground(COLOR_PANEL);
            title.setForeground(COLOR_TEXT);
            meta.setForeground(new Color(100, 100, 100));
            title.setFont(title.getFont().deriveFont(Font.PLAIN, 16f));
            add(title, BorderLayout.NORTH);
            add(meta, BorderLayout.SOUTH);
            actions.setForeground(COLOR_ACCENT);
            add(actions, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Task> list, Task value, int index, boolean isSelected, boolean cellHasFocus) {
            String prefix = value.isCompleted() ? "✓ " : "";
            title.setText(prefix + value.getTitle());

            // Classic trailing meta: "(HIGH) [URGENT]"
            String pr = value.getPriority() == null ? "" : ("(" + value.getPriority().name() + ")");
            String urg = (value.getPriority() == Priority.HIGH && !value.isCompleted()) ? " [URGENT]" : "";
            meta.setText((pr + (pr.isEmpty() ? "" : " ") + urg).trim());

            Color prColor = switch (value.getPriority() == null ? Priority.MEDIUM : value.getPriority()) {
                case HIGH -> COLOR_HIGH_PRIORITY;
                case MEDIUM -> COLOR_MEDIUM_PRIORITY;
                case LOW -> COLOR_LOW_PRIORITY;
            };
            meta.setForeground(new Color(100, 100, 100));
            title.setForeground(COLOR_TEXT);

            // Background on selection
            setBackground(isSelected ? new Color(235, 243, 255) : COLOR_PANEL);

            // Overdue cue
            if (value.getDueDate() != null && !value.isCompleted() && value.getDueDate().isBefore(LocalDate.now())) {
                title.setForeground(COLOR_HIGH_PRIORITY);
            }
            return this;
        }
    }

    private class TaskDialog extends JDialog {
        private Task workingCopy;
        private boolean saved = false;

        private final JTextField titleField = new JTextField();
        private final JTextArea descriptionArea = new JTextArea(5, 30);
        private final JComboBox<Priority> priorityBox = new JComboBox<>(Priority.values());
        private final JCheckBox urgentBox = new JCheckBox("Urgent Task");
        private final JTextField dueField = new JTextField();

        TaskDialog(Frame owner, Task initial) {
            super(owner, true);
            setTitle(initial == null ? "Add Task" : "Edit Task");
            setMinimumSize(new Dimension(520, 360));
            getContentPane().setBackground(Color.WHITE);
            JPanel panel = new JPanel();
            panel.setBackground(COLOR_PANEL);
            panel.setBorder(new EmptyBorder(12, 12, 12, 12));
            panel.setLayout(new GridBagLayout());
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(6, 6, 6, 6);
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1.0; // allow fields to stretch

            // Wider inputs
            titleField.setColumns(24);
            descriptionArea.setColumns(24);
            dueField.setColumns(24);

            int row = 0;
            c.gridx = 0; c.gridy = row; panelAdd(panel, c, label("Title:"));
            c.gridx = 1; c.gridy = row++; panelAdd(panel, c, style(titleField));
            c.gridx = 0; c.gridy = row; panelAdd(panel, c, label("Description:"));
            c.gridx = 1; c.gridy = row++; panelAdd(panel, c, scroll(style(descriptionArea)));
            c.gridx = 0; c.gridy = row; panelAdd(panel, c, label("Priority:"));
            c.gridx = 1; c.gridy = row++; panelAdd(panel, c, style(priorityBox));
            // Urgent flag
            urgentBox.setBackground(COLOR_PANEL);
            urgentBox.setForeground(COLOR_TEXT);
            c.gridx = 1; c.gridy = row++; panelAdd(panel, c, urgentBox);
            // Due date (only if urgent)
            c.gridx = 0; c.gridy = row; panelAdd(panel, c, label("Due Date (if urgent):"));
            style(dueField);
            c.gridx = 1; c.gridy = row++; panelAdd(panel, c, dueField);

            JButton save = new JButton("OK");
            style(save);
            save.addActionListener(e -> { saved = true; dispose(); });
            JButton cancel = new JButton("Cancel");
            style(cancel);
            cancel.addActionListener(e -> { saved = false; dispose(); });

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttons.setBackground(Color.WHITE);
            buttons.add(save); buttons.add(cancel);

            add(panel, BorderLayout.CENTER);
            add(buttons, BorderLayout.SOUTH);

            if (initial != null) {
                workingCopy = initial;
                titleField.setText(initial.getTitle());
                descriptionArea.setText(initial.getDescription());
                priorityBox.setSelectedItem(initial.getPriority());
                if (initial.getDueDate() != null) {
                    urgentBox.setSelected(true);
                    dueField.setText(initial.getDueDate().toString());
                } else {
                    urgentBox.setSelected(false);
                }
            }
            // Enable/disable due date by urgent checkbox
            dueField.setEnabled(urgentBox.isSelected());
            urgentBox.addActionListener(e -> {
                boolean enabled = urgentBox.isSelected();
                dueField.setEnabled(enabled);
                if (!enabled) dueField.setText("");
            });
        }

        private JScrollPane scroll(JComponent c) {
            JScrollPane sp = new JScrollPane(c);
            sp.getViewport().setBackground(COLOR_PANEL);
            sp.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
            return sp;
        }

        private JLabel label(String text) {
            JLabel l = new JLabel(text);
            l.setForeground(COLOR_TEXT);
            return l;
        }

        private <T extends JComponent> T style(T c) {
            c.setBackground(Color.WHITE);
            c.setForeground(COLOR_TEXT);
            if (c instanceof JTextArea ta) {
                ta.setLineWrap(true);
                ta.setWrapStyleWord(true);
            }
            if (c instanceof JComboBox<?>) {
                ((JComboBox<?>) c).setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
            } else {
                c.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
            }
            return c;
        }

        private void panelAdd(JPanel panel, GridBagConstraints c, JComponent comp) {
            panel.add(comp, c);
        }

        Task showDialog() {
            setLocationRelativeTo(getOwner());
            setVisible(true);
            if (!saved) return null;
            String title = titleField.getText().trim();
            if (title.isEmpty()) return null;
            String desc = descriptionArea.getText().trim();
            Priority p = (Priority) priorityBox.getSelectedItem();
            LocalDate due = null;
            if (urgentBox.isSelected() && !dueField.getText().trim().isEmpty()) {
                try { due = LocalDate.parse(dueField.getText().trim()); } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Invalid date. Use YYYY-MM-DD.", "Invalid date", JOptionPane.WARNING_MESSAGE);
                    return null;
                }
            }
            if (workingCopy == null) {
                Task t = new Task(title, desc, p);
                t.setDueDate(due);
                return t;
            } else {
                workingCopy.setTitle(title);
                workingCopy.setDescription(desc);
                workingCopy.setPriority(p);
                workingCopy.setDueDate(due);
                return workingCopy;
            }
        }
    }
}


