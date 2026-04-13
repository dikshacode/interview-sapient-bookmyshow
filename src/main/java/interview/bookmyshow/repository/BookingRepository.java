package interview.bookmyshow.repository;

import interview.bookmyshow.entity.Booking;
import interview.bookmyshow.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    boolean existsByShowIdAndSeatNumberAndStatusIn(Long showId, String seatNumber, List<BookingStatus> statuses);
}