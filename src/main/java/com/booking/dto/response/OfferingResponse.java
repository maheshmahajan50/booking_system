package com.booking.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class OfferingResponse {
    private Long id;
    private Long courseId;
    private String courseTitle;
    private Long teacherId;
    private String teacherName;
    private String teacherTimezone;
    private String name;
    private String offeringTimezone;
    private Integer capacity;
    private Long bookedCount;
    private List<SessionResponse> sessions;
}
