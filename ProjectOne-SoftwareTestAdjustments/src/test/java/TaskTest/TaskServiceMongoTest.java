package TaskTest;

import Task.Task;
import Task.TaskService;
import com.school.config.MongoConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Assumptions;

import static org.junit.jupiter.api.Assertions.*;


class TaskServiceMongoTest {
    
    private TaskService taskService;
    
    @BeforeAll
    static void checkMongoAvailability() {
        // Skip tests if MongoDB is not available
        Assumptions.assumeTrue(MongoConfig.isMongoDBAvailable(), 
            "MongoDB is not available - skipping integration tests");
    }
    
    @BeforeEach
    void setUp() {
        // Clear the MongoDB collection to ensure test isolation
        // This guarantees each test starts with an empty database
        MongoConfig.clearTasksCollection();
        
        // Create fresh service instance
        taskService = new TaskService();
    }
    
    @Test
    void testAddTaskPersistsToDatabase() {
        // Test that tasks are actually stored in MongoDB and can be retrieved
        Task originalTask = new Task("TASK001", "Database Task", "Test MongoDB integration");
        
        // Add task to database
        taskService.addTask(originalTask);
        
        // Retrieve from database
        Task retrievedTask = taskService.getTask("TASK001");
        
        // Verify persistence worked
        assertNotNull(retrievedTask, "Task should be persisted and retrievable from MongoDB");
        assertEquals("TASK001", retrievedTask.getTaskId(), "Task ID should match");
        assertEquals("Database Task", retrievedTask.getName(), "Task name should match");
        assertEquals("Test MongoDB integration", retrievedTask.getDescription(), "Task description should match");
    }
    
    @Test
    void testDeleteTaskRemovesFromDatabase() {
        // Test that deletions actually remove data from MongoDB
        Task task = new Task("TASK002", "Temporary Task", "Will be deleted");
        
        // Add task to database
        taskService.addTask(task);
        
        // Verify it exists
        assertNotNull(taskService.getTask("TASK002"), "Task should exist after insertion");
        
        // Delete from database
        taskService.deleteTask("TASK002");
        
        // Verify it's gone from MongoDB
        assertNull(taskService.getTask("TASK002"), "Task should be removed from MongoDB after deletion");
    }
    
    @Test
    void testDuplicateTaskIdThrowsException() {
        // Test that MongoDB duplicate prevention works correctly
        Task task1 = new Task("TASK003", "First Task", "Original task");
        Task task2 = new Task("TASK003", "Second Task", "Duplicate ID task");
        
        // First task should insert successfully
        assertDoesNotThrow(() -> taskService.addTask(task1));
        
        // Duplicate ID should be rejected by MongoDB query
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> taskService.addTask(task2));
        assertEquals("Task ID already exists.", exception.getMessage());
        
