package com.booking.util;

import com.booking.dto.response.OfferingResponse;
import com.booking.dto.response.SessionResponse;

import com.booking.entity.Offering;
import com.booking.entity.Session;

import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;

public final class DtoMapper {

    private DtoMapper() {}

    public static SessionResponse toSessionResponse(Session s, ZoneId viewerZone) {
        return SessionResponse.builder()
                .id(s.getId())
                .startTimeUtc(s.getStartTime())
                .endTimeUtc(s.getEndTime())
                .startTimeLocal(s.getStartTime().atZone(viewerZone))
                .endTimeLocal(s.getEndTime().atZone(viewerZone))
                .viewTimezone(viewerZone.getId())
                .build();
    }

    public static OfferingResponse toOfferingResponse(Offering o, ZoneId viewerZone, long bookedCount) {
        List<SessionResponse> sessionResponses = o.getSessions().stream()
                .sorted(Comparator.comparing(Session::getStartTime))
                .map(s -> toSessionResponse(s, viewerZone))
                .toList();

        return OfferingResponse.builder()
                .id(o.getId())
                .courseId(o.getCourse().getId())
                .courseTitle(o.getCourse().getTitle())
                .teacherId(o.getTeacher().getId())
                .teacherName(o.getTeacher().getName())
                .teacherTimezone(o.getTeacher().getTimezone())
                .name(o.getName())
                .offeringTimezone(o.getTimezone())
                .capacity(o.getCapacity())
                .bookedCount(bookedCount)
                .sessions(sessionResponses)
                .build();
    }

}
