package cs3354.todo;

import java.time.LocalDate;

public class Task {
    private int id;
    private String title;
    private String description;
    private LocalDate dueDate;
    private boolean completed;

    public Task(int id, String title, String description, LocalDate dueDate, boolean completed) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.completed = completed;
    }

    public Task(int id, String title) {
        this(id, title, "", null, false);
    }

    // Getters and setters
    public int getId() {
        return id;
    }

    public void setId(int id) { 
        this.id = id; 
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) { 
        this.title = title; 
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) { 
        this.description = description; 
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) { 
        this.dueDate = dueDate; 
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) { 
        this.completed = completed; 
    }

    @Override
    public String toString() {
        String dateStr = (dueDate == null) ? "" : dueDate.toString();
        String status = completed ? "[X]" : "[ ]";
        return status + " " + title + (dateStr.isEmpty() ? "" : " (due " + dateStr + ")");
    }
}
