package AppointmentTest;

import Appointment.Appointment;
import Appointment.AppointmentService;
import com.school.config.MongoConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Assumptions;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


class AppointmentServiceMongoTest {
    
    private AppointmentService appointmentService;
    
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
        MongoConfig.clearAppointmentsCollection();
        
        // Create fresh service instance
        appointmentService = new AppointmentService();
    }
    
    @Test
    void testAddAppointmentPersistsToDatabase() {
        // Test that appointments are actually stored in MongoDB and can be retrieved
        Date futureDate = new Date(System.currentTimeMillis() + 86400000); // Tomorrow
        Appointment originalAppointment = new Appointment("APPT001", futureDate, "Database appointment test");
        
        // Add appointment to database
        appointmentService.addAppointment(originalAppointment);
        
        // Retrieve from database
        Appointment retrievedAppointment = appointmentService.getAppointment("APPT001");
        
        // Verify persistence worked
        assertNotNull(retrievedAppointment, "Appointment should be persisted and retrievable from MongoDB");
        assertEquals("APPT001", retrievedAppointment.getAppointmentId(), "Appointment ID should match");
        assertEquals(futureDate, retrievedAppointment.getAppointmentDate(), "Appointment date should match");
        assertEquals("Database appointment test", retrievedAppointment.getDescription(), "Description should match");
    }
    
    @Test
    void testDeleteAppointmentRemovesFromDatabase() {
        // Test that deletions actually remove data from MongoDB
        Date futureDate = new Date(System.currentTimeMillis() + 86400000);
        Appointment appointment = new Appointment("APPT002", futureDate, "Temporary appointment");
        
        // Add appointment to database
        appointmentService.addAppointment(appointment);
        
        // Verify it exists
        assertNotNull(appointmentService.getAppointment("APPT002"), "Appointment should exist after insertion");
        
        // Delete from database
        appointmentService.deleteAppointment("APPT002");
        
        // Verify it's gone from MongoDB
        assertNull(appointmentService.getAppointment("APPT002"), "Appointment should be removed from MongoDB after deletion");
    }
    
    @Test
    void testDuplicateAppointmentIdThrowsException() {
        // Test that MongoDB duplicate prevention works correctly
        Date futureDate1 = new Date(System.currentTimeMillis() + 86400000);
        Date futureDate2 = new Date(System.currentTimeMillis() + 172800000);
        
        Appointment appointment1 = new Appointment("APPT003", futureDate1, "First appointment");
        Appointment appointment2 = new Appointment("APPT003", futureDate2, "Duplicate ID appointment");
        
        // First appointment should insert successfully
        assertDoesNotThrow(() -> appointmentService.addAppointment(appointment1));
        
        // Duplicate ID should be rejected by MongoDB query
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> appointmentService.addAppointment(appointment2));
        assertEquals("Appointment ID already exists.", exception.getMessage());
        
        // Verify original appointment is still in database
        Appointment retrieved = appointmentService.getAppointment("APPT003");
        assertNotNull(retrieved);
        assertEquals("First appointment", retrieved.getDescription(), "Original appointment should remain unchanged");
    }
    
    @Test
    void testDateConflictDetectionInDatabase() {
        // Test that date conflict detection works with MongoDB queries
        Date conflictDate = new Date(System.currentTimeMillis() + 86400000);
        
        Appointment appointment1 = new Appointment("APPT004", conflictDate, "First on this date");
        Appointment appointment2 = new Appointment("APPT005", conflictDate, "Conflict on same date");
        
        // First appointment should insert successfully
        assertDoesNotThrow(() -> appointmentService.addAppointment(appointment1));
        
        // Second appointment on same date should be rejected by MongoDB date query
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> appointmentService.addAppointment(appointment2));
        assertEquals("Date is already booked with another appointment.", exception.getMessage());
        
        // Verify original appointment is still in database
        Appointment retrieved = appointmentService.getAppointment("APPT004");
        assertNotNull(retrieved);
        assertEquals("First on this date", retrieved.getDescription());
    }
    
    @Test
    void testGetAppointmentsByDateFromDatabase() {
        // Test that date-based queries work with MongoDB
        Date testDate = new Date(System.currentTimeMillis() + 86400000);
        Date emptyDate = new Date(System.currentTimeMillis() + 172800000);
        
        // Initially no appointments on any date
        assertNull(appointmentService.getAppointmentsByDate(testDate), "No appointments should exist initially");
        assertNull(appointmentService.getAppointmentsByDate(emptyDate), "Empty date should return null");
        
        // Add appointment to database
        Appointment appointment = new Appointment("APPT006", testDate, "Test date query");
        appointmentService.addAppointment(appointment);
        
        // Verify MongoDB date query works
        List<Appointment> appointmentsOnDate = appointmentService.getAppointmentsByDate(testDate);
        assertNotNull(appointmentsOnDate, "Appointments should be found by date query");
        assertEquals(1, appointmentsOnDate.size(), "Should find one appointment");
        assertEquals("Test date query", appointmentsOnDate.get(0).getDescription());
        
        // Empty date should still return null
        assertNull(appointmentService.getAppointmentsByDate(emptyDate), "Empty date should still return null");
    }
    
    @Test
    void testIsDateAvailableWithDatabase() {
        // Test that date availability checking works with MongoDB
        Date availableDate = new Date(System.currentTimeMillis() + 86400000);
        Date bookedDate = new Date(System.currentTimeMillis() + 172800000);
        
        // Initially both dates should be available
        assertTrue(appointmentService.isDateAvailable(availableDate), "Date should be available initially");
        assertTrue(appointmentService.isDateAvailable(bookedDate), "Date should be available initially");
        
        // Book one date in database
        Appointment appointment = new Appointment("APPT007", bookedDate, "Booked appointment");
        appointmentService.addAppointment(appointment);
        
        // Verify MongoDB availability queries work correctly
        assertTrue(appointmentService.isDateAvailable(availableDate), "Unbooked date should still be available");
        assertFalse(appointmentService.isDateAvailable(bookedDate), "Booked date should not be available");
    }
    
    @Test
    void testDeleteRemovesDateAvailabilityFromDatabase() {
        // Test that deletions properly update date availability in MongoDB
        Date testDate = new Date(System.currentTimeMillis() + 86400000);
        Appointment appointment = new Appointment("APPT008", testDate, "Will be deleted");
        
        // Add appointment - should make date unavailable
        appointmentService.addAppointment(appointment);
        assertFalse(appointmentService.isDateAvailable(testDate), "Date should be unavailable after booking");
        assertNotNull(appointmentService.getAppointmentsByDate(testDate), "Should find appointment by date");
        
        // Delete appointment - should make date available again
        appointmentService.deleteAppointment("APPT008");
        assertTrue(appointmentService.isDateAvailable(testDate), "Date should be available after deletion");
        assertNull(appointmentService.getAppointmentsByDate(testDate), "Should not find appointments after deletion");
    }
    
    @Test
    void testMultipleAppointmentsOnDifferentDates() {
        // Test that multiple appointments persist independently in MongoDB
        Date date1 = new Date(System.currentTimeMillis() + 86400000);   // Tomorrow
        Date date2 = new Date(System.currentTimeMillis() + 172800000);  // Day after
        Date date3 = new Date(System.currentTimeMillis() + 259200000);  // Three days out
        
        Appointment appointment1 = new Appointment("APPT009", date1, "First appointment");
        Appointment appointment2 = new Appointment("APPT010", date2, "Second appointment");
        Appointment appointment3 = new Appointment("APPT011", date3, "Third appointment");
        
        // Add all appointments
        appointmentService.addAppointment(appointment1);
        appointmentService.addAppointment(appointment2);
        appointmentService.addAppointment(appointment3);
        
        // Verify all exist independently in database
        assertNotNull(appointmentService.getAppointment("APPT009"), "First appointment should exist");
        assertNotNull(appointmentService.getAppointment("APPT010"), "Second appointment should exist");
        assertNotNull(appointmentService.getAppointment("APPT011"), "Third appointment should exist");
        
        // Verify date queries work for all
        assertNotNull(appointmentService.getAppointmentsByDate(date1), "First date should have appointment");
        assertNotNull(appointmentService.getAppointmentsByDate(date2), "Second date should have appointment");
        assertNotNull(appointmentService.getAppointmentsByDate(date3), "Third date should have appointment");
        
        // Delete middle appointment
        appointmentService.deleteAppointment("APPT010");
        
        // Verify others remain and date availability updated correctly
        assertNotNull(appointmentService.getAppointment("APPT009"), "First should still exist");
        assertNull(appointmentService.getAppointment("APPT010"), "Deleted should be gone");
        assertNotNull(appointmentService.getAppointment("APPT011"), "Third should still exist");
        
        assertFalse(appointmentService.isDateAvailable(date1), "First date should still be booked");
        assertTrue(appointmentService.isDateAvailable(date2), "Second date should now be available");
        assertFalse(appointmentService.isDateAvailable(date3), "Third date should still be booked");
    }
    
    @Test
    void testNonExistentAppointmentReturnsNull() {
        // Test that querying non-existent appointments returns null (MongoDB behavior)
        Appointment result = appointmentService.getAppointment("NONEXISTENT");
        assertNull(result, "Non-existent appointment should return null from MongoDB");
    }
    
    @Test
    void testDeleteNonExistentAppointmentThrowsException() {
        // Test that MongoDB properly handles deletion of non-existent records
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> appointmentService.deleteAppointment("NONEXISTENT"));
        assertEquals("Appointment ID not found.", exception.getMessage());
    }
    
    @Test
    void testCompleteAppointmentWorkflow() {
        // Test complete lifecycle with date management
        Date appointmentDate = new Date(System.currentTimeMillis() + 86400000);
        
        // Verify date is initially available
        assertTrue(appointmentService.isDateAvailable(appointmentDate), "Date should be available initially");
        
        // Create appointment
        Appointment appointment = new Appointment("WORKFLOW", appointmentDate, "Complete workflow test");
        appointmentService.addAppointment(appointment);
        
        // Verify appointment persisted and date is now booked
        Appointment created = appointmentService.getAppointment("WORKFLOW");
        assertNotNull(created, "Appointment should be created in database");
        assertFalse(appointmentService.isDateAvailable(appointmentDate), "Date should now be booked");
        
        // Verify date query works
        List<Appointment> appointmentsOnDate = appointmentService.getAppointmentsByDate(appointmentDate);
        assertEquals(1, appointmentsOnDate.size(), "Should find one appointment on date");
        
        // Delete appointment
        appointmentService.deleteAppointment("WORKFLOW");
        
        // Verify deletion and date availability restored
        assertNull(appointmentService.getAppointment("WORKFLOW"), "Appointment should be deleted");
        assertTrue(appointmentService.isDateAvailable(appointmentDate), "Date should be available again");
        assertNull(appointmentService.getAppointmentsByDate(appointmentDate), "No appointments should remain on date");
    }
}