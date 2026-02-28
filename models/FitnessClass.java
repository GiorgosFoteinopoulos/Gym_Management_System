package models;

import java.util.ArrayList;
import java.util.List;

import enums.BookingStatus;
import exceptions.ClassFullException;

public class FitnessClass {
    private int classId;
    private String name;
    private Trainer trainer;
    private String schedule;
    private int capacity;
    private double pricePerSession;
    private String classType;
    private List<Booking> bookings;

    public FitnessClass(int classId, String name, Trainer trainer, String schedule, int capacity,
            double pricePerSession, String classType) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Class name cannot be empty.");
        if (trainer == null)
            throw new IllegalArgumentException("Trainer cannot be null.");
        if (schedule == null || schedule.isBlank())
            throw new IllegalArgumentException("Schedule cannot be empty.");
        if (capacity <= 0)
            throw new IllegalArgumentException("Capacity must be greater than 0.");
        if (pricePerSession < 0)
            throw new IllegalArgumentException("Price pers session cannot be negative.");

        this.classId = classId;
        this.name = name.trim();
        this.trainer = trainer;
        this.schedule = schedule.trim();
        this.capacity = capacity;
        this.pricePerSession = pricePerSession;
        this.classType = classType;
        this.bookings = new ArrayList<>();
    }

    public void addBooking(Booking booking) throws ClassFullException {
        if (isFull())
            throw new ClassFullException(
                    String.format("'%s' is full. Capacity: %d %d", name, getConfirmedCount(), capacity));
        bookings.add(booking);
    }

    public boolean removeBooking(int bookingId) {
        return bookings.removeIf(b -> b.getBookingId() == bookingId);
    }

    public boolean isFull() {
        return getConfirmedCount() >= capacity;
    }

    public int getConfirmedCount() {
        int count = 0;
        for (Booking b : bookings) {
            if (b.getStatus() == BookingStatus.CONFIRMED ||
                    b.getStatus() == BookingStatus.COMPLETED)
                count++;
        }
        return count;
    }

    public double getOccupancyRate() {
        return (double) getConfirmedCount() / capacity;
    }

    public int getClassId() {
        return classId;
    }

    public String getName() {
        return name;
    }

    public Trainer getTrainer() {
        return trainer;
    }

    public String getSchedule() {
        return schedule;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getPricePerSession() {
        return pricePerSession;
    }

    public String getClassType() {
        return classType;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    @Override
    public String toString() {
        return String.format("#%d %-22s | %-8s  |Trainer: %-12s  | %s | %.2f EUR  | %d/%d spots", classId, name,
                classType, trainer.getUsername(), schedule, pricePerSession, getConfirmedCount(), capacity);
    }
}
