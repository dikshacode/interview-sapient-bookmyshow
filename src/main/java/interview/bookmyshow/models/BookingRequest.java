package interview.bookmyshow.models;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingRequest {

    @NotBlank(message = "User email is required")
    @Email(message = "User email must be valid")
    private String userEmail;

    @NotNull(message = "Show ID is required")
    private Long showId;

    @NotBlank(message = "Seat number is required")
    private String seatNumber;
}
