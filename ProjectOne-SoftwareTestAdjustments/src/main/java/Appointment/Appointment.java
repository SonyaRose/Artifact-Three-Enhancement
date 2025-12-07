package Appointment;

import java.util.Date;

/**
 * Appointment - holds appointment data with strict validation
 * Nothing changed here during the HashMap refactor - same rules, same immutability
 * Once you create an appointment, you can't change it (all fields are final)
 */
public class Appointment { 
	private final String appointmentId;   // Max 10 chars, can't be null or changed
	private final Date appointmentDate;   // Must be in the future, can't be changed
	private final String description;     // Max 50 chars, can't be null or changed

	// Creates a new appointment with validation - all fields are locked in forever
	// ID max 10 chars, date must be in future, description max 50 chars
	// We're pretty strict because appointments are important!
	public Appointment(String appointmentId, Date appointmentDate, String description) {
		if (appointmentId == null || appointmentId.length() > 10) {
			throw new IllegalArgumentException("Appointment ID can not be more than 10 character or null.");
		}
		if (appointmentDate == null || appointmentDate.before(new Date())) {
			throw new IllegalArgumentException("Appointment Date cannot be in the past.");
		}
		if (description == null || description.length() > 50) {
			throw new IllegalArgumentException("Description is to long");
		}

        this.appointmentId = appointmentId;
        this.appointmentDate = appointmentDate;
        this.description = description;
    }

    // Just getters here since everything is immutable - no setters needed
    public String getAppointmentId() {
        return appointmentId;
    }

    public Date getAppointmentDate() {
        return appointmentDate;
    }

    public String getDescription() {
        return description;
    }
}