package enums;

public enum MembershipType {

    BASIC("Basic", 1.00),
    PREMIUM("Premium", 0.90),
    VIP("VIP", 0.80);

    private final String label;
    private final double priceMultiplier;

    MembershipType(String label, double priceMultiplier) {
        this.label = label;
        this.priceMultiplier = priceMultiplier;
    }

    public String getLabel() {
        return label;
    }

    public double getPriceMultiplier() {
        return priceMultiplier;
    }

    @Override
    public String toString() {
        return label;
    }
}