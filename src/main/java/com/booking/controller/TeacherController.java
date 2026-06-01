package com.booking.controller;


import com.booking.dto.request.AddSessionsRequest;
import com.booking.dto.request.CreateOfferingRequest;
import com.booking.dto.response.OfferingResponse;
import com.booking.service.OfferingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
public class TeacherController {

    private final OfferingService offeringService;

    @PostMapping("/offerings")
    @ResponseStatus(HttpStatus.CREATED)
    public OfferingResponse createOffering(
            @RequestHeader("X-Teacher-Id") Long teacherId,
            @Valid @RequestBody CreateOfferingRequest request) {
        return offeringService.createOffering(teacherId, request);
    }

    @PostMapping("/offerings/{offeringId}/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    public OfferingResponse addSessions(
            @RequestHeader("X-Teacher-Id") Long teacherId,
            @PathVariable Long offeringId,
            @Valid @RequestBody AddSessionsRequest request) {
        return offeringService.addSessions(teacherId, offeringId, request);
    }

    @GetMapping("/offerings")
    public List<OfferingResponse> getOfferings(
            @RequestHeader("X-Teacher-Id") Long teacherId,
            @RequestParam(value = "timezone", required = false) String timezone) {
        return offeringService.getTeacherOfferings(teacherId, timezone);
    }

}
