package models;

import java.util.ArrayList;
import java.util.List;

import enums.BookingStatus;

public class Trainer extends User {

    private String specialisation;
    private List<FitnessClass> classes;

    public Trainer(int userId, String username, String password, String specialisation) {
        super(userId, username, password);

        if (specialisation == null || specialisation.isBlank())
            throw new IllegalArgumentException("Specialisation cannot be empty.");

        this.specialisation = specialisation.trim();
        this.classes = new ArrayList<>();
    }

    public void addClass(FitnessClass fitnessClass) {
        if (fitnessClass == null)
            throw new IllegalArgumentException("Fitness class cannot be null.");

        classes.add(fitnessClass);
    }

    public boolean removeClass(int classId) {
        return classes.removeIf(fc -> fc.getClassId() == classId);
    }

    public double getRevenue() {
        double total = 0;
        for (FitnessClass fc : classes) {
            for (Booking b : fc.getBookings()) {
                if (b.getStatus() == BookingStatus.COMPLETED) {
                    total += fc.getPricePerSession();
                }
            }
        }
        return total;
    }

    @Override
    public String getRole() {
        return "Trainer";
    }

    public String getSpecialisation() {
        return specialisation;
    }

    public List<FitnessClass> getClasses() {
        return classes;
    }

    @Override
    public String toString() {
        return super.toString()
                + String.format(" | Specialisation: %-12s | Classes: %d", specialisation, classes.size());
    }
}
