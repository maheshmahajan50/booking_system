package com.booking.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.time.ZonedDateTime;

@Data
@Builder
public class SessionResponse {
    private Long id;
    /** UTC instant. */
    private Instant startTimeUtc;
    private Instant endTimeUtc;
    private ZonedDateTime startTimeLocal;
    private ZonedDateTime endTimeLocal;
    private String viewTimezone;
}
