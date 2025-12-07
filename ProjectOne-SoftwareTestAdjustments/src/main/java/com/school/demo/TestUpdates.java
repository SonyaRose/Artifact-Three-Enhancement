package com.school.demo;

import Contact.Contact;
import Contact.ContactService;
import Task.Task;
import Task.TaskService;
import Appointment.Appointment;
import Appointment.AppointmentService;

import java.util.Date;
import java.util.Calendar;

/**
 * Simple test to demonstrate MongoDB updates and data persistence
 */
public class TestUpdates {
    
    public static void main(String[] args) {
        System.out.println("=== Testing MongoDB Updates ===");
        
        ContactService contactService = new ContactService();
        TaskService taskService = new TaskService();
        
        // Test contact updates
        System.out.println("\n--- Testing Contact Updates ---");
        Contact contact = contactService.getContact("CONT001");
        if (contact != null) {
            System.out.println("Before update: " + contact.getFirstName() + " " + contact.getLastName());
            contactService.updateFirstName("CONT001", "Jonathan");
            contactService.updateLastName("CONT001", "Smithson");
            
            contact = contactService.getContact("CONT001");
            System.out.println("After update: " + contact.getFirstName() + " " + contact.getLastName());
        }
        
        // Test task updates
        System.out.println("\n--- Testing Task Updates ---");
        Task task = taskService.getTask("TASK001");
        if (task != null) {
            System.out.println("Before update: " + task.getName());
            taskService.updateTaskName("TASK001", "MongoDB Setup");
            taskService.updateTaskDescription("TASK001", "Complete MongoDB configuration and optimization");
            
            task = taskService.getTask("TASK001");
            System.out.println("After update: " + task.getName());
            System.out.println("New description: " + task.getDescription());
        }
        
        // Test appointment date availability
        System.out.println("\n--- Testing Appointment Date Logic ---");
        AppointmentService appointmentService = new AppointmentService();
        
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 10);
        Date futureDate = cal.getTime();
        
        System.out.println("Is " + futureDate + " available? " + appointmentService.isDateAvailable(futureDate));
        
        // Try to book the same date as an existing appointment
        Appointment existingAppt = appointmentService.getAppointment("APPT001");
        if (existingAppt != null) {
            Date existingDate = existingAppt.getAppointmentDate();
            System.out.println("Is existing appointment date available? " + appointmentService.isDateAvailable(existingDate));
        }
        
        System.out.println("\n=== Update Tests Complete ===");
    }
}