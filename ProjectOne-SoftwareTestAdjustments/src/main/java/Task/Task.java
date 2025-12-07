package Task;

/**
 * Task - represents a single task with an ID, name, and description
 * The HashMap refactor didn't touch this class at all - same validation, same behavior
 * It's a straightforward data class with some fields you can change and one you can't
 */
public class Task {
    private final String taskId;  // Once set, this never changes
    private String name;          // Can be updated via setter
    private String description;   // Can be updated via setter

    // Creates a new task with validation on all fields
    // Task ID is permanent (max 10 chars), name max 20 chars, description max 50 chars
    // We don't allow nulls anywhere - better to fail fast than deal with problems later
    public Task(String taskId, String name, String description) {
        if (taskId == null || taskId.length() > 10) {
            throw new IllegalArgumentException("Task ID cannot be null or longer than 10 characters.");
        }
        if (name == null || name.length() > 20) {
            throw new IllegalArgumentException("Name cannot be null or longer than 20 characters.");
        }
        if (description == null || description.length() > 50) {
            throw new IllegalArgumentException("Description cannot be null or longer than 50 characters.");
        }
        this.taskId = taskId;
        this.name = name;
        this.description = description;
    }

    // Basic getters - straightforward stuff
    public String getTaskId() {
        return taskId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    // Setters with the same validation as the constructor
    // Keeps data consistent no matter how you update it
    public void setName(String name) {
        if (name == null || name.length() > 20) {
            throw new IllegalArgumentException("Name cannot be null or longer than 20 characters.");
        }
        this.name = name;
    }

    public void setDescription(String description) {
        if (description == null || description.length() > 50) {
            throw new IllegalArgumentException("Description cannot be null or longer than 50 characters.");
        }
        this.description = description;
    }
}