package application;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import java.time.LocalDate;
import javafx.util.Callback;

public class AdminBoard {
    
    @FXML private AnchorPane mainadminsection;
    @FXML private AnchorPane viewpassengersection;
    @FXML private AnchorPane viewbookingsection;
    
    @FXML private TextField busntfid;
    @FXML private TextField busnotfid;
    @FXML private TextField dispachertfid;
    @FXML private TextField destinationtfid;
    @FXML private DatePicker journeydatepicid;
    @FXML private TextField journeytitfid;
    @FXML private TextField pricetfid;
    @FXML private TextField totalseattfid;
    
    @FXML private TableView<Bus> adtableviewid;
    @FXML private TableColumn<Bus, String> adbusnameclnid;
    @FXML private TableColumn<Bus, String> adbusnoclnid;
    @FXML private TableColumn<Bus, String> addispacherclnid;
    @FXML private TableColumn<Bus, String> addestinationclnid;
    @FXML private TableColumn<Bus, LocalDate> adjourneyclnid;
    @FXML private TableColumn<Bus, String> adjourneytimeclnid;
    @FXML private TableColumn<Bus, Double> adpriceclnid;
    @FXML private TableColumn<Bus, Integer> adtotalseatclnid;
    
    @FXML private TableView<Passenger> viewpassengertableid;
    @FXML private TableColumn<Passenger, Integer> passengeridclnid;
    @FXML private TableColumn<Passenger, String> nameclnid;
    @FXML private TableColumn<Passenger, String> phonenoclnid;
    @FXML private TableColumn<Passenger, String> busnoclnid;
    @FXML private TableColumn<Passenger, String> destinationclnid;
    @FXML private TableColumn<Passenger, Integer> seatnoclnid;
    
    @FXML private TableView<Booking> viewbookingtableid;
    @FXML private TableColumn<Booking, Integer> vbbookingidclnid;
    @FXML private TableColumn<Booking, String> vbnameclnid;
    @FXML private TableColumn<Booking, String> vbbusnoclnid;
    @FXML private TableColumn<Booking, String> vbdestinationclnid;
    @FXML private TableColumn<Booking, LocalDate> vbjourneydateclnid;
    @FXML private TableColumn<Booking, String> vbseatnoclnid;
    @FXML private TableColumn<Booking, String> vbpaymentstatusclnid;
    @FXML private TableColumn<Booking, String> vbticketstatusclnid;
    @FXML private TableColumn<Booking, String> vbcancelrequastclnid;
    @FXML private TableColumn<Booking, String> vbactionsclnid;
    @FXML private ComboBox<String> busnocombid;
    @FXML private ComboBox<String> destinationcombid;
    @FXML private DatePicker datepickerserchid;
    
    private final ObservableList<Bus> busList = DataStore.getBuses();
    private final ObservableList<Passenger> passengerList = DataStore.getPassengers();
    private final ObservableList<Booking> bookingList = DataStore.getBookings();
    
