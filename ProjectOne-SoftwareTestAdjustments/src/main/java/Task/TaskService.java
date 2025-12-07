package Task;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.result.DeleteResult;
import com.school.config.MongoConfig;
import com.school.mapper.TaskMapper;
import org.bson.Document;
import static com.mongodb.client.model.Filters.eq;

// TaskService - CS-320 enhanced with MongoDB persistence while preserving all original validation and immutable taskId design
public class TaskService {
    // MongoDB collection replaces HashMap for persistent storage
    private final MongoCollection<Document> tasksCollection;

    // Initialize MongoDB connection
    public TaskService() {
        this.tasksCollection = MongoConfig.getTasksCollection();
    }

    // Add task to MongoDB with duplicate ID validation
    public void addTask(Task task) {
        if (tasksCollection.find(eq("_id", task.getTaskId())).first() != null) {
            throw new IllegalArgumentException("Task ID already exists.");
        }
        tasksCollection.insertOne(TaskMapper.toDocument(task));
    }

    // Delete task from MongoDB with existence validation
    public void deleteTask(String taskId) {
        DeleteResult result = tasksCollection.deleteOne(eq("_id", taskId));
        if (result.getDeletedCount() == 0) {
            throw new IllegalArgumentException("Task ID not found.");
        }
    }

    // Retrieve task from MongoDB, returns null if not found
    public Task getTask(String taskId) {
        Document document = tasksCollection.find(eq("_id", taskId)).first();
        return document != null ? TaskMapper.fromDocument(document) : null;
    }

    // Update task name with validation and MongoDB persistence
    public void updateTaskName(String taskId, String name) {
        Task task = getTask(taskId);
        if (task == null) {
            throw new IllegalArgumentException("Task ID not found.");
        }
        task.setName(name);
        tasksCollection.replaceOne(eq("_id", taskId), TaskMapper.toDocument(task));
    }

    // Update task description with validation and MongoDB persistence
    public void updateTaskDescription(String taskId, String description) {
        Task task = getTask(taskId);
        if (task == null) {
            throw new IllegalArgumentException("Task ID not found.");
        }
        task.setDescription(description);
        tasksCollection.replaceOne(eq("_id", taskId), TaskMapper.toDocument(task));
    }
}