package com.medpred.controllers;

import java.time.format.DateTimeFormatter;
import java.util.List;

import com.medpred.App;
import com.medpred.dao.AppointmentRepository;
import com.medpred.dao.PatientRepository;
import com.medpred.model.Appointment;
import com.medpred.model.Patient;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class PredictionsController {

    @FXML private TableView<Row> table;
    @FXML private TableColumn<Row, String> nameCol;
    @FXML private TableColumn<Row, Integer> ageCol;
    @FXML private TableColumn<Row, String> sexCol;
    @FXML private TableColumn<Row, String> riskCol;
    @FXML private TableColumn<Row, String> dateCol;
    @FXML private TableColumn<Row, String> appointmentCol;

    private final PatientRepository patientRepo = new PatientRepository();
    private final AppointmentRepository appointmentRepo = new AppointmentRepository();

    public static class Row {
        private final String name;
        private final int age;
        private final String sex;
        private final String risk;
        private final String date;
        private final String appointment;

        public Row(String name, int age, String sex, String risk, String date, String appointment) {
            this.name = name;
            this.age = age;
            this.sex = sex;
            this.risk = risk;
            this.date = date;
            this.appointment = appointment;
        }

        public String getName() { return name; }
        public int getAge() { return age; }
        public String getSex() { return sex; }
        public String getRisk() { return risk; }
        public String getDate() { return date; }
        public String getAppointment() { return appointment; }
    }

    @FXML
    public void initialize() {
        System.out.println("Initializing Predictions view...");
        
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        ageCol.setCellValueFactory(new PropertyValueFactory<>("age"));
        sexCol.setCellValueFactory(new PropertyValueFactory<>("sex"));
        riskCol.setCellValueFactory(new PropertyValueFactory<>("risk"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        appointmentCol.setCellValueFactory(new PropertyValueFactory<>("appointment"));

        // Load data
        List<Patient> patients = patientRepo.findAll();
        List<Appointment> allAppointments = appointmentRepo.findAll();

        System.out.println("Found " + patients.size() + " patients");
        System.out.println("Found " + allAppointments.size() + " appointments");

        List<Row> rows = patients.stream()
            .map(p -> {
                // Find appointment for this patient
                String appointmentInfo = findAppointmentForPatient(p, allAppointments);
                
                return new Row(
                    p.getName(),
                    p.getAge(),
                    p.getSex(),
                    String.format("%.1f%%", p.getLastRisk() * 100),
                    p.getTimestamp() == null ? "" : formatTimestamp(p.getTimestamp()),
                    appointmentInfo
                );
            })
            .toList();

        table.setItems(FXCollections.observableArrayList(rows));
        System.out.println("Table loaded with " + rows.size() + " rows\n");
    }

    private String findAppointmentForPatient(Patient patient, List<Appointment> appointments) {
        // Show "No Appointment" for low-risk patients
        if (patient.getLastRisk() < 0.5) {
            return "No Appointment (Low Risk)";
        }
        
        if (patient.getName() == null) {
            return "No Appointment";
        }
        
        // Normalize patient name for comparison
        String normalizedPatientName = patient.getName().trim().toLowerCase();
        
        return appointments.stream()
            .filter(a -> {
                if (a.getPatientName() == null) return false;
                String normalizedAppointmentName = a.getPatientName().trim().toLowerCase();
                return normalizedAppointmentName.equals(normalizedPatientName);
            })
            .findFirst()
            .map(a -> {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, hh:mm a");
                return String.format("Dr. %s - %s (%s)",
                    a.getDoctorName(),
                    a.getAppointmentDateTime().format(formatter),
                    a.getStatus()
                );
            })
            .orElse("No Appointment");
    }

    private String formatTimestamp(String timestamp) {
        try {
            // Parse ISO timestamp and format it nicely
            java.time.Instant instant = java.time.Instant.parse(timestamp);
            java.time.LocalDateTime dateTime = java.time.LocalDateTime.ofInstant(
                instant, java.time.ZoneId.systemDefault()
            );
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
            return dateTime.format(formatter);
        } catch (Exception e) {
            return timestamp; // Return as-is if parsing fails
        }
    }

    @FXML
    public void refresh() {
        System.out.println("Refreshing predictions view...");
        initialize();
    }

    @FXML
    @SuppressWarnings("CallToPrintStackTrace")
    public void back() {
        try {
            App.setRoot("dashboard.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
