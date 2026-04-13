package interview.bookmyshow.repository.discount;

import interview.bookmyshow.entity.Discount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Discount entity.
 * Provides data access for discount operations.
 */
@Repository
public interface DiscountRepository extends JpaRepository<Discount, Long> {
    /**
     * Find a discount by its code.
     *
     * @param code the discount code
     * @return Optional containing the discount if found
     */
    Optional<Discount> findByCode(String code);
}
