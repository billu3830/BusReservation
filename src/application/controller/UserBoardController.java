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
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import application.ValidationUtils;
import javafx.event.ActionEvent;

public class UserBoardController {

    public static String currentUser = "guest"; // Simple session management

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
    private ComboBox<String> usourcecombid;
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
    private TableColumn<Booking, String> vbseatnoclnid;
    @FXML
    private TableColumn<Booking, String> vbstatusclnid;

    // Payment Logic Fields
    @FXML
    private Label totalAmountLabel;
    @FXML
    private Button payAllBtn;
    @FXML
    private Button deleteBookingBtn;

    private ObservableList<Bus> busList = FXCollections.observableArrayList();
    private ObservableList<Booking> bookingHistoryList = FXCollections.observableArrayList();
    private Bus selectedBus;

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/view/Login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) unametfid.getScene().getWindow();
            stage.setTitle("Bus Reservation System");
            stage.setScene(new Scene(root, 650, 560));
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
        showAlert("Contact", "For support:\nEmail: support@bus.com\nPhone: +251-xxx-xxx-xxx");
    }

    @FXML
    private void handleSearchSource(ActionEvent event) {
        filterBuses();
    }

    @FXML
    private void handleSearchDestination(ActionEvent event) {
        filterBuses();
    }

    @FXML
    private void handleSearchDate() {
        if (udatepicid.getValue() != null && udatepicid.getValue().isBefore(LocalDate.now())) {
            showAlert("Search Date", "Please select a date from today onwards.");
            udatepicid.setValue(null);
            return;
        }
        filterBuses();
    }

    @FXML
    private void handleSearchForUser() {
        filterBuses();
    }

    @FXML
    private void handleDesplayAllBus() {
        loadBusData();
        udestinationcombid.setValue(null);
        udatepicid.setValue(null);
    }

    @FXML
    private void handleBook() {
        if (validateBookingFields()) {
            String name = ValidationUtils.capitalize(unametfid.getText().trim());
            String phone = uphonenotfid.getText().trim();

            if (!ValidationUtils.isValidEthiopianPhone(phone)) {
                showAlert("Validation Error",
                        "Please enter a valid Ethiopian phone number.\nExample: 0912345678 or 0712345678");
                return;
            }

            // Format for DB consistency
            phone = ValidationUtils.formatEthiopianPhone(phone);
            unametfid.setText(name); // Show capitalized name in UI
            uphonenotfid.setText(phone); // Show formatted phone in UI

            String seatLabel = uselectseatcbid.getValue();
            String busNo = ubusnotfid.getText();

            LocalDate jDate = selectedBus != null ? selectedBus.getJourneyDate() : LocalDate.now();

            if (DatabaseHandler.isSeatBooked(busNo, seatLabel, jDate)) {
                showAlert("Seat Unavailable", "This seat is already booked. Please choose another.");
                updateSeatComboBox(); // Refresh to remove it if it was stale
                return;
            }

            Booking booking = new Booking(
                    0, // ID auto-incremented by DB
                    unametfid.getText(),
                    uphonenotfid.getText(),
                    busNo,
                    udestinationtfid.getText(),
                    selectedBus != null ? selectedBus.getJourneyDate() : LocalDate.now(),
                    seatLabel,
                    "Pending", // Payment
                    "Pending", // Ticket
                    "No", // Cancel request
                    "N/A", // Transaction ID
                    "N/A", // Receipt Path
                    "N/A" // Payment Method
            );

            if (DatabaseHandler.addBooking(booking, currentUser)) {
                clearBookingFields();
                showAlert("Success", "Booking successful! Please proceed to payment.");
                updateSeatComboBox(); // Refresh available seats immediately
                loadBookingHistory(); // Refresh history
            } else {
                showAlert("Error", "Failed to book ticket. Database error.");
            }
        }
    }

    @FXML
    private void handlePayNow() {
        // Redirect to Booking History
        handleViewBookingHistory();
        showAlert("Payment", "Please select a booking from the history table to proceed with payment.");
    }

    @FXML
    private void handlePayNowDummy() { // Renamed or removed the old one
    }

    @FXML
    private void handleUploadReceipt(ActionEvent event) {
        // Disabled - now handled sequentially in handlePayAllUnpaid
        showAlert("Tip", "Please click 'Pay All' to start the sequential payment process.");
    }

    @FXML
    private void handlePayAllUnpaid(ActionEvent event) {
        double total = calculateTotalUnpaid();
        if (total <= 0) {
            showAlert("Info", "No unpaid bookings to pay.");
            return;
        }

        // 1. Ask for Payment Method
        java.util.List<String> choices = java.util.Arrays.asList("Telebirr", "CBE", "Abyssinia");
        ChoiceDialog<String> pMethodDialog = new ChoiceDialog<>("Telebirr", choices);
        pMethodDialog.setTitle("Step 1: Select Payment Method");
        pMethodDialog.setHeaderText("Total Amount to Pay: $" + String.format("%.2f", total));
        pMethodDialog.setContentText("Choose your payment method:");
        java.util.Optional<String> pMethodResult = pMethodDialog.showAndWait();
        if (!pMethodResult.isPresent())
            return;
        String pMethod = pMethodResult.get();

        // 2. Ask for Transaction ID
        TextInputDialog trxDialog = new TextInputDialog();
        trxDialog.setTitle("Step 2: Transaction ID");
        trxDialog.setHeaderText("Enter the Transaction ID for your " + pMethod + " payment");
        trxDialog.setContentText("Transaction ID:");
        java.util.Optional<String> trxResult = trxDialog.showAndWait();
        if (!trxResult.isPresent() || trxResult.get().trim().isEmpty()) {
            showAlert("Error", "Transaction ID is required.");
            return;
        }
        String trxId = trxResult.get().trim();

        // 3. Ask for Receipt Screenshot
        showAlert("Step 3: Receipt", "Please select your receipt screenshot in the next window.");
        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Step 3: Upload Receipt Screenshot");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));
        Stage stage = (Stage) mainuserboardsection.getScene().getWindow();
        File receiptFile = fileChooser.showOpenDialog(stage);

        if (receiptFile == null) {
            showAlert("Error", "Receipt screenshot is required.");
            return;
        }

        try {
            // Save file
            File destDir = new File("user_receipts");
            if (!destDir.exists())
                destDir.mkdirs();
            String newFileName = "receipt_all_" + System.currentTimeMillis() + "_" + receiptFile.getName();
            File destFile = new File(destDir, newFileName);
            java.nio.file.Files.copy(receiptFile.toPath(), destFile.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            int count = 0;
            for (Booking b : bookingHistoryList) {
                if ("Pending".equalsIgnoreCase(b.getPaymentStatus()) &&
                        (b.getTransactionId() == null || "N/A".equals(b.getTransactionId())
                                || b.getTransactionId().isEmpty())) {
                    DatabaseHandler.updateBookingPayment(b.getBookingId(), trxId, destFile.getAbsolutePath(), pMethod);
                    count++;
                }
            }

            if (count > 0) {
                showAlert("Success", "Payment submitted for " + count + " bookings! Status pending approval.");
                loadBookingHistory();
            } else {
                showAlert("Error", "Failed to find bookings to update.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to save receipt or update database: " + e.getMessage());
        }
    }

    private double calculateTotalUnpaid() {
        double total = 0;
        for (Booking b : bookingHistoryList) {
            // Check if Not Paid and Not Submitted
            if ("Pending".equalsIgnoreCase(b.getPaymentStatus()) &&
                    (b.getTransactionId() == null || "N/A".equals(b.getTransactionId())
                            || b.getTransactionId().isEmpty())) {
                Bus bus = busList.stream()
                        .filter(busObj -> busObj.getBusNo().equals(b.getBusNo()))
                        .findFirst()
                        .orElse(null);
                if (bus != null) {
                    total += bus.getPrice();
                }
            }
        }
        return total;
    }

    @FXML
    private void handleSubmitPayment(ActionEvent event) {
        Booking selected = viewbookinghistorytableid.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a booking from the history table first.");
            return;
        }

        if ("Paid".equalsIgnoreCase(selected.getPaymentStatus())) {
            showAlert("Info", "This booking is already paid.");
            return;
        }

        double amount = 0;
        Bus bus = busList.stream()
                .filter(b -> b.getBusNo().equals(selected.getBusNo()))
                .findFirst()
                .orElse(null);
        if (bus != null)
            amount = bus.getPrice();

        try {
            // 1. Ask for Payment Method
            java.util.List<String> choices = java.util.Arrays.asList("Telebirr", "CBE", "Abyssinia");
            ChoiceDialog<String> pMethodDialog = new ChoiceDialog<>("Telebirr", choices);
            pMethodDialog.setTitle("Step 1: Payment Method");
            pMethodDialog.setHeaderText("Amount to Pay: $" + String.format("%.2f", amount));
            pMethodDialog.setContentText("Choose your payment method:");
            java.util.Optional<String> pMethodResult = pMethodDialog.showAndWait();
            if (!pMethodResult.isPresent())
                return;
            String pMethod = pMethodResult.get();

            // 2. Ask for Transaction ID
            TextInputDialog trxDialog = new TextInputDialog();
            trxDialog.setTitle("Step 2: Transaction ID");
            trxDialog.setHeaderText("Enter Transaction ID for " + pMethod);
            java.util.Optional<String> trxResult = trxDialog.showAndWait();
            if (!trxResult.isPresent() || trxResult.get().trim().isEmpty())
                return;
            String trxId = trxResult.get().trim();

            // 3. Ask for Receipt
            showAlert("Step 3: Receipt", "Please select your receipt screenshot in the next window.");
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Upload Receipt Screenshot");
            File receiptFile = fileChooser.showOpenDialog(mainuserboardsection.getScene().getWindow());
            if (receiptFile == null)
                return;

            // Save file logic
            File destDir = new File("user_receipts");
            if (!destDir.exists())
                destDir.mkdirs();
            String newFileName = "receipt_" + selected.getBookingId() + "_" + System.currentTimeMillis() + "_"
                    + receiptFile.getName();
            File destFile = new File(destDir, newFileName);
            java.nio.file.Files.copy(receiptFile.toPath(), destFile.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            // Update DB
            DatabaseHandler.updateBookingPayment(selected.getBookingId(), trxId, destFile.getAbsolutePath(), pMethod);

            showAlert("Success", "Payment submitted! Status pending approval.");
            loadBookingHistory();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to submit payment: " + e.getMessage());
        }
    }

    @FXML
    private void handleDeleteBooking() {
        Booking selected = viewbookinghistorytableid.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Delete Booking", "Please select a booking to delete.");
            return;
        }

        // Optional confirmation
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Booking");
        alert.setHeaderText("Are you sure you want to delete this booking?");
        alert.setContentText("Booking ID: " + selected.getBookingId());

        if (alert.showAndWait().get() == ButtonType.OK) {
            DatabaseHandler.deleteBooking(selected.getBookingId());
            showAlert("Success", "Booking deleted successfully.");
            loadBookingHistory(); // Refresh the table
        }
    }

    @FXML
    private void handleDownloadTicket() {
        Booking target = viewbookinghistorytableid.getSelectionModel().getSelectedItem();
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
            fw.write("Bus No: " + target.getBusNo() + "\n");
            fw.write("Seat: " + target.getSeatNo() + "\n");
            fw.write("Status: " + target.getTicketStatus() + "\n");
        } catch (IOException ex) {
            showAlert("Download Ticket", "Failed to save: " + ex.getMessage());
            return;
        }
        showAlert("Download Ticket", "Ticket saved to: " + out.getAbsolutePath());
    }

    @FXML
    private void handleViewBookingHistory() {
        mainuserboardsection.setVisible(false);
        viewbookinghistorysection.setVisible(true);
        loadBookingHistory();
    }

    @FXML
    private void handleCancelBooking() {
        // Implement cancel logic via DB update
        showAlert("Info", "Cancel feature requires Admin approval.");
    }

    @FXML
    private void handleSelectSeatNo() {
    }

    private void loadBusData() {
        busList = DatabaseHandler.getAllBuses();
        tableviewid.setItems(busList);
        updateDestinationComboBox();
        updateSourceComboBox();
    }

    private void loadBookingHistory() {
        bookingHistoryList.clear();
        bookingHistoryList.addAll(DatabaseHandler.getBookingsForUser(currentUser));
        viewbookinghistorytableid.setItems(bookingHistoryList);

        double total = calculateTotalUnpaid();
        if (totalAmountLabel != null) {
            totalAmountLabel.setText(String.format("Total Unpaid: $%.2f", total));
        }
    }

    private void filterBuses() {
        String source = usourcecombid.getValue();
        String destination = udestinationcombid.getValue();
        LocalDate date = udatepicid.getValue();

        ObservableList<Bus> filtered = FXCollections.observableArrayList();
        for (Bus bus : DatabaseHandler.getAllBuses()) {
            boolean match = true;
            if (source != null && !source.isEmpty() && !"All".equals(source) && !bus.getSource().equals(source))
                match = false;
            if (destination != null && !destination.isEmpty() && !"All".equals(destination)
                    && !bus.getDestination().equals(destination))
                match = false;
            if (date != null && !bus.getJourneyDate().equals(date))
                match = false;
            if (match)
                filtered.add(bus);
        }
        tableviewid.setItems(filtered);
    }

    private void updateDestinationComboBox() {
        udestinationcombid.getItems().clear();
        udestinationcombid.getItems().add("All");
        for (Bus bus : busList) {
            String dest = bus.getDestination();
            if (dest != null && !udestinationcombid.getItems().contains(dest)) {
                udestinationcombid.getItems().add(dest);
            }
        }
    }

    private void updateSourceComboBox() {
        if (usourcecombid != null) {
            usourcecombid.setItems(DatabaseHandler.getAllSources());
            usourcecombid.getSelectionModel().select("All");
        }
    }

    private void updateSeatComboBox() {
        uselectseatcbid.getItems().clear();
        if (selectedBus != null) {
            // Assume 30 seats for demo if not set
            int total = selectedBus.getTotalSeats();
            for (int i = 1; i <= total; i++) {
                String label = "Seat " + i;
                // Check if booked in DB for this SPECIFIC DATE
                if (!DatabaseHandler.isSeatBooked(selectedBus.getBusNo(), label, selectedBus.getJourneyDate())) {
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
        if (selectedBus != null && selectedBus.getJourneyDate().isBefore(LocalDate.now())) {
            showAlert("Validation Error", "This bus journey has already passed.");
            return false;
        }
        return true;
    }

    private void clearBookingFields() {
        // unametfid.clear(); // KEEP THE NAME
        uphonenotfid.clear();
        ubusnotfid.clear();
        udestinationtfid.clear();
        uselectseatcbid.setValue(null);

        // Ensure name is still there
        if (unametfid != null && currentUser != null) {
            String fullName = DatabaseHandler.getFullName(currentUser);
            unametfid.setText(fullName);
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void initialize() {
        mainuserboardsection.setVisible(true);
        viewbookinghistorysection.setVisible(false);

        // Auto-populate Name from DB
        if (unametfid != null && currentUser != null) {
            String fullName = DatabaseHandler.getFullName(currentUser);
            unametfid.setText(fullName);
        }

        // Add phone number auto-prefix and validation listener
        if (uphonenotfid != null) {
            uphonenotfid.focusedProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) { // Gained focus
                    if (uphonenotfid.getText().isEmpty()) {
                        uphonenotfid.setText("+251");
                    }
                } else { // Lost focus
                    String text = uphonenotfid.getText();
                    if (text.equals("+251")) {
                        uphonenotfid.clear();
                    }
                }
            });

            // Limit characters and ensure digits only after prefix
            uphonenotfid.textProperty().addListener((obs, oldVal, newVal) -> {
                if (!newVal.startsWith("+251")) {
                    if (newVal.length() < 4) {
                        uphonenotfid.setText("+251");
                    } else {
                        uphonenotfid.setText("+251" + newVal.replaceAll("[^0-9]", ""));
                    }
                }
                // Limit to +251 + 9 digits = 13 characters
                if (newVal.length() > 13) {
                    uphonenotfid.setText(oldVal);
                }
            });
        }

        adbusnameclnid.setCellValueFactory(cell -> cell.getValue().busNameProperty());
        adbusnoclnid.setCellValueFactory(cell -> cell.getValue().busNoProperty());
        addispacherclnid.setCellValueFactory(cell -> cell.getValue().dispatcherProperty());
        adsourceclnid.setCellValueFactory(cell -> cell.getValue().sourceProperty());
        addestinationclnid.setCellValueFactory(cell -> cell.getValue().destinationProperty());
        adjourneyclnid.setCellValueFactory(cell -> cell.getValue().journeyDateProperty());
        adjourneytimeclnid.setCellValueFactory(cell -> cell.getValue().journeyTimeProperty());
        adpriceclnid.setCellValueFactory(cell -> cell.getValue().priceProperty().asObject());
        adtotalseatclnid.setCellValueFactory(cell -> cell.getValue().totalSeatsProperty().asObject());

        vbbookingidclnid.setCellValueFactory(cell -> cell.getValue().bookingIdProperty().asObject());
        vbnameclnid.setCellValueFactory(cell -> cell.getValue().nameProperty());
        vbphonenoclnid.setCellValueFactory(cell -> cell.getValue().phoneNoProperty());
        vbbusnoclnid.setCellValueFactory(cell -> cell.getValue().busNoProperty());
        vbdestinationclnid.setCellValueFactory(cell -> cell.getValue().destinationProperty());
        vbseatnoclnid.setCellValueFactory(cell -> cell.getValue().seatNoProperty());
        if (vbstatusclnid != null) {
            vbstatusclnid.setCellValueFactory(cell -> cell.getValue().paymentStatusProperty());
        }

        viewbookinghistorytableid.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            // Optional: Handle selection changes if needed
        });

        loadBusData();

        tableviewid.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedBus = newVal;
                ubusnotfid.setText(newVal.getBusNo());
                udestinationtfid.setText(newVal.getDestination());
                updateSeatComboBox();
            }
        });

        // Modern Real-time Visual Feedback
        addValidationListener(unametfid, name -> name != null && name.trim().length() >= 2);
        addValidationListener(uphonenotfid, ValidationUtils::isValidEthiopianPhone);
    }

    private void addValidationListener(TextField field, java.util.function.Predicate<String> validator) {
        field.textProperty().addListener((obs, oldVal, newVal) -> {
            updateStyle(field, validator.test(newVal));
        });
    }

    private void updateStyle(TextField field, boolean isValid) {
        if (field.getText().isEmpty() || field.getText().equals("+251")) {
            field.setStyle("");
        } else if (isValid) {
            field.setStyle("-fx-border-color: #20dfae; -fx-border-width: 2px; -fx-border-radius: 5px;");
        } else {
            field.setStyle("-fx-border-color: #f44336; -fx-border-width: 2px; -fx-border-radius: 5px;");
        }
    }
}
