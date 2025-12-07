package AppointmentTest;

import Appointment.Appointment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import java.util.Date;

class AppointmentTest {

    @Test
    void testAppointmentCreation() {
        Date futureDate = new Date(System.currentTimeMillis() + 86400000); // (24 hours * 60 minutes * 60 seconds * 1000 milliseconds)
        Appointment appointment = new Appointment("00001", futureDate, "Description");
        assertEquals("00001", appointment.getAppointmentId());
        assertEquals(futureDate, appointment.getAppointmentDate());
        assertEquals("Description", appointment.getDescription());
    }

    @Test
    void testAppointmentIdTooLong() {
        Date futureDate = new Date(System.currentTimeMillis() + 86400000);
        assertThrows(IllegalArgumentException.class, () -> 
            new Appointment("12345678901", futureDate, "Description"));
    }

    @Test
    void testAppointmentIdNull() {
        Date futureDate = new Date(System.currentTimeMillis() + 86400000);
        assertThrows(IllegalArgumentException.class, () -> 
            new Appointment(null, futureDate, "Description"));
    }

    @Test
    void testAppointmentDateInPast() {
        Date pastDate = new Date(System.currentTimeMillis() - 86400000); 
        assertThrows(IllegalArgumentException.class, () -> 
            new Appointment("00001", pastDate, "Description"));
    }

    @Test
    void testAppointmentDateNull() {
        assertThrows(IllegalArgumentException.class, () -> 
            new Appointment("00001", null, "Description"));
    }

    @Test
    void testAppointmentDescriptionTooLong() {
        Date futureDate = new Date(System.currentTimeMillis() + 86400000);
        assertThrows(IllegalArgumentException.class, () -> 
            new Appointment("00001", futureDate, "This description is way too long and exceeds fifty characters."));
    }

    @Test
    void testAppointmentDescriptionNull() {
        Date futureDate = new Date(System.currentTimeMillis() + 86400000);
        assertThrows(IllegalArgumentException.class, () -> 
            new Appointment("12345", futureDate, null));
    }
}