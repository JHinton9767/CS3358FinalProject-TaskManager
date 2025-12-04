package cs3354.todo;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskManager {
    private final String dataFile;
    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    public TaskManager(String dataFile) {
        this.dataFile = dataFile;
    }

    // CRUD operations
    public Task addTask(String title, String description, LocalDate dueDate) {
        Task t = new Task(nextId++, title, description, dueDate, false);
        tasks.add(t);
        return t;
    }

    public void deleteTask(Task t) {
        tasks.remove(t);
    }

    public void markCompleted(Task t, boolean completed) {
        t.setCompleted(completed);
    }

    public List<Task> getAllTasks() {
        // return a copy so UI can't modify internal list directly
        return new ArrayList<>(tasks);
    }

    public List<Task> getCompletedTasks() {
        List<Task> completed = new ArrayList<>();
        for (Task t : tasks) {
            if (t.isCompleted()) {
                completed.add(t);
            }
        }
        return completed;
    }

    // Persistence
    public void load() {
        tasks.clear();
        Path path = Paths.get(dataFile);
        if (!Files.exists(path)) {
            return; // nothing to load yet
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            int maxId = 0;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split("\\|", -1); // keep empty strings
                if (parts.length < 5) continue;

                int id = Integer.parseInt(parts[0]);
                String title = parts[1];
                String description = parts[2];
                String dueStr = parts[3];
                boolean completed = Boolean.parseBoolean(parts[4]);

                LocalDate dueDate = dueStr.isEmpty() ? null : LocalDate.parse(dueStr);

                Task t = new Task(id, title, description, dueDate, completed);
                tasks.add(t);
                if (id > maxId) maxId = id;
            }
            nextId = maxId + 1;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void save() {
        Path path = Paths.get(dataFile);
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            for (Task t : tasks) {
                String dueStr = (t.getDueDate() == null) ? "" : t.getDueDate().toString();
                String line = t.getId() + "|" 
                              + t.getTitle() + "|" 
                              + t.getDescription() + "|" 
                              + dueStr + "|" 
                              + t.isCompleted();
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
