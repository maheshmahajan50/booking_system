package com.booking.controller;


import com.booking.dto.request.CreateOfferingRequest;
import com.booking.dto.response.OfferingResponse;
import com.booking.service.OfferingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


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


}
