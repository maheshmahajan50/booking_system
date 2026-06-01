package com.booking.service;


import com.booking.dto.request.CreateOfferingRequest;
import com.booking.dto.response.OfferingResponse;
import com.booking.entity.Course;
import com.booking.entity.Offering;
import com.booking.entity.Teacher;
import com.booking.exception.ResourceNotFoundException;
import com.booking.repository.*;
import com.booking.util.DtoMapper;
import com.booking.util.TimezoneUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;


@Service
@RequiredArgsConstructor
public class OfferingService {

    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final OfferingRepository offeringRepository;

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


}
