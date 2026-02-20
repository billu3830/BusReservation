package application;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class UserBoard {

    @FXML
    private AnchorPane mainuserboardsection;
    @FXML
    private AnchorPane viewbookinghistorysection;

    @FXML
    private TextField unametfid;
    @FXML
    private TextField uphonenotfid;
    @FXML
    private TextField ubusnotfid;
    @FXML
    private TextField udestinationtfid;
    @FXML
    private ComboBox<String> uselectseatcbid;
    @FXML
    private ComboBox<String> udestinationcombid;
    @FXML
    private DatePicker udatepicid;

    @FXML
    private TableView<Bus> tableviewid;
    @FXML
    private TableColumn<Bus, String> adbusnameclnid;
    @FXML
    private TableColumn<Bus, String> adbusnoclnid;
    @FXML
    private TableColumn<Bus, String> addispacherclnid;
    @FXML
    private TableColumn<Bus, String> addestinationclnid;
    @FXML
    private TableColumn<Bus, LocalDate> adjourneyclnid;
    @FXML
    private TableColumn<Bus, String> adjourneytimeclnid;
    @FXML
    private TableColumn<Bus, Double> adpriceclnid;
    @FXML
    private TableColumn<Bus, Integer> adtotalseatclnid;

    @FXML
    private TableView<Booking> viewbookinghistorytableid;
    @FXML
    private TableColumn<Booking, Integer> vbbookingidclnid;
    @FXML
    private TableColumn<Booking, String> vbnameclnid;
    @FXML
    private TableColumn<Booking, String> vbphonenoclnid;
    @FXML
    private TableColumn<Booking, String> vbbusnoclnid;
    @FXML
    private TableColumn<Booking, String> vbdestinationclnid;
    @FXML
    private TableColumn<Booking, String> vbseatnoclnid; // Changed from Integer to String

    private final ObservableList<Bus> busList = DataStore.getBuses();
    private final ObservableList<Booking> bookingHistoryList = DataStore.getBookings();
    private Bus selectedBus;

    @FXML
    private void handleLogout() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("Login.fxml"));
            Stage stage = (Stage) unametfid.getScene().getWindow();
            stage.setScene(new Scene(root, 650, 560)); // Adjusted size
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() {
        mainuserboardsection.setVisible(true);
        viewbookinghistorysection.setVisible(false);
        clearBookingFields();
    }

    @FXML
    private void handleAboutUs() {
        showAlert("About Us", "Welcome to Bus Booking System!\nBook your journey with ease.");
    }

    @FXML
    private void handleContact() {
        showAlert("Contact", "For support:\nEmail: support@bus.com\nPhone: +251-976-134-700");
    }

    @FXML
    private void handleSearchDestination() {
        filterBuses();
    }

    @FXML
    private void handleSearchDate() {
        filterBuses();
    }

    @FXML
    private void handleSearchForUser() {
        filterBuses();
    }

    @FXML
    private void handleDesplayAllBus() {
        tableviewid.setItems(busList);
        udestinationcombid.setValue(null);
        udatepicid.setValue(null);
    }

    @FXML
    private void handleBook() {
        if (validateBookingFields()) {
            // Create booking
            String seatLabel = uselectseatcbid.getValue();
            String busNo = ubusnotfid.getText();
            if (!DataStore.isSeatAvailable(busNo, seatLabel)) {
                showAlert("Seat Unavailable", "Please choose another seat.");
                return;
            }
            Booking booking = new Booking(
                    bookingHistoryList.size() + 1,
                    unametfid.getText(),
                    uphonenotfid.getText(),
                    busNo,
                    udestinationtfid.getText(),
                    LocalDate.now(),
                    seatLabel,
                    "Pending",
                    "Confirmed",
                    "No");
            bookingHistoryList.add(booking);
            DataStore.markSeatBooked(busNo, seatLabel);
            // add passenger record
            DataStore.getPassengers().add(new Passenger(
                    DataStore.getPassengers().size() + 1,
                    unametfid.getText(),
                    uphonenotfid.getText(),
                    busNo,
                    udestinationtfid.getText(),
                    parseSeatNumber(seatLabel)));
            clearBookingFields();
            showAlert("Success", "Booking successful! Please proceed to payment.");
        }
    }

    @FXML
    private void handlePayNow() {
        Booking target = getSelectedOrLatestUserBooking();
        if (target != null) {
            target.paymentStatusProperty().set("Paid");
            target.ticketStatusProperty().set("Confirmed");
            showAlert("Payment", "Payment completed. Ticket confirmed.");
        } else {
            showAlert("Payment", "No booking selected or available.");
        }
    }

    @FXML
    private void handleDownloadTicket() {
        Booking target = getSelectedOrLatestUserBooking();
        if (target == null) {
            showAlert("Download Ticket", "Select a booking from history first.");
            return;
        }
        String userHome = System.getProperty("user.home");
        File out = new File(userHome, "Ticket_" + target.getBookingId() + ".txt");
        try (FileWriter fw = new FileWriter(out)) {
            fw.write("Bus Reservation Ticket\n");
            fw.write("Booking ID: " + target.getBookingId() + "\n");
            fw.write("Name: " + target.getName() + "\n");
            fw.write("Phone: " + target.getPhoneNo() + "\n");
            fw.write("Bus No: " + target.getBusNo() + "\n");
            fw.write("Destination: " + target.getDestination() + "\n");
            fw.write("Journey Date: " + target.getJourneyDate() + "\n");
            fw.write("Seat: " + target.getSeatNo() + "\n");
            fw.write("Payment Status: " + target.getPaymentStatus() + "\n");
            fw.write("Ticket Status: " + target.getTicketStatus() + "\n");
        } catch (IOException ex) {
            showAlert("Download Ticket", "Failed to save ticket: " + ex.getMessage());
            return;
        }
        showAlert("Download Ticket", "Ticket saved to: " + out.getAbsolutePath());
    }

    @FXML
    private void handleViewBookingHistory() {
        mainuserboardsection.setVisible(false);
        viewbookinghistorysection.setVisible(true);
        viewbookinghistorytableid.setItems(bookingHistoryList);
    }

    @FXML
    private void handleCancelBooking() {
        Booking selectedBooking = viewbookinghistorytableid.getSelectionModel().getSelectedItem();
        if (selectedBooking != null) {
            bookingHistoryList.remove(selectedBooking);
            showAlert("Cancelled", "Booking cancelled successfully!");
        } else {
            showAlert("Warning", "Please select a booking to cancel.");
        }
    }

    @FXML
    private void handleSelectSeatNo() {
        // Seat selection logic can be added here
    }

    private void filterBuses() {
        String destination = udestinationcombid.getValue();
        LocalDate date = udatepicid.getValue();

        ObservableList<Bus> filteredList = FXCollections.observableArrayList();

        for (Bus bus : busList) {
            boolean match = true;

            if (destination != null && !destination.isEmpty() && !bus.getDestination().equals(destination)) {
                match = false;
            }
            if (date != null && !bus.getJourneyDate().equals(date)) {
                match = false;
            }

            if (match) {
                filteredList.add(bus);
            }
        }

        tableviewid.setItems(filteredList);

        // Update destination combo box
        updateDestinationComboBox();
    }

    private void updateDestinationComboBox() {
        udestinationcombid.getItems().clear();
        for (Bus bus : busList) {
            if (!udestinationcombid.getItems().contains(bus.getDestination())) {
                udestinationcombid.getItems().add(bus.getDestination());
            }
        }
    }

    private void updateSeatComboBox() {
        uselectseatcbid.getItems().clear();
        if (selectedBus != null) {
            for (int i = 1; i <= selectedBus.getTotalSeats(); i++) {
                String label = "Seat " + i;
                if (DataStore.isSeatAvailable(selectedBus.getBusNo(), label)) {
                    uselectseatcbid.getItems().add(label);
                }
            }
        }
    }

    private boolean validateBookingFields() {
        if (unametfid.getText().isEmpty() || uphonenotfid.getText().isEmpty() ||
                ubusnotfid.getText().isEmpty() || udestinationtfid.getText().isEmpty() ||
                uselectseatcbid.getValue() == null) {

            showAlert("Validation Error", "Please fill all booking fields.");
            return false;
        }
        return true;
    }

    private void clearBookingFields() {
        unametfid.clear();
        uphonenotfid.clear();
        ubusnotfid.clear();
        udestinationtfid.clear();
        uselectseatcbid.setValue(null);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void initialize() {
        DataStore.initSampleDataIfEmpty();
        // Set initial visibility
        mainuserboardsection.setVisible(true);
        viewbookinghistorysection.setVisible(false);

        // Bind table columns to Bus properties
        adbusnameclnid.setCellValueFactory(cellData -> cellData.getValue().busNameProperty());
        adbusnoclnid.setCellValueFactory(cellData -> cellData.getValue().busNoProperty());
        addispacherclnid.setCellValueFactory(cellData -> cellData.getValue().dispatcherProperty());
        addestinationclnid.setCellValueFactory(cellData -> cellData.getValue().destinationProperty());
        adjourneyclnid.setCellValueFactory(cellData -> cellData.getValue().journeyDateProperty());
        adjourneytimeclnid.setCellValueFactory(cellData -> cellData.getValue().journeyTimeProperty());
        adpriceclnid.setCellValueFactory(cellData -> cellData.getValue().priceProperty().asObject());
        adtotalseatclnid.setCellValueFactory(cellData -> cellData.getValue().totalSeatsProperty().asObject());

        // Bind booking history table columns - FIXED
        vbbookingidclnid.setCellValueFactory(cellData -> cellData.getValue().bookingIdProperty().asObject());
        vbnameclnid.setCellValueFactory(cellData -> cellData.getValue().nameProperty());
        vbphonenoclnid.setCellValueFactory(cellData -> cellData.getValue().phoneNoProperty());
        vbbusnoclnid.setCellValueFactory(cellData -> cellData.getValue().busNoProperty());
        vbdestinationclnid.setCellValueFactory(cellData -> cellData.getValue().destinationProperty());
        vbseatnoclnid.setCellValueFactory(cellData -> cellData.getValue().seatNoProperty()); // Now works with
                                                                                             // StringProperty

        tableviewid.setItems(busList);

        // Update destination combo box
        updateDestinationComboBox();

        // Add listener to populate fields when bus is selected
        tableviewid.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        selectedBus = newValue;
                        ubusnotfid.setText(newValue.getBusNo());
                        udestinationtfid.setText(newValue.getDestination());
                        updateSeatComboBox();
                    }
                });
    }

    private int parseSeatNumber(String seatLabel) {
        try {
            return Integer.parseInt(seatLabel.replace("Seat", "").trim());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private Booking getSelectedOrLatestUserBooking() {
        Booking selected = viewbookinghistorytableid.getSelectionModel().getSelectedItem();
        if (selected != null)
            return selected;
        String name = unametfid.getText();
        for (int i = bookingHistoryList.size() - 1; i >= 0; i--) {
            Booking b = bookingHistoryList.get(i);
            if (b.getName().equals(name))
                return b;
        }
        return null;
    }
}