    @FXML
    private void handleViewPassenger() {
        mainadminsection.setVisible(false);
        viewpassengersection.setVisible(true);
        loadPassengerData();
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
                destinationtfid.getText(),
                journeydatepicid.getValue(),
                journeytitfid.getText(),
                Double.parseDouble(pricetfid.getText()),
                Integer.parseInt(totalseattfid.getText())
            );
            busList.add(bus);
            adtableviewid.setItems(busList);
            clearFields();
            showAlert("Success", "Bus added successfully!");
        }
    }
    
    @FXML
    private void handleUpdate() {
        Bus selectedBus = adtableviewid.getSelectionModel().getSelectedItem();
        if (selectedBus != null && validateBusFields()) {
            selectedBus.setBusName(busntfid.getText());
            selectedBus.setBusNo(busnotfid.getText());
            selectedBus.setDispatcher(dispachertfid.getText());
            selectedBus.setDestination(destinationtfid.getText());
            selectedBus.setJourneyDate(journeydatepicid.getValue());
            selectedBus.setJourneyTime(journeytitfid.getText());
            selectedBus.setPrice(Double.parseDouble(pricetfid.getText()));
            selectedBus.setTotalSeats(Integer.parseInt(totalseattfid.getText()));
            
            adtableviewid.refresh();
            clearFields();
            showAlert("Success", "Bus updated successfully!");
        } else {
            showAlert("Warning", "Please select a bus to update.");
        }
    }
    
    @FXML
    private void handleDesplay() {
        adtableviewid.setItems(busList);
    }
    
    @FXML
    private void handleDelete() {
        Bus selectedBus = adtableviewid.getSelectionModel().getSelectedItem();
        if (selectedBus != null) {
            busList.remove(selectedBus);
            showAlert("Success", "Bus deleted successfully!");
        } else {
            showAlert("Warning", "Please select a bus to delete.");
        }
    }
    
    @FXML
    private void handleAboutUs() {
        showAlert("About Us", "Bus Management System\nVersion 1.0");
    }
    
    @FXML
    private void handleContact() {
        showAlert("Contact", "Email: admin@bus.com\nPhone: +251-xxx-xxx-xxx");
    }
    
    @FXML
    private void handleSearch() {
        // Implement search logic based on selected filters
        String busNo = busnocombid.getValue();
        String destination = destinationcombid.getValue();
        LocalDate date = datepickerserchid.getValue();
        
        // Filter passenger list based on criteria
        ObservableList<Passenger> filteredList = FXCollections.observableArrayList();
        
        for (Passenger passenger : passengerList) {
            boolean match = true;
            
            if (busNo != null && !busNo.isEmpty() && !passenger.getBusNo().equals(busNo)) {
                match = false;
            }
            if (destination != null && !destination.isEmpty() && !passenger.getDestination().equals(destination)) {
                match = false;
            }
            // Add date filtering if needed
            
            if (match) {
                filteredList.add(passenger);
            }
        }
        
        viewpassengertableid.setItems(filteredList);
    }
    
    @FXML
    private void handleRefresh() {
        loadPassengerData();
        busnocombid.setValue(null);
        destinationcombid.setValue(null);
        datepickerserchid.setValue(null);
    }
    
    @FXML
    private void handleBusNomberSearch() {
        // Auto-search when bus number is selected
        handleSearch();
    }
    
    @FXML
    private void handleDestinationSearch() {
        // Auto-search when destination is selected
        handleSearch();
    }
    
    @FXML
    private void handleDatePickerSearch() {
        // Auto-search when date is selected
        handleSearch();
    }
    
    private void loadPassengerData() {
        viewpassengertableid.setItems(passengerList);
        
        // Update combo boxes
        busnocombid.getItems().clear();
        destinationcombid.getItems().clear();
        
        for (Passenger p : passengerList) {
            if (!busnocombid.getItems().contains(p.getBusNo())) {
                busnocombid.getItems().add(p.getBusNo());
            }
            if (!destinationcombid.getItems().contains(p.getDestination())) {
                destinationcombid.getItems().add(p.getDestination());
            }
        }
    }
    
    private void loadBookingData() {
        viewbookingtableid.setItems(bookingList);
    }
    
    private boolean validateBusFields() {
        if (busntfid.getText().isEmpty() || busnotfid.getText().isEmpty() ||
            dispachertfid.getText().isEmpty() || destinationtfid.getText().isEmpty() ||
            journeydatepicid.getValue() == null || journeytitfid.getText().isEmpty() ||
            pricetfid.getText().isEmpty() || totalseattfid.getText().isEmpty()) {
            
            showAlert("Validation Error", "Please fill all fields.");
            return false;
        }
        
        try {
            Double.parseDouble(pricetfid.getText());
            Integer.parseInt(totalseattfid.getText());
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Price and Total Seats must be numbers.");
            return false;
        }
        
        return true;
    }
    
    private void clearFields() {
        busntfid.clear();
        busnotfid.clear();
        dispachertfid.clear();
        destinationtfid.clear();
        journeydatepicid.setValue(null);
        journeytitfid.clear();
        pricetfid.clear();
        totalseattfid.clear();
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
        mainadminsection.setVisible(true);
        viewpassengersection.setVisible(false);
        viewbookingsection.setVisible(false);
        
        // Bind table columns to Bus properties
        adbusnameclnid.setCellValueFactory(cellData -> cellData.getValue().busNameProperty());
        adbusnoclnid.setCellValueFactory(cellData -> cellData.getValue().busNoProperty());
        addispacherclnid.setCellValueFactory(cellData -> cellData.getValue().dispatcherProperty());
        addestinationclnid.setCellValueFactory(cellData -> cellData.getValue().destinationProperty());
        adjourneyclnid.setCellValueFactory(cellData -> cellData.getValue().journeyDateProperty());
        adjourneytimeclnid.setCellValueFactory(cellData -> cellData.getValue().journeyTimeProperty());
        adpriceclnid.setCellValueFactory(cellData -> cellData.getValue().priceProperty().asObject());
        adtotalseatclnid.setCellValueFactory(cellData -> cellData.getValue().totalSeatsProperty().asObject());
        
        // Bind passenger table columns
        passengeridclnid.setCellValueFactory(cellData -> cellData.getValue().passengerIdProperty().asObject());
        nameclnid.setCellValueFactory(cellData -> cellData.getValue().nameProperty());
        phonenoclnid.setCellValueFactory(cellData -> cellData.getValue().phoneNoProperty());
        busnoclnid.setCellValueFactory(cellData -> cellData.getValue().busNoProperty());
        destinationclnid.setCellValueFactory(cellData -> cellData.getValue().destinationProperty());
        seatnoclnid.setCellValueFactory(cellData -> cellData.getValue().seatNoProperty().asObject());
        
        adtableviewid.setItems(busList);
        
        // Bind booking table columns
        vbbookingidclnid.setCellValueFactory(cellData -> cellData.getValue().bookingIdProperty().asObject());
        vbnameclnid.setCellValueFactory(cellData -> cellData.getValue().nameProperty());
        vbbusnoclnid.setCellValueFactory(cellData -> cellData.getValue().busNoProperty());
        vbdestinationclnid.setCellValueFactory(cellData -> cellData.getValue().destinationProperty());
        vbjourneydateclnid.setCellValueFactory(cellData -> cellData.getValue().journeyDateProperty());
        vbseatnoclnid.setCellValueFactory(cellData -> cellData.getValue().seatNoProperty());
        vbpaymentstatusclnid.setCellValueFactory(cellData -> cellData.getValue().paymentStatusProperty());
        vbticketstatusclnid.setCellValueFactory(cellData -> cellData.getValue().ticketStatusProperty());
        vbcancelrequastclnid.setCellValueFactory(cellData -> cellData.getValue().cancelRequestProperty());
        viewbookingtableid.setItems(bookingList);

        vbactionsclnid.setCellFactory(createBookingActionsCellFactory());

        // Add listener to populate fields when bus is selected
        adtableviewid.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                if (newValue != null) {
                    populateFields(newValue);
                }
            }
        );
    }

    private Callback<TableColumn<Booking, String>, TableCell<Booking, String>> createBookingActionsCellFactory() {
        return col -> new TableCell<Booking, String>() {
            private final Button markPaid = new Button("Mark Paid");
            private final Button cancel = new Button("Cancel");
            {
                markPaid.setOnAction(e -> {
                    Booking b = getTableView().getItems().get(getIndex());
                    b.paymentStatusProperty().set("Paid");
                    b.ticketStatusProperty().set("Confirmed");
                });
                cancel.setOnAction(e -> {
                    Booking b = getTableView().getItems().get(getIndex());
                    b.cancelRequestProperty().set("Yes");
                    b.ticketStatusProperty().set("Cancelled");
                });
            }
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox box = new HBox(6, markPaid, cancel);
                    setGraphic(box);
                }
            }
        };
    }

    private void populateFields(Bus bus) {
        busntfid.setText(bus.getBusName());
        busnotfid.setText(bus.getBusNo());
        dispachertfid.setText(bus.getDispatcher());
        destinationtfid.setText(bus.getDestination());
        journeydatepicid.setValue(bus.getJourneyDate());
        journeytitfid.setText(bus.getJourneyTime());
        pricetfid.setText(String.valueOf(bus.getPrice()));
        totalseattfid.setText(String.valueOf(bus.getTotalSeats()));
    }
}
