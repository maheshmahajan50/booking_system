package com.booking.service;

import com.booking.dto.response.BookingResponse;
import com.booking.dto.response.OfferingResponse;
import com.booking.dto.response.PagedResponse;
import com.booking.entity.Booking;
import com.booking.entity.Offering;
import com.booking.entity.Parent;
import com.booking.entity.Session;
import com.booking.exception.BookingConflictException;
import com.booking.exception.InvalidRequestException;
import com.booking.exception.ResourceNotFoundException;
import com.booking.repository.BookingRepository;
import com.booking.repository.OfferingRepository;
import com.booking.repository.ParentRepository;
import com.booking.repository.SessionRepository;
import com.booking.util.DtoMapper;
import com.booking.util.TimezoneUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final ParentRepository parentRepository;
    private final OfferingRepository offeringRepository;
    private final SessionRepository sessionRepository;
    private final BookingRepository bookingRepository;

    @Transactional(readOnly = true)
    public PagedResponse<OfferingResponse> getAvailableOfferings(
            Long parentId,
            String viewTimezone,
            PageRequest pageRequest) {

        Parent parent = parentRepository.findById(parentId)
                .orElseThrow(() -> ResourceNotFoundException.of("Parent", parentId));

        ZoneId zone = resolveZone(viewTimezone, parent.getTimezone());

        Page<Offering> offeringPage = offeringRepository.findOfferingsWithUpcomingSessions(
                Instant.now(),
                pageRequest);

        List<OfferingResponse> offerings = offeringPage.getContent()
                .stream()
                .map(o -> {
                    o.getSessions().size();

                    long booked = bookingRepository.countByOfferingIdAndStatus(
                            o.getId(),
                            Booking.BookingStatus.CONFIRMED);

                    return DtoMapper.toOfferingResponse(
                            o,
                            zone,
                            booked);
                })
                .toList();

        return PagedResponse.<OfferingResponse>builder()
                .data(offerings)
                .page(offeringPage.getNumber())
                .size(offeringPage.getSize())
                .totalElements(offeringPage.getTotalElements())
                .totalPages(offeringPage.getTotalPages())
                .first(offeringPage.isFirst())
                .last(offeringPage.isLast())
                .build();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BookingResponse bookOffering(Long parentId, Long offeringId) {

        Parent parent = parentRepository.findByIdForUpdate(parentId)
                .orElseThrow(() -> ResourceNotFoundException.of("Parent", parentId));

        Offering offering = offeringRepository.findByIdForUpdate(offeringId)
                .orElseThrow(() -> ResourceNotFoundException.of("Offering", offeringId));


        offering.getSessions().size();
        if (offering.getSessions().isEmpty()) {
            throw new InvalidRequestException("Offering " + offeringId + " has no sessions and cannot be booked");
        }

        bookingRepository.findByParentIdAndOfferingId(parentId, offeringId).ifPresent(b -> {
            throw new BookingConflictException("Parent has already booked this offering");
        });

        long booked = bookingRepository.countByOfferingIdAndStatus(offeringId, Booking.BookingStatus.CONFIRMED);
        if (booked >= offering.getCapacity()) {
            throw new BookingConflictException("Offering " + offeringId + " is full (" + booked + "/" + offering.getCapacity() + ")");
        }

        List<Session> conflicts = sessionRepository.findConflictingSessionsForParent(
                parentId, offeringId, Booking.BookingStatus.CONFIRMED);
        if (!conflicts.isEmpty()) {
            ZoneId zone = ZoneId.of(parent.getTimezone());
            List<String> messages = conflicts.stream()
                    .map(s -> "Session " + s.getStartTime().atZone(zone) + " — "
                            + s.getEndTime().atZone(zone)
                            + " (in '" + s.getOffering().getName() + "')")
                    .toList();
            throw new BookingConflictException(
                    "One or more sessions in this offering overlap with offerings you have already booked",
                    messages);
        }

        Booking booking = Booking.builder()
                .parent(parent)
                .offering(offering)
                .status(Booking.BookingStatus.CONFIRMED)
                .build();
        try {
            booking = bookingRepository.saveAndFlush(booking);
        } catch (DataIntegrityViolationException e) {
            throw new BookingConflictException("This offering is already booked by this parent");
        }

        ZoneId zone = ZoneId.of(parent.getTimezone());
        long newBookedCount = booked + 1;
        OfferingResponse offeringResp = DtoMapper.toOfferingResponse(offering, zone, newBookedCount);
        return DtoMapper.toBookingResponse(booking, offeringResp);
    }

    @Transactional(readOnly = true)
    public PagedResponse<BookingResponse> getParentBookings(
            Long parentId,
            String viewTimezone,
            PageRequest pageRequest) {

        Parent parent = parentRepository.findById(parentId)
                .orElseThrow(() -> ResourceNotFoundException.of("Parent", parentId));

        ZoneId zone = resolveZone(viewTimezone, parent.getTimezone());

        Page<Booking> bookingPage = bookingRepository.findByParentIdOrderByCreatedAtDesc(
                parentId,
                pageRequest);

        List<BookingResponse> bookings = bookingPage.getContent()
                .stream()
                .map(b -> {
                    Offering offering = b.getOffering();

                    offering.getSessions().size();

                    long booked = bookingRepository.countByOfferingIdAndStatus(
                            offering.getId(),
                            Booking.BookingStatus.CONFIRMED);

                    OfferingResponse offeringResponse =
                            DtoMapper.toOfferingResponse(
                                    offering,
                                    zone,
                                    booked);

                    return DtoMapper.toBookingResponse(
                            b,
                            offeringResponse);
                })
                .toList();

        return PagedResponse.<BookingResponse>builder()
                .data(bookings)
                .page(bookingPage.getNumber())
                .size(bookingPage.getSize())
                .totalElements(bookingPage.getTotalElements())
                .totalPages(bookingPage.getTotalPages())
                .first(bookingPage.isFirst())
                .last(bookingPage.isLast())
                .build();
    }

    private ZoneId resolveZone(String requested, String fallback) {
        return requested != null
                ? TimezoneUtil.parseOrThrow(requested)
                : ZoneId.of(fallback);
    }
}
