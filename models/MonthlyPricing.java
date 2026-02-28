package models;

import enums.MembershipType;
import interfaces.MembershipPricingStrategy;

public class MonthlyPricing implements MembershipPricingStrategy {

    @Override
    public double calculatePrice(double baseMonthlyRate, MembershipType type) {
        return baseMonthlyRate * type.getPriceMultiplier();
    }

    @Override
    public String getStrategyName() {
        return "Monthly";
    }

}
