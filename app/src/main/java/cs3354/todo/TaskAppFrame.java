package cs3354.todo;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class TaskAppFrame extends JFrame {

    private final TaskManager manager;
    private final DefaultListModel<Task> listModel = new DefaultListModel<>();
    private final JList<Task> taskList = new JList<>(listModel);

    private final JTextField titleField = new JTextField();
    private final JTextArea descArea = new JTextArea(3, 20);
    private final JTextField dueDateField = new JTextField(); // format: yyyy-MM-dd
    private final JCheckBox showCompletedOnly = new JCheckBox("Show only completed");

    public TaskAppFrame(TaskManager manager) {
        super("ToDo List");
        this.manager = manager;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null); // center

        buildUI();
        refreshTaskList();

        setVisible(true);
    }

    private void buildUI() {
        // Left: list
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.add(new JScrollPane(taskList), BorderLayout.CENTER);
        listPanel.add(showCompletedOnly, BorderLayout.SOUTH);

        // Right: form + buttons
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);

        formPanel.add(new JLabel("Description:"));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        formPanel.add(new JScrollPane(descArea));

        formPanel.add(new JLabel("Due date (yyyy-MM-dd or blank):"));
        formPanel.add(dueDateField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Task");
        JButton deleteButton = new JButton("Delete Task");
        JButton toggleCompleteButton = new JButton("Toggle Complete");

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(toggleCompleteButton);

        formPanel.add(buttonPanel);

        // Top-level layout
        getContentPane().setLayout(new GridLayout(1, 2));
        getContentPane().add(listPanel);
        getContentPane().add(formPanel);

        // Listeners
        addButton.addActionListener(e -> onAddTask());
        deleteButton.addActionListener(e -> onDeleteTask());
        toggleCompleteButton.addActionListener(e -> onToggleComplete());
        showCompletedOnly.addActionListener(e -> refreshTaskList());
    }

    private void onAddTask() {
        String title = titleField.getText().trim();
        String desc = descArea.getText().trim();
        String dueStr = dueDateField.getText().trim();

        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title is required");
            return;
        }

        LocalDate dueDate = null;
        if (!dueStr.isEmpty()) {
            try {
                dueDate = LocalDate.parse(dueStr);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid date format. Use yyyy-MM-dd.");
                return;
            }
        }

        manager.addTask(title, desc, dueDate);
        manager.save();
        clearForm();
        refreshTaskList();
    }

    private void onDeleteTask() {
        Task selected = taskList.getSelectedValue();
        if (selected == null) return;

        manager.deleteTask(selected);
        manager.save();
        refreshTaskList();
    }

    private void onToggleComplete() {
        Task selected = taskList.getSelectedValue();
        if (selected == null) return;

        manager.markCompleted(selected, !selected.isCompleted());
        manager.save();
        refreshTaskList();
    }

    private void refreshTaskList() {
        listModel.clear();
        java.util.List<Task> toShow = showCompletedOnly.isSelected()
                ? manager.getCompletedTasks()
                : manager.getAllTasks();
        for (Task t : toShow) {
            listModel.addElement(t);
        }
    }

    private void clearForm() {
        titleField.setText("");
        descArea.setText("");
        dueDateField.setText("");
    }
}
