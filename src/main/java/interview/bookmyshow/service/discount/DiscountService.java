package interview.bookmyshow.service.discount;

import interview.bookmyshow.entity.Discount;
import interview.bookmyshow.enums.ShowTimeSlot;
import java.util.Optional;

/**
 * Service interface for discount calculations and management.
 * Handles discount code validation, calculation, and tracking.
 */
public interface DiscountService {
    /**
     * Apply a discount code to a booking.
     */
    double applyDiscount(String discountCode, double basePrice);

    /**
     * Calculate time-based discount (e.g., 20% off for afternoon shows).
     */
    double calculateTimeBasedDiscount(double basePrice, ShowTimeSlot timeSlot);

    /**
     * Calculate quantity-based discount (e.g., 50% off every 3rd ticket).
     */
    double calculateQuantityBasedDiscount(int ticketCount, double basePrice);

    /**
     * Get discount details by code.
     */
    Optional<Discount> getDiscountByCode(String code);

    /**
     * Check if a discount code is valid and applicable.
     */
    boolean isDiscountValid(String code);
}
