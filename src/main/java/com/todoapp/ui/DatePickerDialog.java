package com.todoapp.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;

class DatePickerDialog extends JDialog {
    private LocalDate selected;
    private YearMonth currentMonth;

    private final JPanel daysPanel = new JPanel(new GridLayout(0, 7, 4, 4));
    private final JLabel monthLabel = new JLabel();

    DatePickerDialog(Window owner, LocalDate initial) {
        super(owner, "Select Date", ModalityType.APPLICATION_MODAL);
        this.currentMonth = YearMonth.from(initial != null ? initial : LocalDate.now());
        getContentPane().setBackground(Color.WHITE);
        setMinimumSize(new Dimension(360, 360));
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(8, 8, 8, 8));
        JButton prev = navButton("◀");
        JButton next = navButton("▶");
        prev.addActionListener(e -> { currentMonth = currentMonth.minusMonths(1); refreshDays(); });
        next.addActionListener(e -> { currentMonth = currentMonth.plusMonths(1); refreshDays(); });
        monthLabel.setForeground(Color.BLACK);
        monthLabel.setHorizontalAlignment(SwingConstants.CENTER);
        header.add(prev, BorderLayout.WEST);
        header.add(monthLabel, BorderLayout.CENTER);
        header.add(next, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel names = new JPanel(new GridLayout(1, 7));
        names.setBorder(new EmptyBorder(6, 8, 0, 8));
        names.setBackground(Color.WHITE);
        for (DayOfWeek d : DayOfWeek.values()) {
            JLabel l = new JLabel(d.name().substring(0, 3), SwingConstants.CENTER);
            l.setForeground(new Color(100, 100, 100));
            names.add(l);
        }
        add(names, BorderLayout.CENTER);

        JPanel daysWrap = new JPanel(new BorderLayout());
        daysWrap.setBackground(Color.WHITE);
        daysWrap.setBorder(new EmptyBorder(6, 8, 8, 8));
        daysPanel.setBackground(new Color(248, 248, 248));
        daysWrap.add(daysPanel, BorderLayout.CENTER);
        add(daysWrap, BorderLayout.SOUTH);

        refreshDays();
    }

    private JButton navButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(Color.WHITE);
        b.setForeground(Color.BLACK);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        return b;
    }

    private void refreshDays() {
        monthLabel.setText(currentMonth.getMonth().name() + " " + currentMonth.getYear());
        daysPanel.removeAll();

        LocalDate first = currentMonth.atDay(1);
        int shift = (first.getDayOfWeek().getValue() % 7); // make Sunday = 0
        for (int i = 0; i < shift; i++) {
            daysPanel.add(new JLabel(""));
        }
        int len = currentMonth.lengthOfMonth();
        for (int d = 1; d <= len; d++) {
            final int day = d;
            JButton btn = new JButton(String.valueOf(day));
            btn.setBackground(Color.WHITE);
            btn.setForeground(Color.BLACK);
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
            btn.addActionListener(e -> {
                selected = currentMonth.atDay(day);
                dispose();
            });
            daysPanel.add(btn);
        }
        daysPanel.revalidate();
        daysPanel.repaint();
        pack();
        setLocationRelativeTo(getOwner());
    }

    LocalDate pick() {
        setVisible(true);
        return selected;
    }
}


