package interview.bookmyshow.exception;

/**
 * Exception for payment processing failures.
 * Used by PaymentGateway implementations to signal payment errors.
 */
public class PaymentProcessingException extends BookingException {
    public PaymentProcessingException(String message) {
        super(message);
    }

    public PaymentProcessingException(String message, Throwable cause) {
        super(message);
        this.initCause(cause);
    }
}
