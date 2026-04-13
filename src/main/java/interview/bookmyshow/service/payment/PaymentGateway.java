package interview.bookmyshow.service.payment;

import interview.bookmyshow.exception.PaymentProcessingException;
import interview.bookmyshow.models.payment.PaymentRequest;

/**
 * Strategy interface for payment processing.
 * Allows pluggable payment providers (Mock, Stripe, Razorpay, PayPal, etc.)
 * Following Strategy Design Pattern for payment gateway abstraction.
 */
public interface PaymentGateway {
    /**
     * Process a payment request.
     *
     * @param request payment request details
     * @return transaction ID if successful
     * @throws PaymentProcessingException if payment fails
     */
    String processPayment(PaymentRequest request) throws PaymentProcessingException;

    /**
     * Refund a processed payment.
     *
     * @param transactionId transaction ID to refund
     * @param amount amount to refund
     * @return refund transaction ID
     * @throws PaymentProcessingException if refund fails
     */
    String refundPayment(String transactionId, Double amount) throws PaymentProcessingException;
}
