package com.medpred.controllers;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import com.medpred.App;
import com.medpred.dao.AppointmentRepository;
import com.medpred.dao.PatientRepository;
import com.medpred.model.Appointment;
import com.medpred.model.Patient;
import com.medpred.service.PredictionService;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;

public class PatientFormController {

    @FXML private TextField nameField, ageField, sexField, bmiField, glucoseField, bpField;
    @FXML private Label resultLabel;

    private final PatientRepository patientRepo = new PatientRepository();
    private final AppointmentRepository appointmentRepo = new AppointmentRepository();
    private final PredictionService predictionService = new PredictionService();

    @FXML
    @SuppressWarnings("UseSpecificCatch")
    public void predict() {
        System.out.println("=== PREDICT BUTTON CLICKED ===");
        try {
            Patient p = new Patient(
                nameField.getText(),
                Integer.parseInt(ageField.getText()),
                sexField.getText(),
                Double.parseDouble(bmiField.getText()),
                Double.parseDouble(glucoseField.getText()),
                Double.parseDouble(bpField.getText())
            );

            double probability = predictionService.predictRisk(p);
            p.setLastRisk(probability);
            p.setTimestamp(Instant.now().toString());

            boolean highRisk = probability >= 0.5;
            System.out.println("Risk calculated: " + (probability * 100) + "% - High Risk: " + highRisk);
            
            // Generate and store prescription if high risk
            if (highRisk) {
                String prescription = predictionService.generatePrescription(p);
                p.setPrescription(prescription);
                
                System.out.println("Showing prescription dialog...");
                showPrescriptionDialog(p);
                
                // Ask user if they want to book an appointment
                System.out.println("Asking for appointment confirmation...");
                if (askForAppointment(p)) {
                    System.out.println("User confirmed - booking appointment...");
                    bookAppointmentSimple(p);
                } else {
                    System.out.println("User declined appointment");
                }
            } else {
                p.setPrescription("");
            }
            
            // Save patient
            patientRepo.save(p);
            System.out.println("Patient saved to database\n");

            resultLabel.setText(String.format(
                "Risk: %.1f%% (%s)",
                probability * 100,
                highRisk ? "POSITIVE/High Risk" : "NEGATIVE/Low Risk"
            ));

        } catch (Exception ex) {
            resultLabel.setText("Invalid input! Fill all fields correctly.");
            ex.printStackTrace();
        }
    }
    
    private void showPrescriptionDialog(Patient p) {
        String prescription = p.getPrescription();
        
        Alert alert = new Alert(AlertType.WARNING);
        alert.setTitle("High Risk Detected - Prescription Generated");
        alert.setHeaderText("Patient: " + p.getName() + " - Risk: " + String.format("%.1f%%", p.getLastRisk() * 100));
        
        TextArea textArea = new TextArea(prescription);
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setMaxWidth(Double.MAX_VALUE);
        textArea.setMaxHeight(Double.MAX_VALUE);
        textArea.setPrefRowCount(25);
        textArea.setPrefColumnCount(60);
        
        alert.getDialogPane().setContent(textArea);
        alert.getDialogPane().setPrefWidth(700);
        alert.showAndWait();
        System.out.println("Prescription dialog closed");
    }
    
    private boolean askForAppointment(Patient p) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Book Doctor Appointment?");
        alert.setHeaderText("High Risk Detected - Medical Attention Required");
        alert.setContentText(String.format(
            "Patient: %s\n" +
            "Risk Level: %.1f%%\n\n" +
            "Would you like to book a doctor's appointment?",
            p.getName(),
            p.getLastRisk() * 100
        ));
        
        ButtonType yesBtn = new ButtonType("Yes, Book Now");
        ButtonType noBtn = new ButtonType("No, Later");
        alert.getButtonTypes().setAll(yesBtn, noBtn);
        
