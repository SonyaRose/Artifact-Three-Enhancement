package Contact;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.result.DeleteResult;
import com.school.config.MongoConfig;
import com.school.mapper.ContactMapper;
import org.bson.Document;
import static com.mongodb.client.model.Filters.eq;

// ContactService - CS-320 enhanced with MongoDB persistence while preserving all original validation and behavior
public class ContactService {
    // MongoDB collection replaces HashMap for persistent storage
    private final MongoCollection<Document> contactsCollection;

    // Initialize MongoDB connection
    public ContactService() {
        this.contactsCollection = MongoConfig.getContactsCollection();
    }

    // Add contact to MongoDB with duplicate ID validation
    public void addContact(Contact contact) {
        if (contactsCollection.find(eq("_id", contact.getContactId())).first() != null) {
            throw new IllegalArgumentException("Contact ID already exists");
        }
        contactsCollection.insertOne(ContactMapper.toDocument(contact));
    }

    // Delete contact from MongoDB with existence validation
    public void deleteContact(String contactId) {
        DeleteResult result = contactsCollection.deleteOne(eq("_id", contactId));
        if (result.getDeletedCount() == 0) {
            throw new IllegalArgumentException("Contact ID not found");
        }
    }

    // Retrieve contact from MongoDB, returns null if not found
    public Contact getContact(String contactId) {
        Document document = contactsCollection.find(eq("_id", contactId)).first();
        return document != null ? ContactMapper.fromDocument(document) : null;
    }
    
    // Update first name with validation and MongoDB persistence
    public void updateFirstName(String contactId, String firstName) {
        Contact contact = getContact(contactId);
        if (contact == null) {
            throw new IllegalArgumentException("Contact ID not found");
        }
        contact.setFirstName(firstName);
        contactsCollection.replaceOne(eq("_id", contactId), ContactMapper.toDocument(contact));
    }
    
    // Update last name with validation and MongoDB persistence
    public void updateLastName(String contactId, String lastName) {
        Contact contact = getContact(contactId);
        if (contact == null) {
            throw new IllegalArgumentException("Contact ID not found");
        }
        contact.setLastName(lastName);
        contactsCollection.replaceOne(eq("_id", contactId), ContactMapper.toDocument(contact));
    }

    // Update phone with validation and MongoDB persistence
    public void updatePhone(String contactId, String phone) {
        Contact contact = getContact(contactId);
        if (contact == null) {
            throw new IllegalArgumentException("Contact ID not found");
        }
        contact.setPhone(phone);
        contactsCollection.replaceOne(eq("_id", contactId), ContactMapper.toDocument(contact));
    }
    
    // Update address with validation and MongoDB persistence
    public void updateAddress(String contactId, String address) {
        Contact contact = getContact(contactId);
        if (contact == null) {
            throw new IllegalArgumentException("Contact ID not found");
        }
        contact.setAddress(address);
        contactsCollection.replaceOne(eq("_id", contactId), ContactMapper.toDocument(contact));
    }
}