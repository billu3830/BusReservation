package application;

import java.time.LocalDate;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

// Booking Model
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
    
    public Booking(int bookingId, String name, String phoneNo, String busNo, 
                   String destination, LocalDate journeyDate, String seatNo,
                   String paymentStatus, String ticketStatus, String cancelRequest) {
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
    }
    
    // Overloaded constructor for AdminBoard
    public Booking(int bookingId, String name, String busNo, String destination, 
                   LocalDate journeyDate, String seatNo, String paymentStatus,
                   String ticketStatus, String cancelRequest) {
        this(bookingId, name, "", busNo, destination, journeyDate, seatNo, 
             paymentStatus, ticketStatus, cancelRequest);
    }
    
    // Getters and Property getters
    public int getBookingId() { return bookingId.get(); }
    public IntegerProperty bookingIdProperty() { return bookingId; }
    
    public String getName() { return name.get(); }
    public StringProperty nameProperty() { return name; }
    
    public String getPhoneNo() { return phoneNo.get(); }
    public StringProperty phoneNoProperty() { return phoneNo; }
    
    public String getBusNo() { return busNo.get(); }
    public StringProperty busNoProperty() { return busNo; }
    
    public String getDestination() { return destination.get(); }
    public StringProperty destinationProperty() { return destination; }
    
    public LocalDate getJourneyDate() { return journeyDate.get(); }
    public ObjectProperty<LocalDate> journeyDateProperty() { return journeyDate; }
    
    public String getSeatNo() { return seatNo.get(); }
    public StringProperty seatNoProperty() { return seatNo; }  // This returns StringProperty
    
    public String getPaymentStatus() { return paymentStatus.get(); }
    public StringProperty paymentStatusProperty() { return paymentStatus; }
    
    public String getTicketStatus() { return ticketStatus.get(); }
    public StringProperty ticketStatusProperty() { return ticketStatus; }
    
    public String getCancelRequest() { return cancelRequest.get(); }
    public StringProperty cancelRequestProperty() { return cancelRequest; }
}