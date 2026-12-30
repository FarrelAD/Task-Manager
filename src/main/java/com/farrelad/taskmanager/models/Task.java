package com.farrelad.taskmanager.models;

public class Task {
    private String name;
    private String description;
    private String status; // "To Do", "In Progress", "Done"
    private String dueDate; // Optional ISO yyyy-MM-dd

    public Task(String name, String description, String status) {
        this(name, description, status, "");
    }

    public Task(String name, String description, String status, String dueDate) {
        this.name = name;
        this.description = description;
        this.status = status;
        this.dueDate = dueDate == null ? "" : dueDate;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate == null ? "" : dueDate;
    }

    @Override
    public String toString() {
        return "Task{"
                + "name='"
                + name
                + '\''
                + ", description='"
                + description
                + '\''
                + ", status='"
                + status
                + '\''
                + ", dueDate='"
                + dueDate
                + '\''
                + '}';
    }
}
