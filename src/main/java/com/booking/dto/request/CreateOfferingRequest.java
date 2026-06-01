package com.booking.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateOfferingRequest {

    @NotNull
    private Long courseId;

    @NotBlank
    private String name;

    /**
     * Optional override for offering timezone. If null, teacher's profile timezone is used.
     * Must be a valid IANA zone id (e.g. "America/New_York").
     */
    private String timezone;

    @NotNull
    @Min(1)
    private Integer capacity;
}
