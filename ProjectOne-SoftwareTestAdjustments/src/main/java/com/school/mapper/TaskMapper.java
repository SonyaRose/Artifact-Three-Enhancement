package com.school.mapper;

import Task.Task;
import org.bson.Document;

/**
 * TaskMapper - Utility class for converting between Task objects and MongoDB Documents
 * 
 * DB MAPPING STRATEGY:
 * - Explicit field mapping to ensure consistency between Java objects and MongoDB documents
 * - Preserves all existing validation rules from Task class
 * - Handles null safety for database operations
 * - Uses consistent field naming conventions for MongoDB storage
 * 
 * MONGODB DOCUMENT STRUCTURE:
 * {
 *   "_id": "taskId",              // Maps to Task.taskId (primary key, immutable)
 *   "name": "string",             // Maps to Task.name (max 20 chars, mutable)
 *   "description": "string"       // Maps to Task.description (max 50 chars, mutable)
 * }
 * 
 * DESIGN DECISIONS:
 * - Using taskId as MongoDB _id for natural primary key mapping
 * - All validation remains in Task class - mapper is purely for conversion
 * - Static methods for easy utility usage without instantiation
 * - Defensive programming with null checks for database safety
 * - Supports both immutable (taskId) and mutable (name, description) field handling
 */
public class TaskMapper {
    
    // MongoDB field name constants for consistency and maintainability
    private static final String FIELD_ID = "_id";
    private static final String FIELD_NAME = "name";
    private static final String FIELD_DESCRIPTION = "description";
    
    /**
     * Converts a Task object to a MongoDB Document for database storage
     * 
     * MAPPING LOGIC:
     * - Task ID becomes MongoDB _id (natural primary key)
     * - Name and description map directly with descriptive names
     * - No data transformation needed - storing raw validated values
     * 
     * @param task The Task object to convert
     * @return MongoDB Document ready for database insertion
     * @throws IllegalArgumentException if task is null
     */
    public static Document toDocument(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null for document conversion");
        }
        
        // Create MongoDB document with explicit field mapping
        Document document = new Document();
        
        // Use taskId as MongoDB primary key (_id)
        document.append(FIELD_ID, task.getTaskId());
        
        // Map all task fields to document fields
        document.append(FIELD_NAME, task.getName());
        document.append(FIELD_DESCRIPTION, task.getDescription());
        
        return document;
    }
    
    /**
     * Converts a MongoDB Document back to a Task object
     * 
     * MAPPING LOGIC:
     * - MongoDB _id becomes Task ID
     * - All validation happens in Task constructor (existing business rules preserved)
     * - Null-safe extraction with meaningful error messages
     * 
     * @param document The MongoDB Document to convert
     * @return Task object created from document data
     * @throws IllegalArgumentException if document is null or missing required fields
     */
    public static Task fromDocument(Document document) {
        if (document == null) {
            throw new IllegalArgumentException("Document cannot be null for Task conversion");
        }
        
        // Extract all fields from MongoDB document with null safety
        String taskId = document.getString(FIELD_ID);
        String name = document.getString(FIELD_NAME);
        String description = document.getString(FIELD_DESCRIPTION);
        
        // Validate required fields are present (defensive programming)
        if (taskId == null) {
            throw new IllegalArgumentException("Document missing required field: " + FIELD_ID);
        }
        if (name == null) {
            throw new IllegalArgumentException("Document missing required field: " + FIELD_NAME);
        }
        if (description == null) {
            throw new IllegalArgumentException("Document missing required field: " + FIELD_DESCRIPTION);
        }
        
        // Let Task constructor handle all validation (reuse existing business logic)
        return new Task(taskId, name, description);
    }
    
    /**
     * Utility method to update an existing document with Task data
     * Useful for update operations where you want to preserve document structure
     * 
     * NOTE: Only updates mutable fields (name, description)
     * Task ID is immutable and should not be changed after creation
     * 
     * @param document The existing document to update
     * @param task The Task with new data
     * @return The updated document
     */
    public static Document updateDocument(Document document, Task task) {
        if (document == null || task == null) {
            throw new IllegalArgumentException("Document and Task cannot be null for update");
        }
        
        // Update only mutable fields (taskId is immutable in Task class)
        document.put(FIELD_NAME, task.getName());
        document.put(FIELD_DESCRIPTION, task.getDescription());
        
        return document;
    }
    
    /**
     * Utility method to create a partial update document for MongoDB $set operations
     * Useful for efficient partial updates without replacing entire documents
     * 
     * @param task The Task with updated data
     * @return Document containing only mutable fields for $set operation
     */
    public static Document createUpdateDocument(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null for update document creation");
        }
        
        // Create document with only mutable fields for efficient updates
        Document updateDoc = new Document();
        updateDoc.append(FIELD_NAME, task.getName());
        updateDoc.append(FIELD_DESCRIPTION, task.getDescription());
        
        return updateDoc;
    }
}