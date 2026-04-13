package interview.bookmyshow.models;

import java.util.List;

/**
 * Response DTO for bulk booking operations.
 * Contains all booked seat details and success/failure information.
 */
public class BulkBookingResponse {

    private Long showId;
    private String userEmail;
    private Integer totalSeatsRequested;
    private Integer successfulBookings;
    private List<BookingResponse> bookedSeats;
    private List<String> failedSeats;  // Seats that couldn't be booked
    private String message;

    // Constructors
    public BulkBookingResponse() {
    }

    public BulkBookingResponse(Long showId, String userEmail, Integer totalSeatsRequested,
                              Integer successfulBookings, List<BookingResponse> bookedSeats,
                              List<String> failedSeats, String message) {
        this.showId = showId;
        this.userEmail = userEmail;
        this.totalSeatsRequested = totalSeatsRequested;
        this.successfulBookings = successfulBookings;
        this.bookedSeats = bookedSeats;
        this.failedSeats = failedSeats;
        this.message = message;
    }

    // Getters and Setters
    public Long getShowId() {
        return showId;
    }

    public void setShowId(Long showId) {
        this.showId = showId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public Integer getTotalSeatsRequested() {
        return totalSeatsRequested;
    }

    public void setTotalSeatsRequested(Integer totalSeatsRequested) {
        this.totalSeatsRequested = totalSeatsRequested;
    }

    public Integer getSuccessfulBookings() {
        return successfulBookings;
    }

    public void setSuccessfulBookings(Integer successfulBookings) {
        this.successfulBookings = successfulBookings;
    }

    public List<BookingResponse> getBookedSeats() {
        return bookedSeats;
    }

    public void setBookedSeats(List<BookingResponse> bookedSeats) {
        this.bookedSeats = bookedSeats;
    }

    public List<String> getFailedSeats() {
        return failedSeats;
    }

    public void setFailedSeats(List<String> failedSeats) {
        this.failedSeats = failedSeats;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "BulkBookingResponse{" +
                "showId=" + showId +
                ", userEmail='" + userEmail + '\'' +
                ", totalSeatsRequested=" + totalSeatsRequested +
                ", successfulBookings=" + successfulBookings +
                ", failedSeats=" + failedSeats +
                ", message='" + message + '\'' +
                '}';
    }
}
