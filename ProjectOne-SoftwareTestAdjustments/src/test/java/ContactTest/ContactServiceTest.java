package ContactTest;
import Contact.Contact;
import Contact.ContactService;
import com.school.config.MongoConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ContactServiceTest {
	
	private ContactService testList;
  
    //Starting with the Contact List and clearing MongoDB data for test isolation
	@BeforeEach
    void setUp() {
        // Clear MongoDB collections to ensure test isolation
        // This mimics the behavior of in-memory storage where each test starts fresh
        MongoConfig.clearContactsCollection();
    	testList = new ContactService();
    }
    
    //Test Unique Id
	@Test
    void testAddContactWithUniqueId() {
        Contact contact = new Contact("00001", "Sonya", "DaRosa", "1234567890", "9 Oregon Lane");
        testList.addContact(contact);
        assertEquals(contact, testList.getContact("00001"));
    }
    
 // Testing Duplicate Id
    @Test
    void testAddContactWithDuplicateId() {
        Contact contact1 = new Contact("00001", "Sonya", "DaRosa", "1234567890", "9 Oregon Lane");
        Contact contact2 = new Contact("00001", "Cat", "Keckles", "0987654321", "10 Rolland St");
        testList.addContact(contact1);
        assertThrows(IllegalArgumentException.class, () -> testList.addContact(contact2));
    }

    // Test Deleting Contact By Id
    @Test
    void testDeleteContactById() {
        Contact contact = new Contact("00001", "Sonya", "DaRosa", "1234567890", "9 Oregon Lane");
        testList.addContact(contact);
        testList.deleteContact("00001");
        assertNull(testList.getContact("00001")); // Now returns null instead of throwing exception
    }

    // Test getting non-existent contact returns null
    @Test
    void testGetNonExistentContact() {
        assertNull(testList.getContact("99999"));
    }

    // Test deleting non-existent contact throws exception
    @Test
    void testDeleteNonExistentContact() {
        assertThrows(IllegalArgumentException.class, () -> testList.deleteContact("99999"));
    }

    // Test updating non-existent contact throws exception
    @Test
    void testUpdateNonExistentContact() {
        assertThrows(IllegalArgumentException.class, () -> testList.updateFirstName("99999", "Test"));
        assertThrows(IllegalArgumentException.class, () -> testList.updateLastName("99999", "Test"));
        assertThrows(IllegalArgumentException.class, () -> testList.updatePhone("99999", "1234567890"));
        assertThrows(IllegalArgumentException.class, () -> testList.updateAddress("99999", "Test Address"));
    }

    // Test Updating Customer's First Name
    @Test
    void testUpdateFirstName() {
        Contact contact = new Contact("00001", "Sonya", "DaRosa", "1234567890", "9 Oregon Lane");
        testList.addContact(contact);
        testList.updateFirstName("00001", "Sophia");
        assertEquals("Sophia", testList.getContact("00001").getFirstName());
    }

    // Test Updating Customer's Last Name
    @Test
    void testUpdateLastName() {
        Contact contact = new Contact("00001", "Sonya", "DaRosa", "1234567890", "9 Oregon Lane");
        testList.addContact(contact);
        testList.updateLastName("00001", "Kecks");
        assertEquals("Kecks", testList.getContact("00001").getLastName());
    }

    // Test Updating Customer's Number
    @Test
    void testUpdatePhone() {
        Contact contact = new Contact("00001", "Sonya", "DaRosa", "1234567890", "9 Oregon Lane");
        testList.addContact(contact);
        testList.updatePhone("00001", "0987654321");

        assertEquals("0987654321", testList.getContact("00001").getPhone());
    }

    // Test Updating Customer's Address
    @Test
    void testUpdateAddress() {
        Contact contact = new Contact("00001", "Sonya", "DaRosa", "1234567890", "9 Oregon Lane");
        testList.addContact(contact);
        testList.updateAddress("00001", "10 Maple St");

        assertEquals("10 Maple St", testList.getContact("00001").getAddress());
    }
}