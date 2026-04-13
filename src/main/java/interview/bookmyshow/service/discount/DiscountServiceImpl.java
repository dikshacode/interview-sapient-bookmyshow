package interview.bookmyshow.service.discount;

import interview.bookmyshow.repository.discount.DiscountRepository;
import interview.bookmyshow.entity.Discount;
import interview.bookmyshow.enums.ShowTimeSlot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Implementation of discount service.
 * Provides discount calculations based on:
 * 1. Promotional codes with time-based validity and usage limits
 * 2. Time-based discounts (afternoon show discounts)
 * 3. Quantity-based discounts (every 3rd ticket)
 */
@Service
public class DiscountServiceImpl implements DiscountService {

    private static final Logger logger = LoggerFactory.getLogger(DiscountServiceImpl.class);
    private static final double AFTERNOON_DISCOUNT_RATE = 0.20; // 20%
    private static final double THIRD_TICKET_DISCOUNT_RATE = 0.50; // 50% on 3rd ticket

    private final DiscountRepository discountRepository;

    public DiscountServiceImpl(DiscountRepository discountRepository) {
        this.discountRepository = discountRepository;
    }

    @Override
    public double applyDiscount(String discountCode, double basePrice) {
        logger.debug("Attempting to apply discount code: {}", discountCode);
        
        Optional<Discount> discount = getDiscountByCode(discountCode);
        if (discount.isPresent() && isDiscountValid(discountCode)) {
            double discountAmount = basePrice * (discount.get().getDiscountPercentage() / 100);
            logger.info("Discount applied: {} for code: {}, amount: {}", 
                    discount.get().getDiscountPercentage(), discountCode, discountAmount);
            return discountAmount;
        }
        
        logger.warn("Invalid or expired discount code: {}", discountCode);
        return 0.0;
    }

    @Override
    public double calculateTimeBasedDiscount(double basePrice, ShowTimeSlot timeSlot) {
        logger.debug("Calculating time-based discount for {} show", timeSlot);
        
        if (timeSlot == ShowTimeSlot.AFTERNOON) {
            double discount = basePrice * AFTERNOON_DISCOUNT_RATE;
            logger.info("Afternoon show discount applied: {}", discount);
            return discount;
        }
        
        return 0.0;
    }

    @Override
    public double calculateQuantityBasedDiscount(int ticketCount, double basePrice) {
        logger.debug("Calculating quantity-based discount for {} tickets", ticketCount);
        
        double totalDiscount = 0.0;
        if (ticketCount >= 3) {
            int numThirdTickets = ticketCount / 3;
            totalDiscount = basePrice * numThirdTickets * THIRD_TICKET_DISCOUNT_RATE;
            logger.info("Quantity discount applied: {} tickets qualify for discount", numThirdTickets);
        }
        
        return totalDiscount;
    }

    @Override
    public Optional<Discount> getDiscountByCode(String code) {
        logger.debug("Fetching discount details for code: {}", code);
        return discountRepository.findByCode(code);
    }

    @Override
    public boolean isDiscountValid(String code) {
        logger.debug("Validating discount code: {}", code);
        
        Optional<Discount> discount = discountRepository.findByCode(code);
        if (discount.isEmpty()) {
            logger.warn("Discount code not found: {}", code);
            return false;
        }
        
        Discount d = discount.get();
        LocalDateTime now = LocalDateTime.now();
        
        // Check if active
        if (!d.getActive()) {
            logger.warn("Discount code inactive: {}", code);
            return false;
        }
        
        // Check validity period
        if (now.isBefore(d.getValidFrom()) || now.isAfter(d.getValidUntil())) {
            logger.warn("Discount code out of validity period: {}", code);
            return false;
        }
        
        // Check usage limits
        if (d.getCurrentUsageCount() >= d.getMaxUsageCount()) {
            logger.warn("Discount code usage limit exceeded: {}", code);
            return false;
        }
        
        logger.info("Discount code is valid: {}", code);
        return true;
    }
}
