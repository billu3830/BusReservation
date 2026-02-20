package application;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class DataStore {
    private static final ObservableList<Bus> buses = FXCollections.observableArrayList();
    private static final ObservableList<Passenger> passengers = FXCollections.observableArrayList();
    private static final ObservableList<Booking> bookings = FXCollections.observableArrayList();

    // busNo -> booked seat labels (e.g., "1A")
    private static final Map<String, Set<String>> bookedSeatsByBus = new HashMap<>();

    private DataStore() {}

    public static ObservableList<Bus> getBuses() {
        return buses;
    }

    public static ObservableList<Passenger> getPassengers() {
        return passengers;
    }

    public static ObservableList<Booking> getBookings() {
        return bookings;
    }

    public static void initSampleDataIfEmpty() {
        if (!buses.isEmpty()) return;

        buses.addAll(
            new Bus("Sky Express", "BUS001", "Dispatch1", "Addis Ababa",
                    LocalDate.now().plusDays(1), "08:00 AM", 150.0, 40),
            new Bus("Sunshine Travel", "BUS002", "Dispatch2", "Dire Dawa",
                    LocalDate.now().plusDays(2), "10:00 AM", 200.0, 35),
            new Bus("City Travel", "BUS003", "Dispatch3", "Bahir Dar",
                    LocalDate.now().plusDays(3), "07:00 AM", 120.0, 45)
        );

        passengers.addAll(
            new Passenger(1, "John Doe", "1234567890", "BUS001", "Addis Ababa", 1),
            new Passenger(2, "Jane Smith", "0987654321", "BUS002", "Dire Dawa", 5),
            new Passenger(3, "Mike Johnson", "1122334455", "BUS001", "Addis Ababa", 3)
        );

        bookings.addAll(
            new Booking(1, "John Doe", "BUS001", "Addis Ababa", LocalDate.now(), "1A", "Paid", "Confirmed", "No"),
            new Booking(2, "Jane Smith", "BUS002", "Dire Dawa", LocalDate.now().plusDays(1), "5B", "Pending", "Pending", "Yes")
        );

        // initialize booked seats map from existing bookings
        for (Booking b : bookings) {
            markSeatBooked(b.getBusNo(), b.getSeatNo());
        }
    }

    public static Bus findBusByNo(String busNo) {
        for (Bus b : buses) {
            if (b.getBusNo().equals(busNo)) return b;
        }
        return null;
    }

    public static Set<String> getBookedSeats(String busNo) {
        return bookedSeatsByBus.computeIfAbsent(busNo, k -> new HashSet<>());
    }

    public static boolean isSeatAvailable(String busNo, String seatLabel) {
        return !getBookedSeats(busNo).contains(seatLabel);
    }

    public static void markSeatBooked(String busNo, String seatLabel) {
        getBookedSeats(busNo).add(seatLabel);
    }
}
