package com.school.demo;

import Contact.Contact;
import Contact.ContactService;
import Task.Task;
import Task.TaskService;
import Appointment.Appointment;
import Appointment.AppointmentService;
import com.school.config.MongoConfig;

import java.util.Date;
import java.util.Calendar;

/**
 * Demo program to add multiple contacts, tasks, and appointments to MongoDB
 * This demonstrates the MongoDB integration functionality
 */
public class MultipleRecordsDemo {
    
    public static void main(String[] args) {
        System.out.println("=== MongoDB Multiple Records Demo ===");
        
        // Clear collections first for clean demo
        System.out.println("Clearing existing data...");
        MongoConfig.clearAllCollections();
        
        // Create service instances
        ContactService contactService = new ContactService();
        TaskService taskService = new TaskService();
        AppointmentService appointmentService = new AppointmentService();
        
        // Add multiple contacts
        addMultipleContacts(contactService);
        
        // Add multiple tasks
        addMultipleTasks(taskService);
        
        // Add multiple appointments
        addMultipleAppointments(appointmentService);
        
        // Display results
        displayResults(contactService, taskService, appointmentService);
        
        System.out.println("=== Demo Complete ===");
    }
    
    private static void addMultipleContacts(ContactService contactService) {
        System.out.println("\nAdding multiple contacts...");
        
        try {
            contactService.addContact(new Contact("CONT001", "John", "Smith", "1234567890", "123 Main Street"));
            contactService.addContact(new Contact("CONT002", "Jane", "Johnson", "2345678901", "456 Oak Avenue"));
            contactService.addContact(new Contact("CONT003", "Mike", "Williams", "3456789012", "789 Pine Road"));
            contactService.addContact(new Contact("CONT004", "Sarah", "Brown", "4567890123", "321 Elm Street"));
            contactService.addContact(new Contact("CONT005", "David", "Davis", "5678901234", "654 Maple Drive"));
            
            System.out.println("Successfully added 5 contacts");
        } catch (Exception e) {
            System.err.println("Error adding contacts: " + e.getMessage());
        }
    }
    
    private static void addMultipleTasks(TaskService taskService) {
        System.out.println("\nAdding multiple tasks...");
        
        try {
            taskService.addTask(new Task("TASK001", "Setup Database", "Configure MongoDB for production use"));
            taskService.addTask(new Task("TASK002", "Write Tests", "Create comprehensive unit and integration tests"));
            taskService.addTask(new Task("TASK003", "Code Review", "Review all service layer implementations"));
            taskService.addTask(new Task("TASK004", "Documentation", "Update project documentation and README"));
            taskService.addTask(new Task("TASK005", "Deploy App", "Deploy application to staging environment"));
            
            System.out.println("Successfully added 5 tasks");
        } catch (Exception e) {
            System.err.println("Error adding tasks: " + e.getMessage());
        }
    }
    
    private static void addMultipleAppointments(AppointmentService appointmentService) {
        System.out.println("\nAdding multiple appointments...");
        
        Calendar cal = Calendar.getInstance();
        
        try {
            // Appointment 1 - Tomorrow
            cal.add(Calendar.DAY_OF_MONTH, 1);
            Date tomorrow = cal.getTime();
            appointmentService.addAppointment(new Appointment("APPT001", tomorrow, "Team meeting to discuss project progress"));
            
            // Appointment 2 - Day after tomorrow
            cal.add(Calendar.DAY_OF_MONTH, 1);
            Date dayAfter = cal.getTime();
            appointmentService.addAppointment(new Appointment("APPT002", dayAfter, "Client presentation and demo"));
            
            // Appointment 3 - Three days from now
            cal.add(Calendar.DAY_OF_MONTH, 1);
            Date threeDays = cal.getTime();
            appointmentService.addAppointment(new Appointment("APPT003", threeDays, "Code review session with senior developer"));
            
            // Appointment 4 - Four days from now
            cal.add(Calendar.DAY_OF_MONTH, 1);
            Date fourDays = cal.getTime();
            appointmentService.addAppointment(new Appointment("APPT004", fourDays, "Training workshop on new technologies"));
            
            // Appointment 5 - Five days from now
            cal.add(Calendar.DAY_OF_MONTH, 1);
            Date fiveDays = cal.getTime();
            appointmentService.addAppointment(new Appointment("APPT005", fiveDays, "Project retrospective and planning"));
            
            System.out.println("Successfully added 5 appointments");
        } catch (Exception e) {
            System.err.println("Error adding appointments: " + e.getMessage());
        }
    }
    
    private static void displayResults(ContactService contactService, TaskService taskService, AppointmentService appointmentService) {
        System.out.println("\n=== Displaying Added Records ===");
        
        // Display contacts
        System.out.println("\nContacts in database:");
        for (int i = 1; i <= 5; i++) {
            String id = String.format("CONT%03d", i);
            Contact contact = contactService.getContact(id);
            if (contact != null) {
                System.out.printf("- %s: %s %s, Phone: %s, Address: %s%n", 
                    contact.getContactId(), contact.getFirstName(), contact.getLastName(),
                    contact.getPhone(), contact.getAddress());
            }
        }
        
        // Display tasks
        System.out.println("\nTasks in database:");
        for (int i = 1; i <= 5; i++) {
            String id = String.format("TASK%03d", i);
            Task task = taskService.getTask(id);
            if (task != null) {
                System.out.printf("- %s: %s - %s%n", 
                    task.getTaskId(), task.getName(), task.getDescription());
            }
        }
        
        // Display appointments
        System.out.println("\nAppointments in database:");
        for (int i = 1; i <= 5; i++) {
            String id = String.format("APPT%03d", i);
            Appointment appointment = appointmentService.getAppointment(id);
            if (appointment != null) {
                System.out.printf("- %s: %s - %s%n", 
                    appointment.getAppointmentId(), appointment.getAppointmentDate(), 
                    appointment.getDescription());
            }
        }
    }
}