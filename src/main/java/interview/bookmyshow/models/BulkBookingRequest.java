package interview.bookmyshow.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BulkBookingRequest {

    @NotBlank(message = "User email is required")
    @Email(message = "User email must be valid")
    private String userEmail;

    @NotNull(message = "Show ID is required")
    private Long showId;

    @NotNull(message = "Seat numbers are required")
    private List<String> seatNumbers;
}
