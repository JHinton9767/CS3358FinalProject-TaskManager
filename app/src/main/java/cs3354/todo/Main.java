package cs3354.todo;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TaskManager manager = new TaskManager("tasks.txt");
            manager.load();
            new TaskAppFrame(manager);
        });
    }
}
