package interview.bookmyshow.repository.payment;

import interview.bookmyshow.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Payment entity.
 * Provides data access for payment operations.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    /**
     * Find payment by booking ID.
     *
     * @param bookingId booking ID
     * @return Optional containing Payment if found
     */
    Optional<Payment> findByBookingId(Long bookingId);

    /**
     * Find payment by transaction ID.
     *
     * @param transactionId transaction ID
     * @return Optional containing Payment if found
     */
    Optional<Payment> findByTransactionId(String transactionId);
}
