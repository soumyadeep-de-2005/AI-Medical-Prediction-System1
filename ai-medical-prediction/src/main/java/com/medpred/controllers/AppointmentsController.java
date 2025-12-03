package com.medpred.controllers;

import com.medpred.App;
import com.medpred.dao.AppointmentRepository;
import com.medpred.model.Appointment;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AppointmentsController {

    @FXML private TableView<Appointment> appointmentsTable;
    @FXML private TableColumn<Appointment, String> patientCol;
    @FXML private TableColumn<Appointment, String> doctorCol;
    @FXML private TableColumn<Appointment, String> specializationCol;
    @FXML private TableColumn<Appointment, String> dateTimeCol;
    @FXML private TableColumn<Appointment, String> statusCol;
    @FXML private TableColumn<Appointment, Double> riskCol;

    private final AppointmentRepository appointmentRepo = new AppointmentRepository();
    private ObservableList<Appointment> appointmentsList;

    @FXML
    public void initialize() {
        // Set up table columns
        patientCol.setCellValueFactory(new PropertyValueFactory<>("patientName"));
        doctorCol.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        specializationCol.setCellValueFactory(new PropertyValueFactory<>("specialization"));
        
        dateTimeCol.setCellValueFactory(new PropertyValueFactory<>("appointmentDateTime"));
        dateTimeCol.setCellFactory(column -> new TableCell<Appointment, String>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");
            
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    Appointment appointment = getTableView().getItems().get(getIndex());
                    setText(appointment.getAppointmentDateTime().format(formatter));
                }
            }
        });
        
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        riskCol.setCellValueFactory(new PropertyValueFactory<>("riskPercentage"));
        riskCol.setCellFactory(column -> new TableCell<Appointment, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.1f%%", item));
                }
            }
        });
        
        loadAppointments();
    }

    private void loadAppointments() {
        List<Appointment> appointments = appointmentRepo.findAll();
        appointmentsList = FXCollections.observableArrayList(appointments);
        appointmentsTable.setItems(appointmentsList);
    }

    @FXML
    public void refresh() {
        loadAppointments();
    }

    @FXML
    public void back() {
        try {
            App.setRoot("dashboard.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
