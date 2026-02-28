package models;

import exceptions.InvalidPaymentException;
import interfaces.PaymentStrategy;

public class CashPayment implements PaymentStrategy {

    @Override
    public boolean pay(double amount) throws InvalidPaymentException {
        if (amount <= 0)
            throw new InvalidPaymentException("Payment must be greater than 0. Received: " + amount);

        System.out.printf(" Cash payment of %.2f EUR accepted at front desk.%n", amount);
        return true;
    }

    @Override
    public String getMethodName() {
        return "Cash";
    }

}
