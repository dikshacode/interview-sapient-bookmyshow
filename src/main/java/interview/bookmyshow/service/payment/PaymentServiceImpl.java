package interview.bookmyshow.service.payment;

import interview.bookmyshow.entity.Payment;
import interview.bookmyshow.enums.PaymentStatus;
import interview.bookmyshow.exception.PaymentProcessingException;
import interview.bookmyshow.models.payment.PaymentRequest;
import interview.bookmyshow.repository.payment.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Implementation of payment service.
 * Orchestrates payment processing using pluggable payment gateways.
 */
@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentServiceImpl.class);
    
    private final PaymentRepository paymentRepository;
    private final PaymentGateway paymentGateway;

    public PaymentServiceImpl(PaymentRepository paymentRepository, PaymentGateway paymentGateway) {
        this.paymentRepository = paymentRepository;
        this.paymentGateway = paymentGateway;
    }

    @Override
    @Transactional
    public Payment processPayment(Long bookingId, PaymentRequest paymentRequest) throws PaymentProcessingException {
        logger.info("Processing payment for booking: {}", bookingId);

        // Create payment record
        Payment payment = new Payment();
        payment.setBookingId(bookingId);
        payment.setAmount(paymentRequest.getAmount());
        payment.setMethod(paymentRequest.getPaymentMethod());
        payment.setStatus(PaymentStatus.PENDING);
        paymentRepository.save(payment);

        try {
            // Process payment via gateway
            String transactionId = paymentGateway.processPayment(paymentRequest);
            
            // Update payment status
            payment.setTransactionId(transactionId);
            payment.setStatus(PaymentStatus.SUCCESS);
            paymentRepository.save(payment);
            
            logger.info("Payment processed successfully for booking: {}, transaction: {}", bookingId, transactionId);
            return payment;
        } catch (PaymentProcessingException e) {
            // Update payment status to failed
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
            
            logger.error("Payment processing failed for booking: {}", bookingId, e);
            throw e;
        }
    }

    @Override
    public Optional<Payment> getPaymentById(Long paymentId) {
        logger.debug("Fetching payment by ID: {}", paymentId);
        return paymentRepository.findById(paymentId);
    }

    @Override
    public Optional<Payment> getPaymentByBookingId(Long bookingId) {
        logger.debug("Fetching payment by booking ID: {}", bookingId);
        return paymentRepository.findByBookingId(bookingId);
    }

    @Override
    @Transactional
    public Payment refundPayment(Long paymentId) throws PaymentProcessingException {
        logger.info("Refunding payment: {}", paymentId);
        
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentProcessingException("Payment not found"));

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new PaymentProcessingException("Cannot refund payment with status: " + payment.getStatus());
        }

        try {
            // Process refund via gateway
            paymentGateway.refundPayment(payment.getTransactionId(), payment.getAmount());
            
            // Update payment status
            payment.setStatus(PaymentStatus.REFUNDED);
            paymentRepository.save(payment);
            
            logger.info("Payment refunded successfully: {}", paymentId);
            return payment;
        } catch (PaymentProcessingException e) {
            logger.error("Payment refund failed for payment: {}", paymentId, e);
            throw e;
        }
    }
}
