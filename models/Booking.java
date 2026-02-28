package models;

import java.time.LocalDate;

import enums.BookingStatus;
import exceptions.InvalidPaymentException;
import interfaces.PaymentStrategy;

public class Booking {
    private int bookingId;
    private Member member;
    private FitnessClass fitnessClass;
    private BookingStatus status;
    private LocalDate bookingDate;
    private PaymentStrategy paymentStrategy;

    public Booking(int bookingId, Member member, FitnessClass fitnessClass, PaymentStrategy paymentStrategy)
            throws InvalidPaymentException {
        if (member == null)
            throw new IllegalArgumentException("Member cannot be null.");
        if (fitnessClass == null)
            throw new IllegalArgumentException("Fitness class cannot be null.");
        if (paymentStrategy == null)
            throw new IllegalArgumentException("Payment strategy cannot be null.");

        this.bookingId = bookingId;
        this.member = member;
        this.fitnessClass = fitnessClass;
        this.paymentStrategy = paymentStrategy;
        this.bookingDate = LocalDate.now();
        this.status = BookingStatus.CONFIRMED;
    }

    public void cancel() {
        if (status != BookingStatus.CONFIRMED)
            throw new IllegalStateException(
                    "Only CONFIRMED bookings can be cancelled. Current status: " + status);

        status = BookingStatus.CANCELLED;
        fitnessClass.removeBooking(bookingId);
        System.out.printf(" Booking #%d for '%s' cancelled.%n", bookingId, fitnessClass.getName());
    }

    public void complete() {
        if (status != BookingStatus.CONFIRMED)
            throw new IllegalStateException("Only CONFIRMED bookings can be completed. Current status: " + status);

        status = BookingStatus.COMPLETED;
        System.out.printf(" Booking #%d for '%s' marked as completed. %n", bookingId, fitnessClass.getName());
    }

    public int getBookingId() {
        return bookingId;
    }

    public Member getMember() {
        return member;
    }

    public FitnessClass getFitnessClass() {
        return fitnessClass;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public PaymentStrategy getPaymentStrategy() {
        return paymentStrategy;
    }

    @Override
    public String toString() {
        return String.format("Booking #%d | %-22s | Member: %-12s | %s | Payment: %s | Date: %s",
                bookingId,
                fitnessClass.getName(),
                member.getUsername(),
                status,
                paymentStrategy.getMethodName(),
                bookingDate.toString());
    }
}
