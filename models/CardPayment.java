package models;

import exceptions.InvalidPaymentException;
import interfaces.PaymentStrategy;

public class CardPayment implements PaymentStrategy {

    private String cardNumber;

    public CardPayment(String cardNumber) {
        if (cardNumber == null || cardNumber.length() != 16 || !isAllDigits(cardNumber))
            throw new IllegalArgumentException("Card number must be exactly 16 digits.");
        this.cardNumber = cardNumber;
    }

    @Override
    public boolean pay(double amount) throws InvalidPaymentException {
        if (amount <= 0)
            throw new InvalidPaymentException("Payment amount must be greater than 0. Received: " + amount);

        System.out.printf(" Card payment of %.2f EUR charged to card ending in %s.%n", amount,
                cardNumber.substring(12));
        return true;
    }

    @Override
    public String getMethodName() {
        return "Card (ending " + cardNumber.substring(12) + ")";
    }

    public String getMaskedNumber() {
        return "**** **** **** " + cardNumber.substring(12);
    }

    private boolean isAllDigits(String s) {
        for (char c : s.toCharArray()) {
            if (!Character.isDigit(c))
                return false;
        }
        return true;
    }
}