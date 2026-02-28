package models;

import java.util.List;
import java.util.Scanner;

import exceptions.BookingNotFoundException;
import exceptions.ClassFullException;
import exceptions.InactiveMembershipException;
import exceptions.InvalidLoginException;
import exceptions.InvalidPaymentException;
import interfaces.MembershipPricingStrategy;
import interfaces.PaymentStrategy;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final GymSystem gym = new GymSystem();

    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║      Welcome to FitLife Gym          ║");
        System.out.println("╚══════════════════════════════════════╝");

        boolean running = true;

        while (running) {
            User user = promptLogin();
            if (user == null) {
                running = false;
            } else if (user instanceof Member) {
                showMemberMenu((Member) user);
            } else if (user instanceof Trainer) {
                showTrainerMenu((Trainer) user);
            } else if (user instanceof Admin) {
                showAdminMenu((Admin) user);
            }
        }
        System.out.println("\nThank you for visiting FitLife Gym. Goodybye!");
        scanner.close();
    }

    private static User promptLogin() {
        System.out.println("\n-----------------------------------------------");
        System.out.println(" 1. Login");
        System.out.println(" 0. Exit");
        System.out.print(" Choice: ");
        if (scanner.nextLine().trim().equals("0"))
            return null;

        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print(" Password: ");
        String password = scanner.nextLine().trim();

        try {
            User user = gym.login(username, password);
            System.out.println(" Welcome, " + user.getUsername() + "! (" + user.getRole() + ")");
            return user;
        } catch (InvalidLoginException e) {
            System.out.println(" x " + e.getMessage());
            return promptLogin();
        }
    }

    private static void showMemberMenu(Member member) {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println("\n=============== MEMBER MENU ====================");
            System.out.println(" 1. View available classes");
            System.out.println(" 2. Book a class");
            System.out.println(" 3. View my bookings");
            System.out.println(" 4. Cancel a booking");
            System.out.println(" 5. View my membership");
            System.out.println(" 6. Renew membership");
            System.out.println(" 0. Logout");
            System.out.print(" Choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    viewClasses();
                    break;
                case "2":
                    bookClass(member);
                    break;
                case "3":
                    viewMyBookings(member);
                    break;
                case "4":
                    cancelBooking(member);
                    break;
                case "5":
                    viewMembership(member);
                    break;
                case "6":
                    renewMembership(member);
                    break;
                case "0":
                    inMenu = false;
                default:
                    System.out.println(" Invalid option.");
            }
        }
    }

    private static void showTrainerMenu(Trainer trainer) {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println("\n================ TRAINER MENU ==================");
            System.out.println(" 1. View my classes");
            System.out.println(" 2. View my revenue");
            System.out.println(" 0. Logout");
            System.out.print(" Choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    viewTrainerClasses(trainer);
                    break;
                case "2":
                    viewTrainerRevenue(trainer);
                    break;
                case "0":
                    inMenu = false;
                default:
                    System.out.println(" Invalid option.");
            }
        }
    }

    private static void showAdminMenu(Admin admin) {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println("\n============ ADMIN MENU =================");
            System.out.println(" 1. View all members");
            System.out.println(" 2. View all classes");
            System.out.println(" 3. View all bookings");
            System.out.println(" 4. Mark booking as completed");
            System.out.println(" 5. Generate gym report");
            System.out.println(" 0. Logout");
            System.out.print(" Choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    viewAllMembers();
                    break;
                case "2":
                    viewClasses();
                    break;
                case "3":
                    viewAllBookings();
                    break;
                case "4":
                    completeBooking();
                    break;
                case "5":
                    System.out.println(admin.generateReport());
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println(" Invalid option.");
            }
        }
    }

    private static void viewClasses() {
        List<FitnessClass> classes = gym.getClasses();
        System.out.println("\n --- Available Classes ---------------");
        if (classes.isEmpty()) {
            System.out.println(" No classes available.");
            return;
        }
        for (FitnessClass fc : classes)
            System.out.println("  . " + fc);
    }

    private static void bookClass(Member member) {
        viewClasses();
        System.out.print("\n Enter Class ID to book: ");

        try {
            int classId = Integer.parseInt(scanner.nextLine().trim());
            FitnessClass fc = gym.findClassById(classId);
            if (fc == null) {
                System.out.println(" x Class not found.");
                return;
            }

            PaymentStrategy payment = choosePayment();
            if (payment == null)
                return;

            Booking booking = gym.bookClass(member, fc, payment);
            System.out.println(" Booking confirmed: " + booking);

        } catch (ClassFullException | InactiveMembershipException | InvalidPaymentException e) {
            System.out.println(" x " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println(" x Invalid input.");
        }
    }

    private static void viewMyBookings(Member member) {
        System.out.println("\n --- Your Bookings -------------------");
        List<Booking> bookings = member.getBookings();
        if (bookings.isEmpty()) {
            System.out.println(" No bookings yet.");
            return;
        }
        for (Booking b : bookings)
            System.out.println("  . " + b);
    }

    private static void cancelBooking(Member member) {
        viewMyBookings(member);
        System.out.print("\n  Enter Booking ID to cancel: ");
        try {
            int bookingId = Integer.parseInt(scanner.nextLine().trim());
            gym.cancelBooking(member, bookingId);
        } catch (BookingNotFoundException | IllegalStateException e) {
            System.out.println("  x " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("  x Invalid input.");
        }
    }

    private static void viewMembership(Member member) {
        System.out.println("\n ---- Your Membership ---------------------");
        Membership m = gym.findMembershipByMember(member);
        if (m == null) {
            System.out.println(" No active membership found");
            System.out.println(" Account status: " + (member.isActive() ? " Active" : "Inactive"));
        } else {
            System.out.println(" " + m);
        }
    }

    private static void renewMembership(Member member) {
        viewMembership(member);
        Membership current = gym.findMembershipByMember(member);

        System.out.println("\n Months to renew: ");
        try {
            int months = Integer.parseInt(scanner.nextLine().trim());

            System.out.println("\n Pricing plan:");
            System.out.println(" 1. Monthly");
            System.out.println(" 2. Annual (10% discount)");
            System.out.print(" Choice: ");
            MembershipPricingStrategy pricing;

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "2":
                    pricing = new AnnualPricing(0.10);
                    break;
                default:
                    pricing = new MonthlyPricing();
                    break;
            }

            PaymentStrategy payment = choosePayment();
            if (payment == null)
                return;

            if (current != null) {
                current.renew(months, gym.getBaseMonthlyRate());
            } else {
                gym.createMembership(member, member.getMembershipType(), months, pricing, payment);
            }
            System.out.println(" Membership updated successfully.");
        } catch (InvalidPaymentException e) {
            System.out.println(" x " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println(" x Invalid input.");
        }
    }

    private static void viewTrainerClasses(Trainer trainer) {
        System.out.println("\n --- Your Classes ----------------------");
        List<FitnessClass> classes = trainer.getClasses();
        if (classes.isEmpty()) {
            System.out.println(" No classes assigned.");
            return;
        }
        for (FitnessClass fc : classes)
            System.out.println("  . " + fc);
    }

    private static void viewTrainerRevenue(Trainer trainer) {
        System.out.printf("%n Total revenue from completed sessions: %.2f EUR%n", trainer.getRevenue());
    }

    private static void viewAllMembers() {
        System.out.println("\n --- All Members ---------------------");
        List<Member> members = gym.getMembers();
        if (members.isEmpty()) {
            System.out.println(" No members registered.");
            return;
        }
        for (Member m : members)
            System.out.println("  . " + m);
    }

    private static void viewAllBookings() {
        System.out.println("\n --- All Bookings ------------------");
        List<Booking> bookings = gym.getBookings();
        if (bookings.isEmpty()) {
            System.out.println(" No bookings in the system. Sorry.");
            return;
        }
        for (Booking b : bookings)
            System.out.println("  . " + b);
    }

    private static void completeBooking() {
        viewAllBookings();
        System.out.print("\n Enter Booking ID to mark as completed: ");
        try {
            int bookingId = Integer.parseInt(scanner.nextLine().trim());
            gym.completeBooking(bookingId);
        } catch (BookingNotFoundException | IllegalStateException e) {
            System.out.println(" x " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println(" x Invalid input.");
        }
    }

    private static PaymentStrategy choosePayment() {
        System.out.println("\n Payment method:");
        System.out.println(" 1. Cash");
        System.out.println(" 2. Card");
        System.out.print(" Choice: ");

        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                return new CashPayment();
            case "2":
                System.out.print(" Card number (16 digits): ");
                String cardNum = scanner.nextLine().trim();
                try {
                    return new CardPayment(cardNum);
                } catch (IllegalArgumentException e) {
                    System.out.println(" x " + e.getMessage());
                    return null;
                }
            default:
                System.out.println(" x Invalid payment choice.");
                return null;
        }
    }

}