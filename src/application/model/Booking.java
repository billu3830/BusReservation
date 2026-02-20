package application.model;

import java.time.LocalDate;
import javafx.beans.property.*;

public class Booking {
    private final IntegerProperty bookingId;
    private final StringProperty name;
    private final StringProperty phoneNo;
    private final StringProperty busNo;
    private final StringProperty destination;
    private final ObjectProperty<LocalDate> journeyDate;
    private final StringProperty seatNo;
    private final StringProperty paymentStatus;
    private final StringProperty ticketStatus;
    private final StringProperty cancelRequest;
    private final StringProperty transactionId;
    private final StringProperty receiptPath;
    private final StringProperty paymentMethod;
    private final StringProperty username;

    public Booking(int bookingId, String name, String phoneNo, String busNo,
            String destination, LocalDate journeyDate, String seatNo,
            String paymentStatus, String ticketStatus, String cancelRequest,
            String transactionId, String receiptPath, String paymentMethod) {

        this.bookingId = new SimpleIntegerProperty(bookingId);
        this.name = new SimpleStringProperty(name);
        this.phoneNo = new SimpleStringProperty(phoneNo);
        this.busNo = new SimpleStringProperty(busNo);
        this.destination = new SimpleStringProperty(destination);
        this.journeyDate = new SimpleObjectProperty<>(journeyDate);
        this.seatNo = new SimpleStringProperty(seatNo);
        this.paymentStatus = new SimpleStringProperty(paymentStatus);
        this.ticketStatus = new SimpleStringProperty(ticketStatus);
        this.cancelRequest = new SimpleStringProperty(cancelRequest);
        this.transactionId = new SimpleStringProperty(transactionId);
        this.receiptPath = new SimpleStringProperty(receiptPath);
        this.paymentMethod = new SimpleStringProperty(paymentMethod);
        this.username = new SimpleStringProperty("");
    }

    public Booking(int bookingId, String name, String phoneNo, String busNo,
            String destination, LocalDate journeyDate, String seatNo,
            String paymentStatus, String ticketStatus, String cancelRequest,
            String transactionId, String receiptPath, String paymentMethod, String username) {

        this.bookingId = new SimpleIntegerProperty(bookingId);
        this.name = new SimpleStringProperty(name);
        this.phoneNo = new SimpleStringProperty(phoneNo);
        this.busNo = new SimpleStringProperty(busNo);
        this.destination = new SimpleStringProperty(destination);
        this.journeyDate = new SimpleObjectProperty<>(journeyDate);
        this.seatNo = new SimpleStringProperty(seatNo);
        this.paymentStatus = new SimpleStringProperty(paymentStatus);
        this.ticketStatus = new SimpleStringProperty(ticketStatus);
        this.cancelRequest = new SimpleStringProperty(cancelRequest);
        this.transactionId = new SimpleStringProperty(transactionId);
        this.receiptPath = new SimpleStringProperty(receiptPath);
        this.paymentMethod = new SimpleStringProperty(paymentMethod);
        this.username = new SimpleStringProperty(username);
    }

    public Booking(int bookingId, String name, String busNo, String destination,
            LocalDate journeyDate, String seatNo, String paymentStatus,
            String ticketStatus, String cancelRequest) {
        this(bookingId, name, "", busNo, destination, journeyDate, seatNo,
                paymentStatus, ticketStatus, cancelRequest, "N/A", "N/A", "N/A");
    }

    public int getBookingId() {
        return bookingId.get();
    }

    public IntegerProperty bookingIdProperty() {
        return bookingId;
    }

    public String getName() {
        return name.get();
    }

    public StringProperty nameProperty() {
        return name;
    }

    public String getPhoneNo() {
        return phoneNo.get();
    }

    public StringProperty phoneNoProperty() {
        return phoneNo;
    }

    public String getBusNo() {
        return busNo.get();
    }

    public StringProperty busNoProperty() {
        return busNo;
    }

    public String getDestination() {
        return destination.get();
    }

    public StringProperty destinationProperty() {
        return destination;
    }

    public LocalDate getJourneyDate() {
        return journeyDate.get();
    }

    public ObjectProperty<LocalDate> journeyDateProperty() {
        return journeyDate;
    }

    public String getSeatNo() {
        return seatNo.get();
    }

    public StringProperty seatNoProperty() {
        return seatNo;
    }

    public String getPaymentStatus() {
        return paymentStatus.get();
    }

    public StringProperty paymentStatusProperty() {
        return paymentStatus;
    }

    public String getTicketStatus() {
        return ticketStatus.get();
    }

    public StringProperty ticketStatusProperty() {
        return ticketStatus;
    }

    public String getCancelRequest() {
        return cancelRequest.get();
    }

    public StringProperty cancelRequestProperty() {
        return cancelRequest;
    }

    public String getTransactionId() {
        return transactionId.get();
    }

    public void setTransactionId(String transactionId) {
        this.transactionId.set(transactionId);
    }

    public StringProperty transactionIdProperty() {
        return transactionId;
    }

    public String getReceiptPath() {
        return receiptPath.get();
    }

    public void setReceiptPath(String receiptPath) {
        this.receiptPath.set(receiptPath);
    }

    public StringProperty receiptPathProperty() {
        return receiptPath;
    }

    public String getPaymentMethod() {
        return paymentMethod.get();
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod.set(paymentMethod);
    }

    public StringProperty paymentMethodProperty() {
        return paymentMethod;
    }

    public String getUsername() {
        return username.get();
    }

    public void setUsername(String username) {
        this.username.set(username);
    }

    public StringProperty usernameProperty() {
        return username;
    }
}
