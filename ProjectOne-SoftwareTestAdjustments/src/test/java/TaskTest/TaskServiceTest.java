package TaskTest;
import Task.Task;
import Task.TaskService;
import com.school.config.MongoConfig;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TaskServiceTest {
    private TaskService taskService;

    @BeforeEach
    void setUp() {
        // Clear MongoDB collections to ensure test isolation
        // This mimics the behavior of in-memory storage where each test starts fresh
        MongoConfig.clearTasksCollection();
        taskService = new TaskService();
    }

    @Test
    void testAddTask() {
        Task task = new Task("000001", "TaskName", "Description");
        assertDoesNotThrow(() -> taskService.addTask(task));
    }

    @Test
    void testAddDuplicateTask() {
        Task task1 = new Task("000001", "TaskName", "Description");
        Task task2 = new Task("000001", "DifferentName", "Different Description");
        taskService.addTask(task1);
        assertThrows(IllegalArgumentException.class, () -> taskService.addTask(task2));
    }

    @Test
    void testDeleteTask() {
        Task task = new Task("000001", "TaskName", "Description");
        taskService.addTask(task);
        assertDoesNotThrow(() -> taskService.deleteTask("000001"));
        assertNull(taskService.getTask("000001")); // Verify task is gone
    }

    @Test
    void testDeleteNonExistentTask() {
        assertThrows(IllegalArgumentException.class, () -> taskService.deleteTask("99999"));
    }

    @Test
    void testGetNonExistentTask() {
        assertNull(taskService.getTask("99999"));
    }

    @Test
    void testUpdateNonExistentTask() {
        assertThrows(IllegalArgumentException.class, () -> taskService.updateTaskName("99999", "NewName"));
        assertThrows(IllegalArgumentException.class, () -> taskService.updateTaskDescription("99999", "NewDesc"));
    }

    @Test
    void testUpdateTaskName() {
        Task task = new Task("000001", "TaskName", "Description");
        taskService.addTask(task);
        taskService.updateTaskName("000001", "NewName");
        assertEquals("NewName", taskService.getTask("000001").getName());
    }

    @Test
    void testUpdateTaskDescription() {
        Task task = new Task("000001", "TaskName", "Description");
        taskService.addTask(task);
        taskService.updateTaskDescription("000001", "NewDescription");
        assertEquals("NewDescription", taskService.getTask("000001").getDescription());
    }
}