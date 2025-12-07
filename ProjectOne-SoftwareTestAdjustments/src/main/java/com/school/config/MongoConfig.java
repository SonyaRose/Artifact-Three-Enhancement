package com.school.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

/**
 * MongoConfig - MongoDB Connection Configuration Helper
 * 
 * SETUP REQUIREMENTS:
 * - MongoDB must be running locally on localhost:27017
 * - No authentication required (development setup)
 * - Database "cs499_capstone" will be created automatically if it doesn't exist
 * 
 * INSTRUCTOR SETUP NOTES:
 * 1. Install MongoDB Community Server locally
 * 2. Start MongoDB service (typically runs on port 27017 by default)
 * 3. No additional database setup required - collections are created on first use
 * 4. For database tests to pass, MongoDB must be running during test execution
 * 
 * CONNECTION STRING: mongodb://localhost:27017
 * DATABASE NAME: cs499_capstone
 * 
 * COLLECTIONS:
 * - contacts: Contact management data
 * - tasks: Task management data  
 * - appointments: Appointment scheduling data
 */
public class MongoConfig {
    
    // MongoDB connection configuration
    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "cs499_capstone";
    
    // Collection names
    private static final String CONTACTS_COLLECTION = "contacts";
    private static final String TASKS_COLLECTION = "tasks";
    private static final String APPOINTMENTS_COLLECTION = "appointments";
    
    // Singleton pattern for MongoDB client to avoid connection overhead
    private static MongoClient mongoClient;
    private static MongoDatabase database;
    
    /**
     * Gets the MongoDB client instance (singleton pattern)
     * Creates new connection if one doesn't exist
     * 
     * @return MongoClient instance
     */
    public static synchronized MongoClient getMongoClient() {
        if (mongoClient == null) {
            mongoClient = MongoClients.create(CONNECTION_STRING);
            database = mongoClient.getDatabase(DATABASE_NAME);
        }
        return mongoClient;
    }
    
    /**
     * Gets the database instance
     * Ensures client is initialized before returning database
     * 
     * @return MongoDatabase instance for cs499_capstone
     */
    public static synchronized MongoDatabase getDatabase() {
        if (database == null) {
            getMongoClient(); // Initialize client and database
        }
        return database;
    }
    
    /**
     * Gets the contacts collection for Contact management operations
     * Collection is created automatically on first document insertion
     * 
     * @return MongoCollection<Document> for contacts data
     */
    public static MongoCollection<Document> getContactsCollection() {
        return getDatabase().getCollection(CONTACTS_COLLECTION);
    }
    
    /**
     * Gets the tasks collection for Task management operations
     * Collection is created automatically on first document insertion
     * 
     * @return MongoCollection<Document> for tasks data
     */
    public static MongoCollection<Document> getTasksCollection() {
        return getDatabase().getCollection(TASKS_COLLECTION);
    }
    
    /**
     * Gets the appointments collection for Appointment scheduling operations
     * Collection is created automatically on first document insertion
     * 
     * @return MongoCollection<Document> for appointments data
     */
    public static MongoCollection<Document> getAppointmentsCollection() {
        return getDatabase().getCollection(APPOINTMENTS_COLLECTION);
    }
    
    /**
     * Closes the MongoDB connection
     * Should be called when application shuts down to free resources
     * Primarily used in testing cleanup
     */
    public static synchronized void closeConnection() {
        if (mongoClient != null) {
            mongoClient.close();
            mongoClient = null;
            database = null;
        }
    }
    
    /**
     * Utility method to check if MongoDB is available
     * Useful for conditional test execution or health checks
     * 
     * @return true if MongoDB connection is successful, false otherwise
     */
    public static boolean isMongoDBAvailable() {
        try {
            MongoClient testClient = MongoClients.create(CONNECTION_STRING);
            // Ping the database to verify connection
            testClient.getDatabase(DATABASE_NAME).runCommand(new Document("ping", 1));
            testClient.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Clears all data from all collections
     * TESTING USE ONLY - provides clean state for test isolation
     * 
     * This method ensures that tests start with empty collections,
     * mimicking the behavior of the previous in-memory storage approach
     * where each test run started with fresh, empty data structures.
     */
    public static void clearAllCollections() {
        getContactsCollection().deleteMany(new Document());
        getTasksCollection().deleteMany(new Document());
        getAppointmentsCollection().deleteMany(new Document());
    }
    
    /**
     * Clears data from the contacts collection only
     * TESTING USE ONLY - for targeted test cleanup
     */
    public static void clearContactsCollection() {
        getContactsCollection().deleteMany(new Document());
    }
    
    /**
     * Clears data from the tasks collection only  
     * TESTING USE ONLY - for targeted test cleanup
     */
    public static void clearTasksCollection() {
        getTasksCollection().deleteMany(new Document());
    }
    
    /**
     * Clears data from the appointments collection only
     * TESTING USE ONLY - for targeted test cleanup
     */
    public static void clearAppointmentsCollection() {
        getAppointmentsCollection().deleteMany(new Document());
    }
}