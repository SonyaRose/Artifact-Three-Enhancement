package com.school.mapper;

import Contact.Contact;
import org.bson.Document;

/**
 * ContactMapper - Utility class for converting between Contact objects and MongoDB Documents
 * 
 * DB MAPPING STRATEGY:
 * - Explicit field mapping to ensure consistency between Java objects and MongoDB documents
 * - Preserves all existing validation rules from Contact class
 * - Handles null safety for database operations
 * - Uses consistent field naming conventions for MongoDB storage
 * 
 * MONGODB DOCUMENT STRUCTURE:
 * {
 *   "_id": "contactId",           // Maps to Contact.contactId (primary key)
 *   "firstName": "string",        // Maps to Contact.firstName (max 10 chars)
 *   "lastName": "string",         // Maps to Contact.lastName (max 10 chars)  
 *   "phone": "string",            // Maps to Contact.phone (exactly 10 digits)
 *   "address": "string"           // Maps to Contact.address (max 30 chars)
 * }
 * 
 * DESIGN DECISIONS:
 * - Using contactId as MongoDB _id for natural primary key mapping
 * - All validation remains in Contact class - mapper is purely for conversion
 * - Static methods for easy utility usage without instantiation
 * - Defensive programming with null checks for database safety
 */
public class ContactMapper {
    
    // MongoDB field name constants for consistency and maintainability
    private static final String FIELD_ID = "_id";
    private static final String FIELD_FIRST_NAME = "firstName";
    private static final String FIELD_LAST_NAME = "lastName";
    private static final String FIELD_PHONE = "phone";
    private static final String FIELD_ADDRESS = "address";
    
    /**
     * Converts a Contact object to a MongoDB Document for database storage
     * 
     * MAPPING LOGIC:
     * - Contact ID becomes MongoDB _id (natural primary key)
     * - All other fields map directly with descriptive names
     * - No data transformation needed - storing raw validated values
     * 
     * @param contact The Contact object to convert
     * @return MongoDB Document ready for database insertion
     * @throws IllegalArgumentException if contact is null
     */
    public static Document toDocument(Contact contact) {
        if (contact == null) {
            throw new IllegalArgumentException("Contact cannot be null for document conversion");
        }
        
        // Create MongoDB document with explicit field mapping
        Document document = new Document();
        
        // Use contactId as MongoDB primary key (_id)
        document.append(FIELD_ID, contact.getContactId());
        
        // Map all contact fields to document fields
        document.append(FIELD_FIRST_NAME, contact.getFirstName());
        document.append(FIELD_LAST_NAME, contact.getLastName());
        document.append(FIELD_PHONE, contact.getPhone());
        document.append(FIELD_ADDRESS, contact.getAddress());
        
        return document;
    }
    
    /**
     * Converts a MongoDB Document back to a Contact object
     * 
     * MAPPING LOGIC:
     * - MongoDB _id becomes Contact ID
     * - All validation happens in Contact constructor (existing business rules preserved)
     * - Null-safe extraction with meaningful error messages
     * 
     * @param document The MongoDB Document to convert
     * @return Contact object created from document data
     * @throws IllegalArgumentException if document is null or missing required fields
     */
    public static Contact fromDocument(Document document) {
        if (document == null) {
            throw new IllegalArgumentException("Document cannot be null for Contact conversion");
        }
        
        // Extract all fields from MongoDB document with null safety
        String contactId = document.getString(FIELD_ID);
        String firstName = document.getString(FIELD_FIRST_NAME);
        String lastName = document.getString(FIELD_LAST_NAME);
        String phone = document.getString(FIELD_PHONE);
        String address = document.getString(FIELD_ADDRESS);
        
        // Validate required fields are present (defensive programming)
        if (contactId == null) {
            throw new IllegalArgumentException("Document missing required field: " + FIELD_ID);
        }
        if (firstName == null) {
            throw new IllegalArgumentException("Document missing required field: " + FIELD_FIRST_NAME);
        }
        if (lastName == null) {
            throw new IllegalArgumentException("Document missing required field: " + FIELD_LAST_NAME);
        }
        if (phone == null) {
            throw new IllegalArgumentException("Document missing required field: " + FIELD_PHONE);
        }
        if (address == null) {
            throw new IllegalArgumentException("Document missing required field: " + FIELD_ADDRESS);
        }
        
        // Let Contact constructor handle all validation (reuse existing business logic)
        return new Contact(contactId, firstName, lastName, phone, address);
    }
    
    /**
     * Utility method to update an existing document with Contact data
     * Useful for update operations where you want to preserve document structure
     * 
     * @param document The existing document to update
     * @param contact The Contact with new data
     * @return The updated document
     */
    public static Document updateDocument(Document document, Contact contact) {
        if (document == null || contact == null) {
            throw new IllegalArgumentException("Document and Contact cannot be null for update");
        }
        
        // Update all mutable fields (ID should not change in updates)
        document.put(FIELD_FIRST_NAME, contact.getFirstName());
        document.put(FIELD_LAST_NAME, contact.getLastName());
        document.put(FIELD_PHONE, contact.getPhone());
        document.put(FIELD_ADDRESS, contact.getAddress());
        
        return document;
    }
}