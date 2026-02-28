package models;

import java.util.ArrayList;
import java.util.List;

import enums.MembershipType;
import exceptions.BookingNotFoundException;
import exceptions.ClassFullException;
import exceptions.InactiveMembershipException;
import exceptions.InvalidLoginException;
import exceptions.InvalidPaymentException;
import interfaces.MembershipPricingStrategy;
import interfaces.PaymentStrategy;

public class GymSystem {
    private List<User> users;
    private List<Member> members;
    private List<FitnessClass> classes;
    private List<Booking> bookings;
    private List<Membership> memberships;

    private int nextUserId;
    private int nextClassId;
    private int nextBookingId;
    private int nextMembershipId;

    private static final double BASE_MONTHLY_RATE = 50.00;

    public GymSystem() {
        users = new ArrayList<>();
        members = new ArrayList<>();
        classes = new ArrayList<>();
        bookings = new ArrayList<>();
        memberships = new ArrayList<>();
        nextUserId = 1;
        nextClassId = 1;
        nextBookingId = 1;
        nextMembershipId = 1;
        loadSampleData();
    }

    private void loadSampleData() {
        Trainer yoga = registerTrainer("yoga_anna", "pass123", "Yoga");
        Trainer hiit = registerTrainer("hiit_nick", "pass456", "HIIT");
        Trainer pilates = registerTrainer("pilates_john", "pass789", "Pilates");

        Admin admin = new Admin(nextUserId++, "admin", "admin123", members, classes, bookings);
        users.add(admin);

        try {
            Member george = registerMember("george", "pass111", "George Foteinopoulos", MembershipType.PREMIUM);
            Member nick = registerMember("nick", "pass222", "Nick Nikolaou", MembershipType.BASIC);
            Member joseph = registerMember("joseph", "pass333", "Joseph Gerrard", MembershipType.VIP);

            createMembership(george, MembershipType.PREMIUM, 1, new MonthlyPricing(), new CashPayment());
            createMembership(nick, MembershipType.BASIC, 1, new MonthlyPricing(), new CashPayment());
            createMembership(joseph, MembershipType.VIP, 12, new AnnualPricing(0.10), new CashPayment());

            FitnessClass morningYoga = createClass("Morning Yoga", yoga, "Monday 08:00-09:00", 15, 12.00, "Yoga");
            FitnessClass hiitBurn = createClass("HIIT Burn", hiit, "Wednesday 18:00-19:00", 10, 15.00, "HIIT");
            FitnessClass coreFlow = createClass("Core & Flow", pilates, "Friday 10:00-11:00", 12, 13.00, "Pilates");
            FitnessClass eveningYoga = createClass("Evening Yoga", yoga, "Thursday 19:00-20:00", 15, 12.00, "Yoga");

            bookClass(george, morningYoga, new CashPayment());
            bookClass(nick, hiitBurn, new CashPayment());
            bookClass(nick, eveningYoga, new CashPayment());
            bookClass(joseph, morningYoga, new CashPayment());
            bookClass(joseph, coreFlow, new CashPayment());

        } catch (InvalidPaymentException | ClassFullException | InactiveMembershipException e) {
            System.out.println("Sample data error: " + e.getMessage());
        }
    }

    public User login(String username, String password) throws InvalidLoginException {
        for (User u : users) {
            if (u.login(username, password))
                return u;
        }
        throw new InvalidLoginException("Invalid username or password.");
    }

    public Member registerMember(String username, String password, String fullname, MembershipType type) {
        Member member = new Member(nextUserId++, username, password, fullname, type);
        member.setActive(false);
        users.add(member);
        members.add(member);
        return member;
    }

    public Trainer registerTrainer(String username, String password, String specialisation) {
        Trainer trainer = new Trainer(nextUserId++, username, password, specialisation);
        users.add(trainer);
        return trainer;
    }

    public Membership createMembership(Member member, MembershipType type, int durationMonths,
            MembershipPricingStrategy pricing, PaymentStrategy payment) throws InvalidPaymentException {
        Membership membership = new Membership(nextMembershipId++, member, type, durationMonths, BASE_MONTHLY_RATE,
                pricing, payment);
        memberships.add(membership);
        return membership;
    }

    public FitnessClass createClass(String name, Trainer trainer, String schedule, int capacity, double pricePerSession,
            String classType) {
        FitnessClass fc = new FitnessClass(nextClassId++, name, trainer, schedule, capacity, pricePerSession,
                classType);
        classes.add(fc);
        trainer.addClass(fc);
        return fc;
    }

    public Booking bookClass(Member member, FitnessClass fitnessClass, PaymentStrategy payment)
            throws ClassFullException, InactiveMembershipException, InvalidPaymentException {
        if (!member.isActive())
            throw new InactiveMembershipException(member.getUsername() + " does not have an active membership.");

        if (fitnessClass.isFull())
            throw new ClassFullException(
                    "'" + fitnessClass.getName() + "' is fully booked.");

        Booking booking = new Booking(nextBookingId++, member, fitnessClass, payment);
        fitnessClass.addBooking(booking);
        member.addBooking(booking);
        bookings.add(booking);
        return booking;
    }

    public void cancelBooking(Member member, int bookingId)
            throws BookingNotFoundException {
        for (Booking b : member.getBookings()) {
            if (b.getBookingId() == bookingId) {
                b.cancel();
                return;
            }
        }
        throw new BookingNotFoundException("Booking #" + bookingId + " not found for member " + member.getUsername());
    }

    public void completeBooking(int bookingId)
            throws BookingNotFoundException {
        for (Booking b : bookings) {
            if (b.getBookingId() == bookingId) {
                b.complete();
                return;
            }
        }
        throw new BookingNotFoundException("Booking #" + bookingId + " not found.");
    }

    public FitnessClass findClassById(int classId) {
        for (FitnessClass fc : classes) {
            if (fc.getClassId() == classId)
                return fc;
        }

        return null;
    }

    public Membership findMembershipByMember(Member member) {
        for (Membership m : memberships) {
            if (m.getMember().equals(member) && m.isActive())
                return m;
        }
        return null;
    }

    public List<User> getUsers() {
        return users;
    }

    public List<Member> getMembers() {
        return members;
    }

    public List<FitnessClass> getClasses() {
        return classes;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    public List<Membership> getMemberships() {
        return memberships;
    }

    public double getBaseMonthlyRate() {
        return BASE_MONTHLY_RATE;
    }
}
