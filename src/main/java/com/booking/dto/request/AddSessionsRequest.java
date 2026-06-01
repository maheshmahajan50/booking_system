package com.booking.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;

@Data
public class AddSessionsRequest {

    @NotEmpty
    @Valid
    private List<SessionInput> sessions;

    @Data
    public static class SessionInput {
        /**
         * ISO 8601 datetime with offset, e.g. "2024-06-08T18:00:00-04:00".
         * Will be converted to UTC for storage.
         */
        @NotNull
        private OffsetDateTime startTime;

        @NotNull
        private OffsetDateTime endTime;
    }
}
