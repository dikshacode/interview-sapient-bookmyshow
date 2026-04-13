package interview.bookmyshow.service.payment;

import interview.bookmyshow.entity.Payment;
import interview.bookmyshow.exception.PaymentProcessingException;
import interview.bookmyshow.models.payment.PaymentRequest;

import java.util.Optional;

/**
 * Service interface for payment orchestration and lifecycle management.
 * Handles payment processing, tracking, and refunds.
 */
public interface PaymentService {
    /**
     * Process a payment for a booking.
     *
     * @param bookingId booking ID
     * @param paymentRequest payment details
     * @return Payment entity
     * @throws PaymentProcessingException if payment fails
     */
    Payment processPayment(Long bookingId, PaymentRequest paymentRequest) throws PaymentProcessingException;

    /**
     * Get payment details by ID.
     *
     * @param paymentId payment ID
     * @return Payment if found
     */
    Optional<Payment> getPaymentById(Long paymentId);

    /**
     * Get payment by booking ID.
     *
     * @param bookingId booking ID
     * @return Payment if found
     */
    Optional<Payment> getPaymentByBookingId(Long bookingId);

    /**
     * Refund a payment.
     *
     * @param paymentId payment ID to refund
     * @return refunded Payment entity
     * @throws PaymentProcessingException if refund fails
     */
    Payment refundPayment(Long paymentId) throws PaymentProcessingException;
}
