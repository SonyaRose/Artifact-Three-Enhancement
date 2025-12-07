package com.school.mapper;

import Appointment.Appointment;
import org.bson.Document;
import java.util.Date;

/**
 * AppointmentMapper - Utility class for converting between Appointment objects and MongoDB Documents
 * 
 * DB MAPPING STRATEGY:
 * - Explicit field mapping to ensure consistency between Java objects and MongoDB documents
 * - Preserves all existing validation rules from Appointment class
 * - Handles null safety for database operations
 * - Uses consistent field naming conventions for MongoDB storage
 * - Special handling for Date objects in MongoDB storage
 * 
 * MONGODB DOCUMENT STRUCTURE:
 * {
 *   "_id": "appointmentId",       // Maps to Appointment.appointmentId (primary key, immutable)
 *   "appointmentDate": Date,      // Maps to Appointment.appointmentDate (Date object, immutable)
 *   "description": "string"       // Maps to Appointment.description (max 50 chars, immutable)
 * }
 * 
 * DESIGN DECISIONS:
 * - Using appointmentId as MongoDB _id for natural primary key mapping
 * - All validation remains in Appointment class - mapper is purely for conversion
 * - Static methods for easy utility usage without instantiation
 * - Defensive programming with null checks for database safety
 * - All Appointment fields are immutable (final) - no partial updates supported
 * - Date objects stored as MongoDB Date type for proper indexing and queries
 */
public class AppointmentMapper {
    
    // MongoDB field name constants for consistency and maintainability
    private static final String FIELD_ID = "_id";
    private static final String FIELD_APPOINTMENT_DATE = "appointmentDate";
    private static final String FIELD_DESCRIPTION = "description";
    
    /**
     * Converts an Appointment object to a MongoDB Document for database storage
     * 
     * MAPPING LOGIC:
     * - Appointment ID becomes MongoDB _id (natural primary key)
     * - Date stored as MongoDB Date type for proper database operations
     * - Description maps directly with descriptive name
     * - No data transformation needed - storing raw validated values
     * 
     * @param appointment The Appointment object to convert
     * @return MongoDB Document ready for database insertion
     * @throws IllegalArgumentException if appointment is null
     */
    public static Document toDocument(Appointment appointment) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null for document conversion");
        }
        
        // Create MongoDB document with explicit field mapping
        Document document = new Document();
        
        // Use appointmentId as MongoDB primary key (_id)
        document.append(FIELD_ID, appointment.getAppointmentId());
        
        // Store Date as MongoDB Date type for proper indexing and queries
        document.append(FIELD_APPOINTMENT_DATE, appointment.getAppointmentDate());
        
        // Map description field to document field
        document.append(FIELD_DESCRIPTION, appointment.getDescription());
        
        return document;
    }
    
    /**
     * Converts a MongoDB Document back to an Appointment object
     * 
     * MAPPING LOGIC:
     * - MongoDB _id becomes Appointment ID
     * - MongoDB Date becomes Java Date object
     * - All validation happens in Appointment constructor (existing business rules preserved)
     * - Null-safe extraction with meaningful error messages
     * 
     * @param document The MongoDB Document to convert
     * @return Appointment object created from document data
     * @throws IllegalArgumentException if document is null or missing required fields
     */
    public static Appointment fromDocument(Document document) {
        if (document == null) {
            throw new IllegalArgumentException("Document cannot be null for Appointment conversion");
        }
        
        // Extract all fields from MongoDB document with null safety
        String appointmentId = document.getString(FIELD_ID);
        Date appointmentDate = document.getDate(FIELD_APPOINTMENT_DATE);
        String description = document.getString(FIELD_DESCRIPTION);
        
        // Validate required fields are present (defensive programming)
        if (appointmentId == null) {
            throw new IllegalArgumentException("Document missing required field: " + FIELD_ID);
        }
        if (appointmentDate == null) {
            throw new IllegalArgumentException("Document missing required field: " + FIELD_APPOINTMENT_DATE);
        }
        if (description == null) {
            throw new IllegalArgumentException("Document missing required field: " + FIELD_DESCRIPTION);
        }
        
        // Let Appointment constructor handle all validation (reuse existing business logic)
        return new Appointment(appointmentId, appointmentDate, description);
    }
    
    /**
     * Creates a query document to find appointments by date
     * Useful for date-based queries and conflict detection
     * 
     * @param date The date to search for
     * @return Document containing date query criteria
     */
    public static Document createDateQuery(Date date) {
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null for query creation");
        }
        
        return new Document(FIELD_APPOINTMENT_DATE, date);
    }
    
    /**
     * Creates a query document to find appointments by ID
     * Useful for ID-based lookups and operations
     * 
     * @param appointmentId The appointment ID to search for
     * @return Document containing ID query criteria
     */
    public static Document createIdQuery(String appointmentId) {
        if (appointmentId == null || appointmentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Appointment ID cannot be null or empty for query creation");
        }
        
        return new Document(FIELD_ID, appointmentId);
    }
    
    /**
     * Creates a query document to find appointments within a date range
     * Useful for calendar views and date range operations
     * 
     * @param startDate The start date of the range (inclusive)
     * @param endDate The end date of the range (inclusive)
     * @return Document containing date range query criteria
     */
    public static Document createDateRangeQuery(Date startDate, Date endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start and end dates cannot be null for range query creation");
        }
        if (startDate.after(endDate)) {
            throw new IllegalArgumentException("Start date must be before or equal to end date");
        }
        
        // Create MongoDB range query using $gte (greater than or equal) and $lte (less than or equal)
        Document rangeQuery = new Document();
        rangeQuery.append("$gte", startDate);
        rangeQuery.append("$lte", endDate);
        
        return new Document(FIELD_APPOINTMENT_DATE, rangeQuery);
    }
    
    /**
     * NOTE: Update operations not provided for Appointment class
     * 
     * Appointment objects are immutable (all fields are final).
     * The business logic requires appointments to be replaced entirely rather than updated.
     * This design choice prevents accidental modification of scheduled appointments
     * and maintains data integrity for critical scheduling information.
     * 
     * To "update" an appointment: delete the old one and create a new one.
     */
}