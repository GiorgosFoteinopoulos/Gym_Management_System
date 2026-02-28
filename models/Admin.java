package models;

import java.util.ArrayList;
import java.util.List;

public class Admin extends User {

    private List<Member> allMembers;
    private List<FitnessClass> allClasses;
    private List<Booking> allBookings;

    public Admin(int userId, String username, String password, List<Member> allMembers, List<FitnessClass> allClasses,
            List<Booking> allBookings) {
        super(userId, username, password);

        if (allMembers == null || allClasses == null || allBookings == null)
            throw new IllegalArgumentException("Admin data references cannot be null.");

        this.allMembers = allMembers;
        this.allClasses = allClasses;
        this.allBookings = allBookings;

    }

    public String generateReport() {
        StringBuilder sb = new StringBuilder();

        sb.append("╔══════════════════════════════════════════╗\n");
        sb.append("║         GYM MANAGEMENT REPORT            ║\n");
        sb.append("╠══════════════════════════════════════════╣\n");

        int activeMembers = 0, basic = 0, premium = 0, vip = 0;
        for (Member m : allMembers) {
            if (m.isActive())
                activeMembers++;
            switch (m.getMembershipType()) {
                case BASIC:
                    basic++;
                    break;
                case PREMIUM:
                    premium++;
                    break;
                case VIP:
                    vip++;
                    break;
            }
        }
        sb.append(String.format("  Total Members   : %d (%d active)\n",
                allMembers.size(), activeMembers));
        sb.append(String.format("  Basic / Premium / VIP : %d / %d / %d\n",
                basic, premium, vip));
        sb.append("══════════════════════════════════════════\n");

        int confirmed = 0, completed = 0, cancelled = 0;
        for (Booking b : allBookings) {
            switch (b.getStatus()) {
                case CONFIRMED:
                    confirmed++;
                    break;
                case COMPLETED:
                    completed++;
                    break;
                case CANCELLED:
                    cancelled++;
                    break;
            }
        }
        sb.append(String.format("  Total Bookings  : %d\n", allBookings.size()));
        sb.append(String.format("  Confirmed / Completed / Cancelled : %d / %d / %d\n",
                confirmed, completed, cancelled));
        sb.append("══════════════════════════════════════════\n");

        sb.append("  Classes:\n");
        for (FitnessClass fc : allClasses) {
            sb.append(String.format("    %-22s | Trainer: %-12s | Occupancy: %.0f%%\n",
                    fc.getName(),
                    fc.getTrainer().getUsername(),
                    fc.getOccupancyRate() * 100));
        }
        sb.append("══════════════════════════════════════════\n");

        sb.append("  Trainer Revenue:\n");
        double gymTotal = 0;
        List<Trainer> seen = new ArrayList<>();
        for (FitnessClass fc : allClasses) {
            Trainer t = fc.getTrainer();
            if (!seen.contains(t)) {
                seen.add(t);
                double rev = t.getRevenue();
                gymTotal += rev;
                sb.append(String.format("    %-15s -> %.2f EUR\n", t.getUsername(), rev));
            }
        }
        sb.append(String.format("  Total Gym Revenue : %.2f EUR\n", gymTotal));
        sb.append("╚══════════════════════════════════════════╝\n");

        return sb.toString();
    }

    @Override
    public String getRole() {
        return "Admin";
    }

    public List<Member> getAllMembers() {
        return allMembers;
    }

    public List<FitnessClass> getAllClasses() {
        return allClasses;
    }

    public List<Booking> getAllBookings() {
        return allBookings;
    }

}
