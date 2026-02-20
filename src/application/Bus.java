package application;

import javafx.beans.property.*;
import java.time.LocalDate;

// Bus Model
public class Bus {
    private final StringProperty busName;
    private final StringProperty busNo;
    private final StringProperty dispatcher;
    private final StringProperty destination;
    private final ObjectProperty<LocalDate> journeyDate;
    private final StringProperty journeyTime;
    private final DoubleProperty price;
    private final IntegerProperty totalSeats;
    
    public Bus(String busName, String busNo, String dispatcher, String destination,
               LocalDate journeyDate, String journeyTime, double price, int totalSeats) {
        this.busName = new SimpleStringProperty(busName);
        this.busNo = new SimpleStringProperty(busNo);
        this.dispatcher = new SimpleStringProperty(dispatcher);
        this.destination = new SimpleStringProperty(destination);
        this.journeyDate = new SimpleObjectProperty<>(journeyDate);
        this.journeyTime = new SimpleStringProperty(journeyTime);
        this.price = new SimpleDoubleProperty(price);
        this.totalSeats = new SimpleIntegerProperty(totalSeats);
    }
    
    // Getters and Property getters
    public String getBusName() { return busName.get(); }
    public void setBusName(String value) { busName.set(value); }
    public StringProperty busNameProperty() { return busName; }
    
    public String getBusNo() { return busNo.get(); }
    public void setBusNo(String value) { busNo.set(value); }
    public StringProperty busNoProperty() { return busNo; }
    
    public String getDispatcher() { return dispatcher.get(); }
    public void setDispatcher(String value) { dispatcher.set(value); }
    public StringProperty dispatcherProperty() { return dispatcher; }
    
    public String getDestination() { return destination.get(); }
    public void setDestination(String value) { destination.set(value); }
    public StringProperty destinationProperty() { return destination; }
    
    public LocalDate getJourneyDate() { return journeyDate.get(); }
    public void setJourneyDate(LocalDate value) { journeyDate.set(value); }
    public ObjectProperty<LocalDate> journeyDateProperty() { return journeyDate; }
    
    public String getJourneyTime() { return journeyTime.get(); }
    public void setJourneyTime(String value) { journeyTime.set(value); }
    public StringProperty journeyTimeProperty() { return journeyTime; }
    
    public double getPrice() { return price.get(); }
    public void setPrice(double value) { price.set(value); }
    public DoubleProperty priceProperty() { return price; }
    
    public int getTotalSeats() { return totalSeats.get(); }
    public void setTotalSeats(int value) { totalSeats.set(value); }
    public IntegerProperty totalSeatsProperty() { return totalSeats; }
}

