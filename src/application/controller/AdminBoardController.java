package application.controller;

import application.database.DatabaseHandler;
import application.model.Booking;
import application.model.Bus;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.scene.layout.AnchorPane;

import java.time.LocalDate;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class AdminBoardController {

    @FXML
    private AnchorPane mainadminsection;
    @FXML
    private AnchorPane viewpassengersection;
    @FXML
    private AnchorPane viewbookingsection;

    @FXML
    private TextField busntfid;
    @FXML
    private TextField busnotfid;
    @FXML
    private TextField dispachertfid;
    @FXML
    private TextField sourcetfid;
    @FXML
    private TextField destinationtfid;
    @FXML
    private DatePicker journeydatepicid;
    @FXML
    private ComboBox<String> hourCombid;
    @FXML
    private ComboBox<String> minuteCombid;
    @FXML
    private ComboBox<String> ampmCombid;
    @FXML
    private TextField pricetfid;
    @FXML
    private TextField totalseattfid;

    @FXML
    private TableView<Bus> adtableviewid;
    @FXML
    private TableColumn<Bus, String> adbusnameclnid;
    @FXML
    private TableColumn<Bus, String> adbusnoclnid;
    @FXML
    private TableColumn<Bus, String> addispacherclnid;
    @FXML
    private TableColumn<Bus, String> adsourceclnid;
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
    private TableView<Booking> viewpassengertableid;
    @FXML
    private TableColumn<Booking, Integer> passengeridclnid;
    @FXML
    private TableColumn<Booking, String> nameclnid;
    @FXML
    private TableColumn<Booking, String> phonenoclnid;
    @FXML
    private TableColumn<Booking, String> busnoclnid;
    @FXML
    private TableColumn<Booking, String> destinationclnid;
    @FXML
    private TableColumn<Booking, String> seatnoclnid;

    @FXML
    private TableView<Booking> viewbookingtableid;
    @FXML
    private TableColumn<Booking, Integer> vbbookingidclnid;
    @FXML
    private TableColumn<Booking, String> vbnameclnid;
    @FXML
    private TableColumn<Booking, String> vbbusnoclnid;
    @FXML
    private TableColumn<Booking, String> vbdestinationclnid;
    @FXML
    private TableColumn<Booking, LocalDate> vbjourneydateclnid;
    @FXML
    private TableColumn<Booking, String> vbseatnoclnid;
    @FXML
    private TableColumn<Booking, String> vbpaymentstatusclnid;
    @FXML
    private TableColumn<Booking, String> vbticketstatusclnid;
    @FXML
    private TableColumn<Booking, String> vbcancelrequastclnid;
    @FXML
    private TableColumn<Booking, String> vbtransactionidclnid;
    @FXML
    private TableColumn<Booking, String> vbpaymentmethodclnid;
    @FXML
    private TableColumn<Booking, Void> vbactionsclnid;

    // Passenger Search/Filter Fields
    @FXML
    private ComboBox<String> busnocombid;
    @FXML
    private ComboBox<String> destinationcombid;
    @FXML
    private ComboBox<String> psourcecombid;
    @FXML
    private TextField pusernameid;
    @FXML
    private DatePicker datepickerserchid;

    // Payment Verification
    @FXML
    private TextField selectedBookingIdTf;
    private String currentReceiptPath;

    @FXML
    private void handleViewReceipt(javafx.event.ActionEvent event) {
        if (currentReceiptPath == null || currentReceiptPath.isEmpty()) {
            showAlert("Info", "No receipt uploaded for this booking.");
            return;
        }
        try {
            java.io.File file = new java.io.File(currentReceiptPath);
            if (!file.exists()) {
                showAlert("Error", "Receipt file not found on disk: " + currentReceiptPath);
                return;
            }
            Stage stage = new Stage();
            stage.setTitle("Receipt View");
            javafx.scene.image.ImageView imageView = new javafx.scene.image.ImageView(
                    new javafx.scene.image.Image(file.toURI().toString()));
            imageView.setPreserveRatio(true);
            imageView.setFitHeight(600);
            imageView.setFitWidth(800);
            javafx.scene.layout.StackPane root = new javafx.scene.layout.StackPane(imageView);
            Scene scene = new Scene(root, 800, 600);
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleApprovePayment(javafx.event.ActionEvent event) {
        Booking selected = viewbookingtableid.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Warning", "Select a booking first.");
            return;
        }
        handleApproveInline(selected);
    }

    @FXML
    private void handleRejectPayment(javafx.event.ActionEvent event) {
        Booking selected = viewbookingtableid.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Warning", "Select a booking first.");
            return;
        }
        handleRejectInline(selected);
    }

    private void handleApproveInline(Booking booking) {
        if (booking == null)
            return;
        try {
            String trxId = booking.getTransactionId();
            if (trxId != null && !trxId.isEmpty() && !"N/A".equals(trxId)) {
                // If it's a bulk payment, we approve all associated tickets
                DatabaseHandler.updateBookingsByTransactionId(trxId, "Paid", "Confirmed");
                showAlert("Success", "Payment Approved for all tickets shared with Transaction ID: " + trxId);
            } else {
                DatabaseHandler.updateBookingStatus(booking.getBookingId(), "Paid", "Confirmed");
                showAlert("Success", "Payment Approved for Booking ID " + booking.getBookingId());
            }
            loadBookingData(); // Refresh table
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to approve payment: " + e.getMessage());
        }
    }

    private void handleRejectInline(Booking booking) {
        if (booking == null)
            return;
        try {
            String trxId = booking.getTransactionId();
            if (trxId != null && !trxId.isEmpty() && !"N/A".equals(trxId)) {
                // Bulk reject
                DatabaseHandler.updateBookingsByTransactionId(trxId, "Failed", "Cancelled");
                showAlert("Success", "Payment Rejected for all tickets shared with Transaction ID: " + trxId);
            } else {
                DatabaseHandler.updateBookingStatus(booking.getBookingId(), "Failed", "Cancelled");
                showAlert("Success", "Payment Rejected for Booking ID " + booking.getBookingId());
            }
            loadBookingData(); // Refresh table
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to reject payment: " + e.getMessage());
        }
    }

    private void handleViewReceiptInline(String path) {
        if (path == null || path.isEmpty() || "N/A".equals(path)) {
            showAlert("Info", "No receipt uploaded for this booking.");
            return;
        }
        try {
            java.io.File file = new java.io.File(path);
            if (!file.exists()) {
                showAlert("Error", "Receipt file not found on disk: " + path);
                return;
            }
            Stage stage = new Stage();
            stage.setTitle("Receipt View");
            ImageView imageView = new ImageView(new Image(file.toURI().toString()));
            imageView.setPreserveRatio(true);
            imageView.setFitHeight(600);
            imageView.setFitWidth(800);
            StackPane root = new StackPane(imageView);
            Scene scene = new Scene(root, 800, 600);
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load image: " + e.getMessage());
        }
    }

    private ObservableList<Bus> busList = FXCollections.observableArrayList();
    private ObservableList<Booking> bookingList = FXCollections.observableArrayList();

    @FXML
    private void handleViewPassenger() {
        mainadminsection.setVisible(false);
        viewpassengersection.setVisible(true);
        viewbookingsection.setVisible(false);

        loadPassengerFilters();
        refreshPassengerTable();
    }

    private void loadPassengerFilters() {
        if (busnocombid != null) {
            busnocombid.setItems(DatabaseHandler.getBookedBusNos());
            busnocombid.setValue("All");
        }
        if (destinationcombid != null) {
            destinationcombid.setItems(DatabaseHandler.getBookedDestinations());
            destinationcombid.setValue("All");
        }
        if (psourcecombid != null) {
            psourcecombid.setItems(DatabaseHandler.getBookedSources());
            psourcecombid.setValue("All");
        }
        if (pusernameid != null) {
            pusernameid.clear();
        }
        if (datepickerserchid != null) {
            datepickerserchid.setValue(null);
        }
    }

    private void refreshPassengerTable() {
        ObservableList<Booking> allBookings = DatabaseHandler.getAllBookings();
        ObservableList<Booking> confirmedBookings = FXCollections.observableArrayList();
        for (Booking b : allBookings) {
            if ("Paid".equalsIgnoreCase(b.getPaymentStatus()) || "Confirmed".equalsIgnoreCase(b.getTicketStatus())) {
                confirmedBookings.add(b);
            }
        }
        if (viewpassengertableid != null) {
            viewpassengertableid.setItems(confirmedBookings);
        }
    }

    @FXML
    private void handleViewBooking() {
        mainadminsection.setVisible(false);
        viewbookingsection.setVisible(true);
        loadBookingData();
    }

    @FXML
    private void handleBack() {
        mainadminsection.setVisible(true);
        viewpassengersection.setVisible(false);
        viewbookingsection.setVisible(false);
        clearFields();
    }

    @FXML
    private void handleAdd() {
        if (validateBusFields()) {
            Bus bus = new Bus(
                    busntfid.getText(),
                    busnotfid.getText(),
                    dispachertfid.getText(),
                    sourcetfid.getText(),
                    destinationtfid.getText(),
                    journeydatepicid.getValue(),
                    getSelectedTime(),
                    Double.parseDouble(pricetfid.getText()),
                    Integer.parseInt(totalseattfid.getText()));
            DatabaseHandler.addBus(bus);
            busList.add(bus);
            clearFields();
            showAlert("Success", "Bus added successfully!");
        }
    }

    @FXML
    private void handleUpdate() {
        if (validateBusFields()) {
            Bus bus = new Bus(
                    busntfid.getText(),
                    busnotfid.getText(),
                    dispachertfid.getText(),
                    sourcetfid.getText(),
                    destinationtfid.getText(),
                    journeydatepicid.getValue(),
                    getSelectedTime(),
                    Double.parseDouble(pricetfid.getText()),
                    Integer.parseInt(totalseattfid.getText()));
            DatabaseHandler.updateBus(bus);
            handleRefresh(); // Reload data
            clearFields();
            showAlert("Success", "Bus updated successfully!");
        }
    }

    @FXML
    private void handleDelete() {
        String busNo = busnotfid.getText();
        if (busNo != null && !busNo.isEmpty()) {
            DatabaseHandler.deleteBus(busNo);
            handleRefresh(); // Reload data
            clearFields();
            showAlert("Success", "Bus deleted successfully!");
        } else {
            showAlert("Error", "Please select a bus to delete.");
        }
    }

    @FXML
    private void handleDesplay() {
        loadBusData();
        clearFields();
    }

    @FXML
    private void handlePassengerSearch() {
        String busNoFilter = busnocombid.getValue();
        String destFilter = destinationcombid.getValue();
        String sourceFilter = psourcecombid.getValue();
        String userFilter = pusernameid.getText().toLowerCase();
        LocalDate dateFilter = datepickerserchid.getValue();

        ObservableList<Booking> allBookings = DatabaseHandler.getAllBookings();
        ObservableList<Booking> filtered = FXCollections.observableArrayList();

        for (Booking b : allBookings) {
            // Only confirm/paid
            if (!"Paid".equalsIgnoreCase(b.getPaymentStatus()) && !"Confirmed".equalsIgnoreCase(b.getTicketStatus())) {
                continue;
            }

            boolean match = true;
            if (busNoFilter != null && !"All".equals(busNoFilter) && !b.getBusNo().equals(busNoFilter))
                match = false;
            if (destFilter != null && !"All".equals(destFilter) && !b.getDestination().equals(destFilter))
                match = false;
            if (userFilter != null && !userFilter.isEmpty() && !b.getUsername().toLowerCase().contains(userFilter))
                match = false;
            if (dateFilter != null && !b.getJourneyDate().equals(dateFilter))
                match = false;

            // Source check requires looking up the bus info or having it in Booking
            if (match && sourceFilter != null && !"All".equals(sourceFilter)) {
                // Quick check: we can assume the source matches if it's in the list,
                // but let's be accurate. We'd need to join or have source in Booking model.
                // Since I added getBookedSources with a join, I'll trust the criteria.
                // To be 100% sure without modifying Booking model again, we lookup bus source.
                Bus bus = DatabaseHandler.getAllBuses().stream()
                        .filter(busObj -> busObj.getBusNo().equals(b.getBusNo()))
                        .findFirst().orElse(null);
                if (bus == null || !sourceFilter.equals(bus.getSource())) {
                    match = false;
                }
            }

            if (match) {
                filtered.add(b);
            }
        }
        viewpassengertableid.setItems(filtered);
    }

    @FXML
    private void handleSearch() {
        // Shared Refresh/Search logic
        handlePassengerSearch();
    }

    @FXML
    private void handleRefresh() {
        loadBusData();
        loadBookingData();
    }

    private void loadBusData() {
        busList = DatabaseHandler.getAllBuses();
        adtableviewid.setItems(busList);
    }

    private void loadBookingData() {
        bookingList.clear();
        bookingList.addAll(DatabaseHandler.getAllBookings());
        viewbookingtableid.setItems(bookingList);
    }

    private boolean validateBusFields() {
        try {
            if (busntfid.getText().isEmpty() || busnotfid.getText().isEmpty() ||
                    dispachertfid.getText().isEmpty() || sourcetfid.getText().isEmpty()
                    || destinationtfid.getText().isEmpty() ||
                    journeydatepicid.getValue() == null || getSelectedTime() == null ||
                    pricetfid.getText().isEmpty() || totalseattfid.getText().isEmpty()) {
                showAlert("Error", "Please fill all fields.");
                return false;
            }

            if (journeydatepicid.getValue().isBefore(LocalDate.now())) {
                showAlert("Error", "Journey date cannot be in the past.");
                return false;
            }

            Double.parseDouble(pricetfid.getText());
            Integer.parseInt(totalseattfid.getText());
            return true;
        } catch (NumberFormatException e) {
            showAlert("Error", "Price and Seats must be valid numbers.");
            return false;
        }
    }

    private void clearFields() {
        busntfid.clear();
        busnotfid.clear();
        dispachertfid.clear();
        sourcetfid.clear();
        destinationtfid.clear();
        journeydatepicid.setValue(null);
        clearTimePicker();
        pricetfid.clear();
        totalseattfid.clear();
    }

    private void populateFields(Bus bus) {
        if (bus != null) {
            busntfid.setText(bus.getBusName());
            busnotfid.setText(bus.getBusNo());
            dispachertfid.setText(bus.getDispatcher());
            sourcetfid.setText(bus.getSource());
            destinationtfid.setText(bus.getDestination());
            journeydatepicid.setValue(bus.getJourneyDate());
            setPickerTime(bus.getJourneyTime());
            pricetfid.setText(String.valueOf(bus.getPrice()));
            totalseattfid.setText(String.valueOf(bus.getTotalSeats()));
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/view/Login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) mainadminsection.getScene().getWindow();
            stage.setTitle("Bus Reservation System");
            stage.setScene(new Scene(root, 900, 700)); // Reset size
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void initialize() {
        try {
            System.out.println("DEBUG: Force initializing AdminBoardController columns...");

            // Make sure sections are correct
            if (mainadminsection != null)
                mainadminsection.setVisible(true);
            if (viewpassengersection != null)
                viewpassengersection.setVisible(false);
            if (viewbookingsection != null)
                viewbookingsection.setVisible(false);

            // Bus Table Binding
            if (adbusnameclnid != null)
                adbusnameclnid.setCellValueFactory(cell -> cell.getValue().busNameProperty());
            if (adbusnoclnid != null)
                adbusnoclnid.setCellValueFactory(cell -> cell.getValue().busNoProperty());
            if (addispacherclnid != null)
                addispacherclnid.setCellValueFactory(cell -> cell.getValue().dispatcherProperty());
            if (adsourceclnid != null)
                adsourceclnid.setCellValueFactory(cell -> cell.getValue().sourceProperty());
            if (addestinationclnid != null)
                addestinationclnid.setCellValueFactory(cell -> cell.getValue().destinationProperty());
            if (adjourneyclnid != null)
                adjourneyclnid.setCellValueFactory(cell -> cell.getValue().journeyDateProperty());
            if (adjourneytimeclnid != null)
                adjourneytimeclnid.setCellValueFactory(cell -> cell.getValue().journeyTimeProperty());
            if (adpriceclnid != null)
                adpriceclnid.setCellValueFactory(cell -> cell.getValue().priceProperty().asObject());
            if (adtotalseatclnid != null)
                adtotalseatclnid.setCellValueFactory(cell -> cell.getValue().totalSeatsProperty().asObject());
            if (adtableviewid != null) {
                adtableviewid.getSelectionModel().selectedItemProperty()
                        .addListener((obs, old, newSelection) -> populateFields(newSelection));
            }

            // Booking Table Binding - CRITICAL SECTION
            // Explicitly checking if these fields are injected.
            // If they are null, we want a NullPointerException to know injection failed.

            vbbookingidclnid.setCellValueFactory(cell -> cell.getValue().bookingIdProperty().asObject());
            vbnameclnid.setCellValueFactory(cell -> cell.getValue().nameProperty());
            vbbusnoclnid.setCellValueFactory(cell -> cell.getValue().busNoProperty());
            vbdestinationclnid.setCellValueFactory(cell -> cell.getValue().destinationProperty());
            vbjourneydateclnid.setCellValueFactory(cell -> cell.getValue().journeyDateProperty());
            vbseatnoclnid.setCellValueFactory(cell -> cell.getValue().seatNoProperty());
            vbpaymentstatusclnid.setCellValueFactory(cell -> cell.getValue().paymentStatusProperty());
            vbticketstatusclnid.setCellValueFactory(cell -> cell.getValue().ticketStatusProperty());
            vbcancelrequastclnid.setCellValueFactory(cell -> cell.getValue().cancelRequestProperty());

            // New Columns
            vbtransactionidclnid.setCellValueFactory(cell -> cell.getValue().transactionIdProperty());
            if (vbpaymentmethodclnid != null) {
                vbpaymentmethodclnid.setCellValueFactory(cell -> cell.getValue().paymentMethodProperty());
            }

            vbactionsclnid.setCellFactory(param -> new TableCell<Booking, Void>() {
                private final Button approveBtn = new Button("Approve");
                private final Button rejectBtn = new Button("Reject");
                private final Button viewBtn = new Button("View Receipt");
                private final javafx.scene.layout.HBox pane = new javafx.scene.layout.HBox(5, viewBtn, approveBtn,
                        rejectBtn);

                {
                    approveBtn.setStyle("-fx-background-color: #20dfae; -fx-text-fill: white; -fx-font-size: 10px;");
                    rejectBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-size: 10px;");
                    viewBtn.setStyle("-fx-background-color: #3b80c4; -fx-text-fill: white; -fx-font-size: 10px;");

                    approveBtn.setOnAction(event -> {
                        Booking booking = getTableView().getItems().get(getIndex());
                        handleApproveInline(booking);
                    });
                    rejectBtn.setOnAction(event -> {
                        Booking booking = getTableView().getItems().get(getIndex());
                        handleRejectInline(booking);
                    });
                    viewBtn.setOnAction(event -> {
                        Booking booking = getTableView().getItems().get(getIndex());
                        handleViewReceiptInline(booking.getReceiptPath());
                    });
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        Booking booking = getTableView().getItems().get(getIndex());
                        if (booking != null && "Pending".equalsIgnoreCase(booking.getPaymentStatus())) {
                            setGraphic(pane);
                        } else {
                            setGraphic(null);
                        }
                    }
                }
            });

            // Passenger Table Binding
            if (passengeridclnid != null)
                passengeridclnid.setCellValueFactory(cell -> cell.getValue().bookingIdProperty().asObject()); // Using
                                                                                                              // Booking
                                                                                                              // ID as
                                                                                                              // Passenger
                                                                                                              // ID
            if (nameclnid != null)
                nameclnid.setCellValueFactory(cell -> cell.getValue().nameProperty());
            if (phonenoclnid != null)
                phonenoclnid.setCellValueFactory(cell -> cell.getValue().phoneNoProperty());
            if (busnoclnid != null)
                busnoclnid.setCellValueFactory(cell -> cell.getValue().busNoProperty());
            if (destinationclnid != null)
                destinationclnid.setCellValueFactory(cell -> cell.getValue().destinationProperty());
            if (seatnoclnid != null)
                seatnoclnid.setCellValueFactory(cell -> cell.getValue().seatNoProperty());

            System.out.println("DEBUG: Booking columns initialized successfully.");

            loadBusData();
            setupTimePicker();
            // loadBookingData(); // Don't load explicitly here unless view is visible to
            // avoid overhead

            if (viewbookingtableid != null) {
                viewbookingtableid.getSelectionModel().selectedItemProperty().addListener((obs, old, newSelection) -> {
                    if (newSelection != null) {
                        if (selectedBookingIdTf != null) {
                            selectedBookingIdTf.setText(String.valueOf(newSelection.getBookingId()));
                        }
                        currentReceiptPath = newSelection.getReceiptPath();
                        System.out.println("DEBUG: Selected booking " + newSelection.getBookingId() + ", Path: "
                                + currentReceiptPath);
                    }
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("CRITICAL ERROR IN INITIALIZE: " + e.getMessage());
            showAlert("Error", "Failed to initialize Admin Dashboard: " + e.getMessage());
        }
    }

    private void setupTimePicker() {
        if (hourCombid != null) {
            hourCombid.setItems(FXCollections.observableArrayList(
                    "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"));
        }
        if (minuteCombid != null) {
            minuteCombid.setItems(FXCollections.observableArrayList(
                    "00", "15", "30", "45"));
            // User can type custom minutes too if we make it editable, but let's stick to
            // these for simplicity.
        }
        if (ampmCombid != null) {
            ampmCombid.setItems(FXCollections.observableArrayList("AM", "PM"));
        }
    }

    private String getSelectedTime() {
        String h = hourCombid.getValue();
        String m = minuteCombid.getValue();
        String ap = ampmCombid.getValue();
        if (h == null || m == null || ap == null)
            return null;
        return h + ":" + m + " " + ap;
    }

    private void setPickerTime(String time) {
        if (time == null || !time.contains(":") || !time.contains(" ")) {
            clearTimePicker();
            return;
        }
        try {
            String[] parts = time.split("[: ]");
            if (parts.length == 3) {
                hourCombid.setValue(parts[0]);
                minuteCombid.setValue(parts[1]);
                ampmCombid.setValue(parts[2]);
            }
        } catch (Exception e) {
            clearTimePicker();
        }
    }

    private void clearTimePicker() {
        hourCombid.setValue(null);
        minuteCombid.setValue(null);
        ampmCombid.setValue(null);
    }

    @FXML
    private void handleDeleteBooking() {
        if (selectedBookingIdTf != null && !selectedBookingIdTf.getText().isEmpty()) {
            try {
                int bookingId = Integer.parseInt(selectedBookingIdTf.getText());

                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Delete Booking");
                alert.setHeaderText("Delete Booking ID: " + bookingId);
                alert.setContentText("Are you sure you want to permanently delete this booking?");

                if (alert.showAndWait().get() == ButtonType.OK) {
                    DatabaseHandler.deleteBooking(bookingId);
                    showAlert("Success", "Booking Deleted Successfully.");

                    // Clear selection
                    selectedBookingIdTf.clear();
                    if (currentReceiptPath != null)
                        currentReceiptPath = null;

                    // Refresh
                    handleViewBooking();
                }
            } catch (NumberFormatException e) {
                showAlert("Error", "Invalid Booking ID selected.");
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Error", "Could not delete booking: " + e.getMessage());
            }
        } else {
            showAlert("Warning", "Please select a booking from the table first.");
        }
    }
}
