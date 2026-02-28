package models;

import java.time.LocalDate;

import enums.MembershipType;
import exceptions.InvalidPaymentException;
import interfaces.MembershipPricingStrategy;
import interfaces.PaymentStrategy;

public class Membership {
    private int membershipId;
    private Member member;
    private MembershipType type;
    private LocalDate startDate;
    private LocalDate endDate;
    private MembershipPricingStrategy pricingStrategy;
    private PaymentStrategy paymentStrategy;

    public Membership(int membershipId, Member member, MembershipType type, int durationMonths, double baseMonthlyRate,
            MembershipPricingStrategy pricingStrategy, PaymentStrategy paymentStrategy) throws InvalidPaymentException {

        if (member == null)
            throw new IllegalArgumentException("Member cannot be null.");
        if (type == null)
            throw new IllegalArgumentException("Membership type cannot be null.");
        if (durationMonths <= 0)
            throw new IllegalArgumentException("Duration must be at least 1 month.");
        if (pricingStrategy == null)
            throw new IllegalArgumentException("Pricing strategy cannot be null.");
        if (paymentStrategy == null)
            throw new IllegalArgumentException("Payment strategy cannot be null.");

        this.membershipId = membershipId;
        this.member = member;
        this.type = type;
        this.startDate = LocalDate.now();
        this.endDate = startDate.plusMonths(durationMonths);
        this.pricingStrategy = pricingStrategy;
        this.paymentStrategy = paymentStrategy;

        double price = getFinalPrice(baseMonthlyRate);
        System.out.printf(" Membership created %s plan for %s | Price: %.2f EUR | Expires: %s%n",
                pricingStrategy.getStrategyName(), member.getUsername(), price, endDate);
        paymentStrategy.pay(price);

        member.setActive(true);
        member.setMembershipType(type);
    }

    public boolean isActive() {
        LocalDate today = LocalDate.now();
        return !today.isBefore(startDate) && !today.isAfter(endDate);
    }

    public void renew(int months, double baseMonthlyRate) throws InvalidPaymentException {
        if (months <= 0)
            throw new IllegalArgumentException("Renewal duration must be at least 1 month.");
        double price = pricingStrategy.calculatePrice(baseMonthlyRate, type) * months;
        paymentStrategy.pay(price);
        endDate = endDate.plusMonths(months);
        member.setActive(true);

        System.out.printf(" Membership renewed for %d month(s). New expiry : %s%n", months, endDate);
    }

    public double getFinalPrice(double baseMonthlyRate) {
        return pricingStrategy.calculatePrice(baseMonthlyRate, type);
    }

    public int getMembershipId() {
        return membershipId;
    }

    public Member getMember() {
        return member;
    }

    public MembershipType getType() {
        return type;
    }

    public LocalDate getStarDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public MembershipPricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }

    public PaymentStrategy getPaymentStrategy() {
        return paymentStrategy;
    }

    @Override
    public String toString() {
        return String.format(
                "Membership #%d | Member: %-12s | Tier: %-8s | Plan: %-20s | %s to %s | %s",
                membershipId,
                member.getUsername(),
                type,
                pricingStrategy.getStrategyName(),
                startDate,
                endDate,
                isActive() ? "ACTIVE" : "EXPIRED");
    }
}
