package Appointment;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.result.DeleteResult;
import com.school.config.MongoConfig;
import com.school.mapper.AppointmentMapper;
import org.bson.Document;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import static com.mongodb.client.model.Filters.eq;

// AppointmentService - CS-320 enhanced with MongoDB persistence while preserving date conflict detection and immutable appointments
public class AppointmentService {
    // MongoDB collection for storing appointments
    private final MongoCollection<Document> appointmentsCollection;

    // Initialize MongoDB connection
    public AppointmentService() {
        this.appointmentsCollection = MongoConfig.getAppointmentsCollection();
    }

    // Add appointment to MongoDB
    public void addAppointment(Appointment appointment) {
        // Check for duplicate ID
        if (appointmentsCollection.find(eq("_id", appointment.getAppointmentId())).first() != null) {
            throw new IllegalArgumentException("Appointment ID already exists.");
        }
        
        // Check for date conflicts
        if (appointmentsCollection.find(eq("appointmentDate", appointment.getAppointmentDate())).first() != null) {
            throw new IllegalArgumentException("Date is already booked with another appointment.");
        }
        
        appointmentsCollection.insertOne(AppointmentMapper.toDocument(appointment));
    }

    // Delete appointment from MongoDB
    public void deleteAppointment(String appointmentId) {
        DeleteResult result = appointmentsCollection.deleteOne(eq("_id", appointmentId));
        if (result.getDeletedCount() == 0) {
            throw new IllegalArgumentException("Appointment ID not found.");
        }
    }

    // Retrieve appointment from MongoDB
    public Appointment getAppointment(String appointmentId) {
        Document document = appointmentsCollection.find(eq("_id", appointmentId)).first();
        return document != null ? AppointmentMapper.fromDocument(document) : null;
    }
    
    // Get appointments by date
    public List<Appointment> getAppointmentsByDate(Date date) {
        List<Document> documents = appointmentsCollection.find(eq("appointmentDate", date)).into(new ArrayList<>());
        
        if (documents.isEmpty()) {
            return null;
        }
        
        List<Appointment> appointments = new ArrayList<>();
        for (Document doc : documents) {
            appointments.add(AppointmentMapper.fromDocument(doc));
        }
        
        return appointments;
    }
    
    // Check if date is available
    public boolean isDateAvailable(Date date) {
        return appointmentsCollection.find(eq("appointmentDate", date)).first() == null;
    }
}