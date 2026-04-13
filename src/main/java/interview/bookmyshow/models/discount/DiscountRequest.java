package interview.bookmyshow.models.discount;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO for discount request.
 */
public class DiscountRequest {

    @NotBlank(message = "Discount code cannot be blank")
    private String code;

    // Constructors
    public DiscountRequest() {
    }

    public DiscountRequest(String code) {
        this.code = code;
    }

    // Getters and Setters
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
