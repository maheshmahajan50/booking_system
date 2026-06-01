package com.booking.controller;

import com.booking.dto.request.BookOfferingRequest;
import com.booking.dto.response.BookingResponse;
import com.booking.dto.response.OfferingResponse;
import com.booking.dto.response.PagedResponse;
import com.booking.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/parents")
@RequiredArgsConstructor
public class ParentController {

    private final BookingService bookingService;

    @GetMapping("/offerings")
    public PagedResponse<OfferingResponse> getAvailableOfferings(
            @RequestHeader("X-Parent-Id") Long parentId,
            @RequestParam(value = "timezone", required = false) String timezone,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return bookingService.getAvailableOfferings(parentId, timezone, PageRequest.of(page,size));
    }

    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse bookOffering(
            @RequestHeader("X-Parent-Id") Long parentId,
            @Valid @RequestBody BookOfferingRequest request) {
        return bookingService.bookOffering(parentId, request.getOfferingId());
    }

    @GetMapping("/bookings")
    public PagedResponse<BookingResponse> getBookings(
            @RequestHeader("X-Parent-Id") Long parentId,
            @RequestParam(value = "timezone", required = false) String timezone,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return bookingService.getParentBookings(parentId, timezone,PageRequest.of(page,size));
    }
}
