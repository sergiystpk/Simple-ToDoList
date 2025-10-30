package com.ToDoList;

import javax.swing.*;
import java.awt.*;
import java.io.*;

public class Main extends JFrame {
    private DefaultListModel<Task> taskModel;
    private JList<Task> taskList;
    private JTextField inputField;
    private final File saveFile = new File("tasks.txt");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }

    public Main() {
        setTitle("📝 To-Do List");
        setSize(400, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));

        // --- Input panel ---
        inputField = new JTextField();
        JButton addButton = new JButton("Add Task");
        addButton.addActionListener(e -> addTask());

        JPanel inputPanel = new JPanel(new BorderLayout(5,5));
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(addButton, BorderLayout.EAST);

        // --- Task list ---
        taskModel = new DefaultListModel<>();
        taskList = new JList<>(taskModel);
        taskList.setCellRenderer(new TaskRenderer());
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // --- Control buttons ---
        JButton deleteButton = new JButton("Delete Task");
        deleteButton.addActionListener(e -> deleteTask());

        JButton markButton = new JButton("Mark Done");
        markButton.addActionListener(e -> markDone());

        JButton sortButton = new JButton("Sort by Name");
        sortButton.addActionListener(e -> sortTasksByName());

        JPanel controlPanel = new JPanel(new GridLayout(1,3,5,5));
        controlPanel.add(deleteButton);
        controlPanel.add(markButton);
        controlPanel.add(sortButton);

        // --- Layout ---
        add(inputPanel, BorderLayout.NORTH);
        add(new JScrollPane(taskList), BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);

        loadTasks();
        setVisible(true);
    }

    // --- Task actions ---
    private void addTask() {
        String text = inputField.getText().trim();
        if(text.isEmpty()) return;
        taskModel.addElement(new Task(text,false));
        inputField.setText("");
        saveTasks();
    }

    private void deleteTask() {
        int index = taskList.getSelectedIndex();
        if(index != -1) {
            taskModel.remove(index);
            saveTasks();
        }
    }

    private void markDone() {
        int index = taskList.getSelectedIndex();
        if(index != -1) {
            Task t = taskModel.get(index);
            t.done = true;
            taskList.repaint();
            saveTasks();
        }
    }

    private void sortTasksByName() {
        java.util.ArrayList<Task> tasks = java.util.Collections.list(taskModel.elements());
        tasks.sort((a,b) -> a.text.compareToIgnoreCase(b.text));
        taskModel.clear();
        tasks.forEach(taskModel::addElement);
    }

    private void saveTasks() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(saveFile))) {
            for(int i=0;i<taskModel.size();i++) {
                Task t = taskModel.get(i);
                pw.println(t.text + ";" + t.done);
            }
        } catch(IOException e) { e.printStackTrace(); }
    }

    private void loadTasks() {
        if(!saveFile.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(saveFile))) {
            String line;
            while((line=br.readLine())!=null) {
                String[] parts = line.split(";",2);
                if(parts.length==2) {
                    taskModel.addElement(new Task(parts[0], Boolean.parseBoolean(parts[1])));
                }
            }
        } catch(IOException e) { e.printStackTrace(); }
    }

    // --- Task class ---
    static class Task {
        String text;
        boolean done;
        Task(String text, boolean done){ this.text=text; this.done=done;}
        @Override
        public String toString(){ return text; }
    }

    // --- Renderer for task list ---
    static class TaskRenderer extends JLabel implements ListCellRenderer<Task> {
        @Override
        public Component getListCellRendererComponent(JList<? extends Task> list, Task value,
                                                      int index, boolean isSelected, boolean cellHasFocus) {
            setText(value.text);
            setOpaque(true);

            if(value.done) {
                setBackground(new Color(144, 238, 144)); // green background for done
                setForeground(Color.BLACK);
            } else {
                setBackground(Color.WHITE);
                setForeground(Color.BLACK);
            }

            if(isSelected) setBorder(BorderFactory.createLineBorder(Color.GRAY));
            else setBorder(null);

            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            return this;
        }
    }
}
