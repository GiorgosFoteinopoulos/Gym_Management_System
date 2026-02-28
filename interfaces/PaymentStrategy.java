package interfaces;

import exceptions.InvalidPaymentException;

public interface PaymentStrategy {

    boolean pay(double amount) throws InvalidPaymentException;

    String getMethodName();

}
