package exceptions;

public class InvalidPaymentException extends Exception {
    public InvalidPaymentException(String msg) {
        super(msg);
    }

}
