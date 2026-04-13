package interview.bookmyshow.service.payment;

import interview.bookmyshow.exception.PaymentProcessingException;
import interview.bookmyshow.models.payment.PaymentRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Primary;

import java.util.UUID;

/**
 * Mock implementation of PaymentGateway for testing.
 * Simulates payment processing without actual gateway integration.
 * This is the primary implementation and will be injected by default.
 */
@Component
@Primary
public class MockPaymentGateway implements PaymentGateway {

    private static final Logger logger = LoggerFactory.getLogger(MockPaymentGateway.class);

    @Override
    public String processPayment(PaymentRequest request) throws PaymentProcessingException {
        logger.info("Mock processing payment: {} for amount: {}", request.getPaymentMethod(), request.getAmount());

        if (request.getAmount() == null || request.getAmount() <= 0) {
            throw new PaymentProcessingException("Invalid payment amount");
        }

        if (request.getPaymentMethod() == null) {
            throw new PaymentProcessingException("Payment method not specified");
        }

        // Simulate successful payment
        String transactionId = "TXN-" + UUID.randomUUID();
        logger.info("Mock payment successful with transaction ID: {}", transactionId);
        
        return transactionId;
    }

    @Override
    public String refundPayment(String transactionId, Double amount) throws PaymentProcessingException {
        logger.info("Mock processing refund for transaction: {}, amount: {}", transactionId, amount);

        if (transactionId == null || transactionId.isEmpty()) {
            throw new PaymentProcessingException("Invalid transaction ID");
        }

        // Simulate successful refund
        String refundId = "REFUND-" + UUID.randomUUID();
        logger.info("Mock refund successful with refund ID: {}", refundId);
        
        return refundId;
    }
}
