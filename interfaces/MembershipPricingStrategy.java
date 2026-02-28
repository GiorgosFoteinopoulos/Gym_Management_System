package interfaces;

import enums.MembershipType;

public interface MembershipPricingStrategy {

    double calculatePrice(double baseMonthly, MembershipType type);

    String getStrategyName();
}
