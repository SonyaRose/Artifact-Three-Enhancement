package ContactTest;

import Contact.Contact;
import Contact.ContactService;
import com.school.config.MongoConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Assumptions;

import static org.junit.jupiter.api.Assertions.*;


class ContactServiceMongoTest {
    
    private ContactService contactService;
    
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
        MongoConfig.clearContactsCollection();
        
        // Create fresh service instance
        contactService = new ContactService();
    }
    
    @Test
    void testAddContactPersistsToDatabase() {
        // Test that contacts are actually stored in MongoDB and can be retrieved
        Contact originalContact = new Contact("DB001", "John", "Doe", "1234567890", "123 Main St");
        
        // Add contact to database
        contactService.addContact(originalContact);
        
        // Retrieve from database
        Contact retrievedContact = contactService.getContact("DB001");
        
        // Verify persistence worked
        assertNotNull(retrievedContact, "Contact should be persisted and retrievable from MongoDB");
        assertEquals("DB001", retrievedContact.getContactId(), "Contact ID should match");
        assertEquals("John", retrievedContact.getFirstName(), "First name should match");
        assertEquals("Doe", retrievedContact.getLastName(), "Last name should match");
        assertEquals("1234567890", retrievedContact.getPhone(), "Phone should match");
        assertEquals("123 Main St", retrievedContact.getAddress(), "Address should match");
        
        // Verify objects are content-equal (not reference-equal due to MongoDB retrieval)
        assertEquals(originalContact, retrievedContact, "Retrieved contact should equal original contact");
    }
    
    @Test
    void testDeleteContactRemovesFromDatabase() {
        // Test that deletions actually remove data from MongoDB
        Contact contact = new Contact("DB002", "Jane", "Smith", "0987654321", "456 Oak Ave");
        
        // Add contact to database
        contactService.addContact(contact);
        
        // Verify it exists
        assertNotNull(contactService.getContact("DB002"), "Contact should exist after insertion");
        
        // Delete from database
        contactService.deleteContact("DB002");
        
        // Verify it's gone from MongoDB
        assertNull(contactService.getContact("DB002"), "Contact should be removed from MongoDB after deletion");
    }
    
    @Test
    void testDuplicateContactIdThrowsException() {
        // Test that MongoDB duplicate prevention works correctly
        Contact contact1 = new Contact("DB003", "Alice", "Johnson", "1111111111", "789 Pine St");
        Contact contact2 = new Contact("DB003", "Bob", "Williams", "2222222222", "321 Elm St");
        
        // First contact should insert successfully
        assertDoesNotThrow(() -> contactService.addContact(contact1));
        
        // Duplicate ID should be rejected by MongoDB query
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> contactService.addContact(contact2));
        assertEquals("Contact ID already exists", exception.getMessage());
        
        // Verify original contact is still in database
        Contact retrieved = contactService.getContact("DB003");
        assertNotNull(retrieved);
        assertEquals("Alice", retrieved.getFirstName(), "Original contact should remain unchanged");
    }
    
    @Test
    void testUpdateContactPersistsChangesToDatabase() {
        // Test that updates are actually saved to MongoDB
        Contact contact = new Contact("DB004", "Charlie", "Brown", "3333333333", "654 Maple Dr");
        
        // Add to database
        contactService.addContact(contact);
        
        // Update fields
        contactService.updateFirstName("DB004", "Charles");
        contactService.updateLastName("DB004", "Brownson");
        contactService.updatePhone("DB004", "4444444444");
        contactService.updateAddress("DB004", "987 Cedar Ln");
        
        // Retrieve updated contact from database
        Contact updatedContact = contactService.getContact("DB004");
        
        // Verify all changes were persisted to MongoDB
        assertNotNull(updatedContact, "Updated contact should still exist in database");
        assertEquals("DB004", updatedContact.getContactId(), "ID should remain unchanged");
        assertEquals("Charles", updatedContact.getFirstName(), "First name update should persist");
        assertEquals("Brownson", updatedContact.getLastName(), "Last name update should persist");
        assertEquals("4444444444", updatedContact.getPhone(), "Phone update should persist");
        assertEquals("987 Cedar Ln", updatedContact.getAddress(), "Address update should persist");
    }
    
    @Test
    void testMultipleContactsPersistIndependently() {
        // Test that multiple contacts can coexist in MongoDB
        Contact contact1 = new Contact("DB005", "David", "Miller", "5555555555", "111 First St");
        Contact contact2 = new Contact("DB006", "Emma", "Davis", "6666666666", "222 Second St");
        Contact contact3 = new Contact("DB007", "Frank", "Wilson", "7777777777", "333 Third St");
        
        // Add all contacts
        contactService.addContact(contact1);
        contactService.addContact(contact2);
        contactService.addContact(contact3);
        
        // Verify all exist independently in database
        Contact retrieved1 = contactService.getContact("DB005");
        Contact retrieved2 = contactService.getContact("DB006");
        Contact retrieved3 = contactService.getContact("DB007");
        
        assertNotNull(retrieved1, "First contact should exist");
        assertNotNull(retrieved2, "Second contact should exist");
        assertNotNull(retrieved3, "Third contact should exist");
        
        assertEquals("David", retrieved1.getFirstName());
        assertEquals("Emma", retrieved2.getFirstName());
        assertEquals("Frank", retrieved3.getFirstName());
        
        // Delete one and verify others remain
        contactService.deleteContact("DB006");
        
        assertNotNull(contactService.getContact("DB005"), "First contact should still exist");
        assertNull(contactService.getContact("DB006"), "Deleted contact should be gone");
        assertNotNull(contactService.getContact("DB007"), "Third contact should still exist");
    }
    
    @Test
    void testNonExistentContactReturnsNull() {
        // Test that querying non-existent contacts returns null (MongoDB behavior)
        Contact result = contactService.getContact("NONEXISTENT");
        assertNull(result, "Non-existent contact should return null from MongoDB");
    }
    
    @Test
    void testDeleteNonExistentContactThrowsException() {
        // Test that MongoDB properly handles deletion of non-existent records
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> contactService.deleteContact("NONEXISTENT"));
        assertEquals("Contact ID not found", exception.getMessage());
    }
    
    @Test
    void testUpdateNonExistentContactThrowsException() {
        // Test that MongoDB properly handles updates of non-existent records
        assertThrows(IllegalArgumentException.class,
            () -> contactService.updateFirstName("NONEXISTENT", "Test"));
        assertThrows(IllegalArgumentException.class,
            () -> contactService.updateLastName("NONEXISTENT", "Test"));
        assertThrows(IllegalArgumentException.class,
            () -> contactService.updatePhone("NONEXISTENT", "1234567890"));
        assertThrows(IllegalArgumentException.class,
            () -> contactService.updateAddress("NONEXISTENT", "Test Address"));
    }
}