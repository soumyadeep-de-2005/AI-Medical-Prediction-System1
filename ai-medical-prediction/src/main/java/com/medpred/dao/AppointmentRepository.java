package com.medpred.dao;

import java.util.ArrayList;
import java.util.List;

import org.bson.Document;

import com.medpred.model.Appointment;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class AppointmentRepository {
    
    private final MongoCollection<Document> collection;
    
    public AppointmentRepository() {
        MongoDatabase db = MongoConnection.database();
        this.collection = db.getCollection("appointments");
        System.out.println("AppointmentRepository initialized. Collection: " + collection.getNamespace());
    }
    
    // Save appointment
    public void save(Appointment appointment) {
        System.out.println("=== SAVING APPOINTMENT ===");
        System.out.println("Patient Name: '" + appointment.getPatientName() + "'");
        System.out.println("Doctor: " + appointment.getDoctorName());
        System.out.println("Date/Time: " + appointment.getAppointmentDateTime());
        
        Document doc = appointment.toDocument();
        System.out.println("Document to save: " + doc.toJson());
        
        collection.insertOne(doc);
        System.out.println("✓ Appointment saved to MongoDB\n");
    }
    
    // Get all appointments
    public List<Appointment> findAll() {
        System.out.println("=== FETCHING ALL APPOINTMENTS ===");
        List<Appointment> appointments = new ArrayList<>();
        
        long count = collection.countDocuments();
        System.out.println("Total documents in collection: " + count);
        
        for (Document doc : collection.find()) {
            System.out.println("Found document: " + doc.toJson());
            Appointment apt = Appointment.fromDocument(doc);
            System.out.println("  -> Converted to Appointment: Patient='" + apt.getPatientName() + "'");
            appointments.add(apt);
        }
        
        System.out.println("Returning " + appointments.size() + " appointments\n");
        return appointments;
    }
    
    // Get appointments by patient name
    public List<Appointment> findByPatientName(String patientName) {
        List<Appointment> appointments = new ArrayList<>();
        Document query = new Document("patientName", patientName);
        for (Document doc : collection.find(query)) {
            appointments.add(Appointment.fromDocument(doc));
        }
        return appointments;
    }
    
    // Get appointments by status
    public List<Appointment> findByStatus(String status) {
        List<Appointment> appointments = new ArrayList<>();
        Document query = new Document("status", status);
        for (Document doc : collection.find(query)) {
            appointments.add(Appointment.fromDocument(doc));
        }
        return appointments;
    }
    
    // Update appointment status
    public void updateStatus(String patientName, String appointmentDateTime, String newStatus) {
        Document query = new Document("patientName", patientName)
                .append("appointmentDateTime", appointmentDateTime);
        Document update = new Document("$set", new Document("status", newStatus));
        collection.updateOne(query, update);
        System.out.println("Appointment status updated to: " + newStatus);
    }
    
    // Delete appointment
    public void delete(String patientName, String appointmentDateTime) {
        Document query = new Document("patientName", patientName)
                .append("appointmentDateTime", appointmentDateTime);
        collection.deleteOne(query);
        System.out.println("Appointment deleted");
    }
}
