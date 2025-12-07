package AppointmentTest;

import Appointment.AppointmentService;
import Appointment.Appointment;
import com.school.config.MongoConfig;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Date;

class AppointmentServiceTest {
    private AppointmentService appointmentService;

    @BeforeEach
    void setUp() {
        // Clear MongoDB collections to ensure test isolation
        // This mimics the behavior of in-memory storage where each test starts fresh
        MongoConfig.clearAppointmentsCollection();
        appointmentService = new AppointmentService();
    }

    @Test
    void testAddAppointmentToList() {
        Date futureDate = new Date(System.currentTimeMillis() + 86400000);
        Appointment appointment = new Appointment("00001", futureDate, "Description");
        assertDoesNotThrow(() -> appointmentService.addAppointment(appointment));
        assertEquals("Description", appointmentService.getAppointment("00001").getDescription());
    }

    @Test
    void testAddDuplicateAppointment() {
        Date futureDate = new Date(System.currentTimeMillis() + 86400000);
        Appointment appointment1 = new Appointment("00001", futureDate, "Description");
        Appointment appointment2 = new Appointment("00001", futureDate, "Different Description");
        appointmentService.addAppointment(appointment1);
        assertThrows(IllegalArgumentException.class, () -> appointmentService.addAppointment(appointment2));
    }

    @Test
    void testDeleteAppointment() {
        Date futureDate = new Date(System.currentTimeMillis() + 86400000);
        Appointment appointment = new Appointment("00001", futureDate, "Description");
        appointmentService.addAppointment(appointment);
        assertDoesNotThrow(() -> appointmentService.deleteAppointment("00001"));
        assertNull(appointmentService.getAppointment("00001")); // Verify appointment is gone
    }

    @Test
    void testDeleteNonExistentAppointment() {
        assertThrows(IllegalArgumentException.class, () -> appointmentService.deleteAppointment("00002"));
    }

    @Test
    void testGetNonExistentAppointment() {
        assertNull(appointmentService.getAppointment("99999"));
    }

    @Test
    void testRejectTwoAppointmentsOnSameDate() {
        // Create two appointments with different IDs but same date
        Date sameDate = new Date(System.currentTimeMillis() + 86400000);
        Appointment appointment1 = new Appointment("00001", sameDate, "First appointment");
        Appointment appointment2 = new Appointment("00002", sameDate, "Second appointment");
        
        // First appointment should be added successfully
        assertDoesNotThrow(() -> appointmentService.addAppointment(appointment1));
        
        // Second appointment on same date should be rejected
        assertThrows(IllegalArgumentException.class, () -> 
            appointmentService.addAppointment(appointment2),
            "Should throw exception when trying to book two appointments on the same date");
    }

    @Test
    void testAllowAppointmentsOnDifferentDates() {
        // Create appointments with different IDs and different dates
        Date date1 = new Date(System.currentTimeMillis() + 86400000);  // Tomorrow
        Date date2 = new Date(System.currentTimeMillis() + 172800000); // Day after tomorrow
        
        Appointment appointment1 = new Appointment("00001", date1, "First appointment");
        Appointment appointment2 = new Appointment("00002", date2, "Second appointment");
        
        // Both appointments should be added successfully since dates are different
        assertDoesNotThrow(() -> appointmentService.addAppointment(appointment1));
        assertDoesNotThrow(() -> appointmentService.addAppointment(appointment2));
        
        // Verify both appointments exist
        assertNotNull(appointmentService.getAppointment("00001"));
        assertNotNull(appointmentService.getAppointment("00002"));
        assertEquals("First appointment", appointmentService.getAppointment("00001").getDescription());
        assertEquals("Second appointment", appointmentService.getAppointment("00002").getDescription());
    }

    @Test
    void testDeleteRemovesFromBothMaps() {
        Date futureDate = new Date(System.currentTimeMillis() + 86400000);
        Appointment appointment = new Appointment("00001", futureDate, "Test appointment");
        
        // Add appointment
        appointmentService.addAppointment(appointment);
        
        // Verify it exists in both structures
        assertNotNull(appointmentService.getAppointment("00001"));
        assertNotNull(appointmentService.getAppointmentsByDate(futureDate));
        assertFalse(appointmentService.isDateAvailable(futureDate));
        
        // Delete appointment
        appointmentService.deleteAppointment("00001");
        
        // Verify it's removed from both structures
        assertNull(appointmentService.getAppointment("00001"));
        assertNull(appointmentService.getAppointmentsByDate(futureDate));
        assertTrue(appointmentService.isDateAvailable(futureDate));
    }

    @Test
    void testDateKeyDisappearsAfterDeletingOnlyAppointment() {
        Date futureDate = new Date(System.currentTimeMillis() + 86400000);
        Appointment appointment = new Appointment("00001", futureDate, "Only appointment");
        
        // Add appointment
        appointmentService.addAppointment(appointment);
        
        // Verify date is occupied
        assertFalse(appointmentService.isDateAvailable(futureDate));
        assertNotNull(appointmentService.getAppointmentsByDate(futureDate));
        
        // Delete the only appointment on this date
        appointmentService.deleteAppointment("00001");
        
        // Verify date key disappears entirely (strong coverage test)
        assertTrue(appointmentService.isDateAvailable(futureDate));
        assertNull(appointmentService.getAppointmentsByDate(futureDate));
    }

    @Test
    void testDateConflictErrorMessage() {
        Date sameDate = new Date(System.currentTimeMillis() + 86400000);
        Appointment appointment1 = new Appointment("00001", sameDate, "First");
        Appointment appointment2 = new Appointment("00002", sameDate, "Second");
        
        appointmentService.addAppointment(appointment1);
        
        // Verify the specific error message for date conflicts
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
            appointmentService.addAppointment(appointment2));
        assertEquals("Date is already booked with another appointment.", exception.getMessage());
    }

    @Test
    void testIsDateAvailableMethod() {
        Date availableDate = new Date(System.currentTimeMillis() + 86400000);
        Date bookedDate = new Date(System.currentTimeMillis() + 172800000);
        
        // Initially both dates should be available
        assertTrue(appointmentService.isDateAvailable(availableDate));
        assertTrue(appointmentService.isDateAvailable(bookedDate));
        
        // Book one date
        Appointment appointment = new Appointment("00001", bookedDate, "Booked appointment");
        appointmentService.addAppointment(appointment);
        
        // Now only one date should be available
        assertTrue(appointmentService.isDateAvailable(availableDate));
        assertFalse(appointmentService.isDateAvailable(bookedDate));
    }

    @Test
    void testGetAppointmentsByDateMethod() {
        Date testDate = new Date(System.currentTimeMillis() + 86400000);
        Date emptyDate = new Date(System.currentTimeMillis() + 172800000);
        
        // Initially no appointments on any date
        assertNull(appointmentService.getAppointmentsByDate(testDate));
        assertNull(appointmentService.getAppointmentsByDate(emptyDate));
        
        // Add appointment
        Appointment appointment = new Appointment("00001", testDate, "Test appointment");
        appointmentService.addAppointment(appointment);
        
        // Verify we can retrieve appointments by date
        assertNotNull(appointmentService.getAppointmentsByDate(testDate));
        assertEquals(1, appointmentService.getAppointmentsByDate(testDate).size());
        assertEquals("Test appointment", appointmentService.getAppointmentsByDate(testDate).get(0).getDescription());
        
        // Empty date should still return null
        assertNull(appointmentService.getAppointmentsByDate(emptyDate));
    }
}