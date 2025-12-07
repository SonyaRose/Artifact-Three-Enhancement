package Contact;

/**
 * Contact - a simple data class that holds someone's info
 * We didn't change any of the validation rules during the HashMap refactor
 * This stays a plain old Java object (POJO) - no fancy stuff, just data and validation
 */
public class Contact {
	private String contactId;
	private String firstName;
	private String lastName;
    private String phone;
    private String address;

    // Constructor that creates a new contact and validates all the fields
    // Rules: ID max 10 chars, names max 10 chars, phone exactly 10 digits, address max 30 chars
    // Nothing can be null - we're strict about data quality here
    public Contact(String contactId, String firstName, String lastName, String phone, String address) {
        if (contactId == null || contactId.length() > 10) {
            throw new IllegalArgumentException("Invalid contact ID");
            }
        if (firstName == null || firstName.length() > 10) {
            throw new IllegalArgumentException("Invalid first name");
            }
        if (lastName == null || lastName.length() > 10) {
            throw new IllegalArgumentException("Invalid last name");
            }
        if (phone == null || phone.length() != 10) {
            throw new IllegalArgumentException("Invalid phone number");
            }
        if (address == null || address.length() > 30) {
            throw new IllegalArgumentException("Invalid address");
            }
        
        // Setting up the contract with info provided
        this.contactId = contactId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.address = address;
    }

    // Simple getters - nothing fancy here
    public String getContactId() { return contactId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    
    // Setters that enforce the same validation rules as the constructor
    // This way you can't accidentally put in bad data later
    public void setFirstName(String firstName) {
        if (firstName == null || firstName.length() > 10) {
            throw new IllegalArgumentException("Invalid first name");
        }
        this.firstName = firstName;
    }
    
    public void setLastName(String lastName) {
        if (lastName == null || lastName.length() > 10) {
            throw new IllegalArgumentException("Invalid last name");
        }
        this.lastName = lastName;
    }
    
    public void setPhone(String phone) {
        if (phone == null || phone.length() != 10) {
            throw new IllegalArgumentException("Invalid phone number");
        }
        this.phone = phone;
    }
    
    public void setAddress(String address) {
        if (address == null || address.length() > 30) {
            throw new IllegalArgumentException("Invalid address");
        }
        this.address = address;
    }
    
    // Override equals() method for proper object comparison
    // Needed for MongoDB integration where retrieved objects are new instances
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Contact contact = (Contact) obj;
        return contactId.equals(contact.contactId) &&
               firstName.equals(contact.firstName) &&
               lastName.equals(contact.lastName) &&
               phone.equals(contact.phone) &&
               address.equals(contact.address);
    }
    
    // Override hashCode() method to be consistent with equals()
    @Override
    public int hashCode() {
        return contactId.hashCode() + firstName.hashCode() + lastName.hashCode() + 
               phone.hashCode() + address.hashCode();
    }
}