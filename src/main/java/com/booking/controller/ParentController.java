package com.booking.controller;

import com.booking.dto.request.BookOfferingRequest;
import com.booking.dto.response.BookingResponse;
import com.booking.dto.response.OfferingResponse;
import com.booking.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/parents")
@RequiredArgsConstructor
public class ParentController {

    private final BookingService bookingService;

    @GetMapping("/offerings")
    public List<OfferingResponse> getAvailableOfferings(
            @RequestHeader("X-Parent-Id") Long parentId,
            @RequestParam(value = "timezone", required = false) String timezone) {
        return bookingService.getAvailableOfferings(parentId, timezone);
    }

    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse bookOffering(
            @RequestHeader("X-Parent-Id") Long parentId,
            @Valid @RequestBody BookOfferingRequest request) {
        return bookingService.bookOffering(parentId, request.getOfferingId());
    }

    @GetMapping("/bookings")
    public List<BookingResponse> getBookings(
            @RequestHeader("X-Parent-Id") Long parentId,
            @RequestParam(value = "timezone", required = false) String timezone) {
        return bookingService.getParentBookings(parentId, timezone);
    }
}
