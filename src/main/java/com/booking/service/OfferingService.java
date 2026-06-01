package com.booking.service;


import com.booking.dto.request.AddSessionsRequest;
import com.booking.dto.request.CreateOfferingRequest;
import com.booking.dto.response.OfferingResponse;
import com.booking.dto.response.PagedResponse;
import com.booking.entity.*;
import com.booking.exception.ForbiddenException;
import com.booking.exception.InvalidRequestException;
import com.booking.exception.ResourceNotFoundException;
import com.booking.repository.*;
import com.booking.util.DtoMapper;
import com.booking.util.TimezoneUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;


@Service
@RequiredArgsConstructor
public class OfferingService {

    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final OfferingRepository offeringRepository;
    private final SessionRepository sessionRepository;
    private final BookingRepository bookingRepository;

    @Transactional
    public OfferingResponse createOffering(Long teacherId, CreateOfferingRequest req) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> ResourceNotFoundException.of("Teacher", teacherId));
        Course course = courseRepository.findById(req.getCourseId())
                .orElseThrow(() -> ResourceNotFoundException.of("Course", req.getCourseId()));

        String tz = req.getTimezone() != null ? req.getTimezone() : teacher.getTimezone();
        TimezoneUtil.parseOrThrow(tz);  // validate

        Offering offering = Offering.builder()
                .course(course)
                .teacher(teacher)
                .name(req.getName())
                .timezone(tz)
                .capacity(req.getCapacity())
                .build();

        Offering saved = offeringRepository.save(offering);
        return DtoMapper.toOfferingResponse(saved, ZoneId.of(teacher.getTimezone()), 0);
    }

    @Transactional
    public OfferingResponse addSessions(Long teacherId, Long offeringId, AddSessionsRequest req) {
        Offering offering = offeringRepository.findById(offeringId)
                .orElseThrow(() -> ResourceNotFoundException.of("Offering", offeringId));

        if (!offering.getTeacher().getId().equals(teacherId)) {
            throw new ForbiddenException("Teacher " + teacherId + " does not own offering " + offeringId);
        }

        for (AddSessionsRequest.SessionInput in : req.getSessions()) {
            if (!in.getEndTime().isAfter(in.getStartTime())) {
                throw new InvalidRequestException(
                        "Session endTime (" + in.getEndTime() + ") must be after startTime (" + in.getStartTime() + ")");
            }
        }

        List<Session> existing = sessionRepository.findByOfferingIdOrderByStartTimeAsc(offeringId);
        List<Session> newSessions = new ArrayList<>();

        for (AddSessionsRequest.SessionInput in : req.getSessions()) {
            Session candidate = Session.builder()
                    .offering(offering)
                    .startTime(in.getStartTime().toInstant())
                    .endTime(in.getEndTime().toInstant())
                    .build();
            assertNoSelfOverlap(candidate, existing);
            assertNoSelfOverlap(candidate, newSessions);
            newSessions.add(candidate);
        }

        sessionRepository.saveAll(newSessions);

        Offering updated = offeringRepository.findById(offeringId).orElseThrow();

        updated.getSessions().size();

        long bookedCount = bookingRepository.countByOfferingIdAndStatus(offeringId, Booking.BookingStatus.CONFIRMED);
        return DtoMapper.toOfferingResponse(updated, ZoneId.of(offering.getTeacher().getTimezone()), bookedCount);
    }

    @Transactional(readOnly = true)
    public PagedResponse<OfferingResponse> getTeacherOfferings(Long teacherId, String viewTimezone, PageRequest pageRequest) {

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> ResourceNotFoundException.of("Teacher", teacherId));

        ZoneId zone = viewTimezone != null
                ? TimezoneUtil.parseOrThrow(viewTimezone)
                : ZoneId.of(teacher.getTimezone());

        Page<Offering> offeringPage =
                offeringRepository.findByTeacherIdOrderByIdDesc(
                        teacherId,
                        pageRequest);

        List<OfferingResponse> offerings =
                offeringPage.getContent()
                        .stream()
                        .map(o -> {
                            o.getSessions().size();

                            long booked =
                                    bookingRepository.countByOfferingIdAndStatus(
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
    private void assertNoSelfOverlap(Session candidate, List<Session> others) {
        for (Session other : others) {
            if (candidate.getStartTime().isBefore(other.getEndTime())
                    && candidate.getEndTime().isAfter(other.getStartTime())) {
                throw new InvalidRequestException(
                        "Session " + candidate.getStartTime() + "—" + candidate.getEndTime()
                                + " overlaps another session on the same offering ("
                                + other.getStartTime() + "—" + other.getEndTime() + ")");
            }
        }
    }
}
