package interview.bookmyshow.service.impl;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import interview.bookmyshow.entity.Booking;
import interview.bookmyshow.enums.BookingStatus;
import interview.bookmyshow.exception.BookingException;
import interview.bookmyshow.models.BookingRequest;
import interview.bookmyshow.models.BookingResponse;
import interview.bookmyshow.repository.BookingRepository;
import interview.bookmyshow.service.BookingService;

import java.util.Arrays;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingServiceImpl.class);
    private final BookingRepository repository;

    public BookingServiceImpl(BookingRepository repository) {
        this.repository = repository;
    }

    @Override
    public BookingResponse createBooking(BookingRequest request) {
        logger.info("Creating booking for showId: {}, seatNumber: {}, userEmail: {}", 
                   request.getShowId(), request.getSeatNumber(), request.getUserEmail());
        
        boolean occupied = repository.existsByShowIdAndSeatNumberAndStatusIn(
                request.getShowId(),
                request.getSeatNumber(),
                Arrays.asList(BookingStatus.PENDING, BookingStatus.CONFIRMED)
        );
        if (occupied) {
            logger.warn("Seat {} already booked for show {}", request.getSeatNumber(), request.getShowId());
            throw new BookingException("Seat already booked for this show");
        }

        Booking booking = new Booking();
        booking.setUserEmail(request.getUserEmail());
        booking.setShowId(request.getShowId());
        booking.setSeatNumber(request.getSeatNumber());
        booking.setStatus(BookingStatus.PENDING);

        Booking saved = repository.save(booking);
        logger.info("Booking created successfully with id: {}", saved.getId());
        return toResponse(saved);
    }

    @Override
    public BookingResponse getBooking(Long id) {
        logger.debug("Fetching booking with id: {}", id);
        Booking booking = repository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Booking not found with id: {}", id);
                    return new BookingException("Booking not found");
                });
        return toResponse(booking);
    }

    @Override
    public void cancelBooking(Long id) {
        logger.info("Cancelling booking with id: {}", id);
        Booking booking = repository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Booking not found with id: {}", id);
                    return new BookingException("Booking not found");
                });
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            logger.warn("Booking {} already cancelled", id);
            throw new BookingException("Booking already cancelled");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        repository.save(booking);
        logger.info("Booking {} cancelled successfully", id);
    }


    private BookingResponse toResponse(Booking b) {
        BookingResponse r = new BookingResponse();
        r.setId(b.getId());
        r.setUserEmail(b.getUserEmail());
        r.setShowId(b.getShowId());
        r.setSeatNumber(b.getSeatNumber());
        r.setStatus(b.getStatus());
        r.setCreatedAt(b.getCreatedAt());
        return r;
    }
}