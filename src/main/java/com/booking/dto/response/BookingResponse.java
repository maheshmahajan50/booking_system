package com.booking.dto.response;

import com.booking.entity.Booking;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class BookingResponse {
    private Long id;
    private Long parentId;
    private Long offeringId;
    private Booking.BookingStatus status;
    private Instant createdAt;
    private OfferingResponse offering;
}
