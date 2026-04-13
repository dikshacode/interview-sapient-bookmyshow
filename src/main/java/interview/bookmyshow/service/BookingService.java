package interview.bookmyshow.service;

import interview.bookmyshow.models.BookingRequest;
import interview.bookmyshow.models.BookingResponse;

public interface BookingService {
    BookingResponse createBooking(BookingRequest request);
    BookingResponse getBooking(Long id);
    void cancelBooking(Long id);
}