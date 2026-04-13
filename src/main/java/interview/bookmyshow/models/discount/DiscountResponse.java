package interview.bookmyshow.models.discount;

import java.time.LocalDateTime;

/**
 * DTO for discount response.
 */
public class DiscountResponse {

    private Long id;
    private String code;
    private String description;
    private Double discountPercentage;
    private LocalDateTime validFrom;
    private LocalDateTime validUntil;
    private Boolean active;
    private Integer currentUsageCount;
    private Integer maxUsageCount;

    // Constructors
    public DiscountResponse() {
    }

    public DiscountResponse(Long id, String code, String description, Double discountPercentage,
                           LocalDateTime validFrom, LocalDateTime validUntil, Boolean active,
                           Integer currentUsageCount, Integer maxUsageCount) {
        this.id = id;
        this.code = code;
        this.description = description;
        this.discountPercentage = discountPercentage;
        this.validFrom = validFrom;
        this.validUntil = validUntil;
        this.active = active;
        this.currentUsageCount = currentUsageCount;
        this.maxUsageCount = maxUsageCount;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(Double discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public LocalDateTime getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(LocalDateTime validFrom) {
        this.validFrom = validFrom;
    }

    public LocalDateTime getValidUntil() {
        return validUntil;
    }

    public void setValidUntil(LocalDateTime validUntil) {
        this.validUntil = validUntil;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Integer getCurrentUsageCount() {
        return currentUsageCount;
    }

    public void setCurrentUsageCount(Integer currentUsageCount) {
        this.currentUsageCount = currentUsageCount;
    }

    public Integer getMaxUsageCount() {
        return maxUsageCount;
    }

    public void setMaxUsageCount(Integer maxUsageCount) {
        this.maxUsageCount = maxUsageCount;
    }
}
