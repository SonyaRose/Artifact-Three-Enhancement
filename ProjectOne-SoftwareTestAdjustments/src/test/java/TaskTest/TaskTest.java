package TaskTest;
import Task.Task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class TaskTest {

    @Test
    void testTaskCreationSuccess() {
        Task task = new Task("00001", "TaskName", "Description");
        assertEquals("00001", task.getTaskId());
        assertEquals("TaskName", task.getName());
        assertEquals("Description", task.getDescription());
    }

    
    //Testing ID creation
    @Test
    void testTaskIdTooLong() {
        assertThrows(IllegalArgumentException.class, () -> new Task("12345678901", "TaskName", "Description"));
    }
    @Test
    void testTaskIdNull() {
        assertThrows(IllegalArgumentException.class, () -> new Task(null, "TaskName", "Description"));
    }

    //Testing Name
    @Test
    void testTaskNameTooLong() {
        assertThrows(IllegalArgumentException.class, () -> new Task("00001", "TaskName".repeat(5), "Description"));
    }
    
    @Test
    void testTaskNameNull() {
        assertThrows(IllegalArgumentException.class, () -> new Task("12345", null, "Description"));
    }
    
    //Testing Description
    @Test
    void testTaskDescriptionTooLong() {
        assertThrows(IllegalArgumentException.class, () -> new Task("00001", "TaskName", "Description".repeat(10)));
    }
    @Test
    void testTaskDescriptionNull() {
        assertThrows(IllegalArgumentException.class, () -> new Task("12345", "TaskName", null));
    }
    
    
    //TESTING THE SETTERS
    //Setting Name
    @Test
    void testSetNameTooLong() {
        Task task = new Task("00001", "TaskName", "Description");
        assertThrows(IllegalArgumentException.class, () -> task.setName("TaskName".repeat(5)));
    }
    @Test
    void testSetNameNull() {
        Task task = new Task("00001", "TaskName", "Description");
        assertThrows(IllegalArgumentException.class, () -> task.setName(null));
    }
    
    //Setting Description
    @Test
    void testSetDescriptionTooLong() {
        Task task = new Task("12345", "TaskName", "OldDescription");
        assertThrows(IllegalArgumentException.class, () -> task.setDescription("This description is far too long and exceeds the fifty-character limit."));
    }

    @Test
    void testSetDescriptionNull() {
        Task task = new Task("12345", "TaskName", "OldDescription");
        assertThrows(IllegalArgumentException.class, () -> task.setDescription(null));
    }
}