        ButtonType result = alert.showAndWait().orElse(noBtn);
        System.out.println("User selected: " + result.getText());
        return result == yesBtn;
    }
    
    private void bookAppointmentSimple(Patient p) {
        System.out.println("=== BOOKING APPOINTMENT ===");
        
        // Ask for doctor name
        TextInputDialog doctorDialog = new TextInputDialog("Smith");
        doctorDialog.setTitle("Doctor Information");
        doctorDialog.setHeaderText("Enter Doctor's Name");
        doctorDialog.setContentText("Doctor:");
        
        String doctorName = doctorDialog.showAndWait().orElse(null);
        System.out.println("Doctor name entered: " + doctorName);
        
        if (doctorName == null || doctorName.trim().isEmpty()) {
            System.out.println("No doctor name provided - cancelling appointment");
            return;
        }
        
        // Ask for specialization
        ChoiceDialog<String> specDialog = new ChoiceDialog<>("General Physician",
            "General Physician", "Cardiologist", "Endocrinologist", 
            "Dietitian/Nutritionist", "Internal Medicine", "Family Medicine"
        );
        specDialog.setTitle("Doctor Specialization");
        specDialog.setHeaderText("Select Doctor's Specialization");
        specDialog.setContentText("Specialization:");
        
        String specialization = specDialog.showAndWait().orElse("General Physician");
        System.out.println("Specialization selected: " + specialization);
        
        // Ask for date
        Dialog<LocalDate> dateDialog = new Dialog<>();
        dateDialog.setTitle("Appointment Date");
        dateDialog.setHeaderText("Select Appointment Date");
        
        DatePicker datePicker = new DatePicker(LocalDate.now().plusDays(1));
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });
        
        dateDialog.getDialogPane().setContent(datePicker);
        dateDialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dateDialog.setResultConverter(button -> button == ButtonType.OK ? datePicker.getValue() : null);
        
        LocalDate selectedDate = dateDialog.showAndWait().orElse(LocalDate.now().plusDays(1));
        System.out.println("Date selected: " + selectedDate);
        
        // Ask for time
        ChoiceDialog<String> timeDialog = new ChoiceDialog<>("10:00 AM",
            "09:00 AM", "09:30 AM", "10:00 AM", "10:30 AM", "11:00 AM", "11:30 AM",
            "12:00 PM", "12:30 PM", "02:00 PM", "02:30 PM", "03:00 PM", "03:30 PM",
            "04:00 PM", "04:30 PM", "05:00 PM", "05:30 PM"
        );
        timeDialog.setTitle("Appointment Time");
        timeDialog.setHeaderText("Select Appointment Time");
        timeDialog.setContentText("Time:");
        
        String selectedTime = timeDialog.showAndWait().orElse("10:00 AM");
        System.out.println("Time selected: " + selectedTime);
        
        // Parse time and create appointment datetime
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("h:mm a", java.util.Locale.US);
        LocalTime time = LocalTime.parse(selectedTime, timeFormatter);
        LocalDateTime appointmentTime = LocalDateTime.of(selectedDate, time);
        
        Appointment appointment = new Appointment(
            p.getName(),
            doctorName.trim(),
            specialization,
            appointmentTime,
            String.format("High-risk patient (%.1f%%) - Requires immediate medical evaluation", p.getLastRisk() * 100),
            p.getLastRisk() * 100
        );
        
        System.out.println("Appointment details:");
        System.out.println("  Patient: " + appointment.getPatientName());
        System.out.println("  Doctor: " + appointment.getDoctorName());
        System.out.println("  Specialization: " + appointment.getSpecialization());
        System.out.println("  DateTime: " + appointment.getAppointmentDateTime());
        System.out.println("\nSaving to database...");
        
        try {
            appointmentRepo.save(appointment);
            System.out.println("✓✓✓ APPOINTMENT SAVED SUCCESSFULLY ✓✓✓\n");
            
            // Show success message
            Alert success = new Alert(AlertType.INFORMATION);
            success.setTitle("Appointment Booked");
            success.setHeaderText("Success!");
            success.setContentText(String.format(
                "Appointment Details:\n\n" +
                "Patient: %s\n" +
                "Doctor: Dr. %s\n" +
                "Specialization: %s\n" +
                "Date & Time: %s\n" +
                "Status: SCHEDULED",
                appointment.getPatientName(),
                appointment.getDoctorName(),
                appointment.getSpecialization(),
                appointment.getAppointmentDateTime().format(
                    DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a")
                )
            ));
            success.showAndWait();
            
        } catch (Exception e) {
            System.err.println("ERROR saving appointment:");
            e.printStackTrace();
            
            Alert error = new Alert(AlertType.ERROR);
            error.setTitle("Error");
            error.setContentText("Failed to book appointment: " + e.getMessage());
            error.showAndWait();
        }
    }

    @FXML
    public void back() {
        System.out.println("Back button clicked");
        try {
            App.setRoot("dashboard.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