        // Verify original task is still in database
        Task retrieved = taskService.getTask("TASK003");
        assertNotNull(retrieved);
        assertEquals("First Task", retrieved.getName(), "Original task should remain unchanged");
    }
    
    @Test
    void testUpdateTaskNamePersistsToDatabase() {
        // Test that task name updates are actually saved to MongoDB
        Task task = new Task("TASK004", "Old Name", "Task description");
        
        // Add to database
        taskService.addTask(task);
        
        // Update name
        taskService.updateTaskName("TASK004", "New Name");
        
        // Retrieve updated task from database
        Task updatedTask = taskService.getTask("TASK004");
        
        // Verify name change was persisted to MongoDB
        assertNotNull(updatedTask, "Updated task should still exist in database");
        assertEquals("TASK004", updatedTask.getTaskId(), "ID should remain unchanged");
        assertEquals("New Name", updatedTask.getName(), "Name update should persist");
        assertEquals("Task description", updatedTask.getDescription(), "Description should remain unchanged");
    }
    
    @Test
    void testUpdateTaskDescriptionPersistsToDatabase() {
        // Test that task description updates are actually saved to MongoDB
        Task task = new Task("TASK005", "Task Name", "Old description");
        
        // Add to database
        taskService.addTask(task);
        
        // Update description
        taskService.updateTaskDescription("TASK005", "New description");
        
        // Retrieve updated task from database
        Task updatedTask = taskService.getTask("TASK005");
        
        // Verify description change was persisted to MongoDB
        assertNotNull(updatedTask, "Updated task should still exist in database");
        assertEquals("TASK005", updatedTask.getTaskId(), "ID should remain unchanged");
        assertEquals("Task Name", updatedTask.getName(), "Name should remain unchanged");
        assertEquals("New description", updatedTask.getDescription(), "Description update should persist");
    }
    
    @Test
    void testMultipleTasksPersistIndependently() {
        // Test that multiple tasks can coexist in MongoDB
        Task task1 = new Task("TASK006", "First Task", "First description");
        Task task2 = new Task("TASK007", "Second Task", "Second description");
        Task task3 = new Task("TASK008", "Third Task", "Third description");
        
        // Add all tasks
        taskService.addTask(task1);
        taskService.addTask(task2);
        taskService.addTask(task3);
        
        // Verify all exist independently in database
        Task retrieved1 = taskService.getTask("TASK006");
        Task retrieved2 = taskService.getTask("TASK007");
        Task retrieved3 = taskService.getTask("TASK008");
        
        assertNotNull(retrieved1, "First task should exist");
        assertNotNull(retrieved2, "Second task should exist");
        assertNotNull(retrieved3, "Third task should exist");
        
        assertEquals("First Task", retrieved1.getName());
        assertEquals("Second Task", retrieved2.getName());
        assertEquals("Third Task", retrieved3.getName());
        
        // Delete one and verify others remain
        taskService.deleteTask("TASK007");
        
        assertNotNull(taskService.getTask("TASK006"), "First task should still exist");
        assertNull(taskService.getTask("TASK007"), "Deleted task should be gone");
        assertNotNull(taskService.getTask("TASK008"), "Third task should still exist");
    }
    
    @Test
    void testNonExistentTaskReturnsNull() {
        // Test that querying non-existent tasks returns null (MongoDB behavior)
        Task result = taskService.getTask("NONEXISTENT");
        assertNull(result, "Non-existent task should return null from MongoDB");
    }
    
    @Test
    void testDeleteNonExistentTaskThrowsException() {
        // Test that MongoDB properly handles deletion of non-existent records
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> taskService.deleteTask("NONEXISTENT"));
        assertEquals("Task ID not found.", exception.getMessage());
    }
    
    @Test
    void testUpdateNonExistentTaskThrowsException() {
        // Test that MongoDB properly handles updates of non-existent records
        assertThrows(IllegalArgumentException.class,
            () -> taskService.updateTaskName("NONEXISTENT", "Test Name"));
        assertThrows(IllegalArgumentException.class,
            () -> taskService.updateTaskDescription("NONEXISTENT", "Test Description"));
    }
    
    @Test
    void testCompleteTaskWorkflow() {
        // Test complete lifecycle: create -> update -> verify -> delete
        Task task = new Task("WORKFLOW", "Initial Task", "Initial description");
        
        // Create
        taskService.addTask(task);
        Task created = taskService.getTask("WORKFLOW");
        assertNotNull(created, "Task should be created in database");
        
        // Update both fields
        taskService.updateTaskName("WORKFLOW", "Updated Task");
        taskService.updateTaskDescription("WORKFLOW", "Updated description");
        
        // Verify updates persisted
        Task updated = taskService.getTask("WORKFLOW");
        assertEquals("Updated Task", updated.getName(), "Name should be updated");
        assertEquals("Updated description", updated.getDescription(), "Description should be updated");
        
        // Delete
        taskService.deleteTask("WORKFLOW");
        Task deleted = taskService.getTask("WORKFLOW");
        assertNull(deleted, "Task should be deleted from database");
    }
}