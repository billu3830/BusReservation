package application.model;

import javafx.beans.property.*;

public class Passenger {
    private final IntegerProperty passengerId;
    private final StringProperty name;
    private final StringProperty phoneNo;
    private final StringProperty busNo;
    private final StringProperty destination;
    private final IntegerProperty seatNo;

    public Passenger(int passengerId, String name, String phoneNo,
            String busNo, String destination, int seatNo) {
        this.passengerId = new SimpleIntegerProperty(passengerId);
        this.name = new SimpleStringProperty(name);
        this.phoneNo = new SimpleStringProperty(phoneNo);
        this.busNo = new SimpleStringProperty(busNo);
        this.destination = new SimpleStringProperty(destination);
        this.seatNo = new SimpleIntegerProperty(seatNo);
    }

    public int getPassengerId() {
        return passengerId.get();
    }

    public IntegerProperty passengerIdProperty() {
        return passengerId;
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

    public int getSeatNo() {
        return seatNo.get();
    }

    public IntegerProperty seatNoProperty() {
        return seatNo;
    }
}
