package models;

import java.util.ArrayList;
import java.util.List;

import enums.BookingStatus;
import enums.MembershipType;

public class Member extends User {

    private String fullName;
    private MembershipType membershipType;
    private List<Booking> bookings;
    private boolean isActive;

    public Member(int userId, String username, String password, String fullName, MembershipType membershipType) {
        super(userId, username, password);

        if (fullName == null || fullName.isBlank())
            throw new IllegalArgumentException("Full name cannot be empty.");
        if (membershipType == null)
            throw new IllegalArgumentException("Membership type cannot be null.");

        this.fullName = fullName.trim();
        this.membershipType = membershipType;
        this.bookings = new ArrayList<>();
        this.isActive = true;
    }

    public void addBooking(Booking booking) {
        if (booking == null)
            throw new IllegalArgumentException("Booking cannot be null.");
        bookings.add(booking);
    }

    public List<Booking> getActiveBookings() {
        List<Booking> active = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getStatus() == BookingStatus.CONFIRMED)
                active.add(b);
        }
        return active;
    }

    @Override
    public String getRole() {
        return "Member";
    }

    public String getFullName() {
        return fullName;
    }

    public MembershipType getMembershipType() {
        return membershipType;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    public void setMembershipType(MembershipType type) {
        this.membershipType = type;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(
                " | Name: %-20s | Tier: %-8s | Status: %s | Bookings: %d",
                fullName, membershipType, isActive ? "Active" : "Inactive", bookings.size());
    }
}
