package models;

import enums.MembershipType;
import interfaces.MembershipPricingStrategy;

public class AnnualPricing implements MembershipPricingStrategy {

    private double annualDiscountRate;

    public AnnualPricing(double annualDiscountRate) {
        if (annualDiscountRate < 0 || annualDiscountRate >= 1)
            throw new IllegalArgumentException("Discount rate must be between 0 and 1.");
        this.annualDiscountRate = annualDiscountRate;
    }

    public double calculatePrice(double baseMonthlyRate, MembershipType type) {
        double yearlyBase = baseMonthlyRate * 12 * type.getPriceMultiplier();
        return yearlyBase * (1 - annualDiscountRate);
    }

    public String getStrategyName() {
        return String.format(("Annual (%.0f%% discount"), annualDiscountRate * 100);

    }

    public double getAnnualDiscountRate() {
        return annualDiscountRate;
    }

}
