package com.medpred.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.bson.Document;

public class Appointment {
    
    private String id;
    private String patientName;
    private String doctorName;
    private String specialization;
    private LocalDateTime appointmentDateTime;
    private String reason;
    private String status; // SCHEDULED, COMPLETED, CANCELLED
    private double riskPercentage;
    private String createdAt;
    
    public Appointment() {
        this.createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        this.status = "SCHEDULED";
    }
    
    public Appointment(String patientName, String doctorName, String specialization, 
                      LocalDateTime appointmentDateTime, String reason, double riskPercentage) {
        this();
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.specialization = specialization;
        this.appointmentDateTime = appointmentDateTime;
        this.reason = reason;
        this.riskPercentage = riskPercentage;
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    
    public LocalDateTime getAppointmentDateTime() { return appointmentDateTime; }
    public void setAppointmentDateTime(LocalDateTime appointmentDateTime) { 
        this.appointmentDateTime = appointmentDateTime; 
    }
    
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public double getRiskPercentage() { return riskPercentage; }
    public void setRiskPercentage(double riskPercentage) { this.riskPercentage = riskPercentage; }
    
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    
    // MongoDB conversion methods
    public Document toDocument() {
        return new Document("patientName", patientName)
                .append("doctorName", doctorName)
                .append("specialization", specialization)
                .append("appointmentDateTime", appointmentDateTime.toString())
                .append("reason", reason)
                .append("status", status)
                .append("riskPercentage", riskPercentage)
                .append("createdAt", createdAt);
    }
    
    public static Appointment fromDocument(Document doc) {
        Appointment appointment = new Appointment();
        appointment.setPatientName(doc.getString("patientName"));
        appointment.setDoctorName(doc.getString("doctorName"));
        appointment.setSpecialization(doc.getString("specialization"));
        appointment.setAppointmentDateTime(LocalDateTime.parse(doc.getString("appointmentDateTime")));
        appointment.setReason(doc.getString("reason"));
        appointment.setStatus(doc.getString("status"));
        appointment.setRiskPercentage(doc.getDouble("riskPercentage"));
        appointment.setCreatedAt(doc.getString("createdAt"));
        return appointment;
    }
    
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a");
        return String.format("%s | Dr. %s (%s) | %s | Status: %s",
                patientName,
                doctorName,
                specialization,
                appointmentDateTime.format(formatter),
                status);
    }
}
