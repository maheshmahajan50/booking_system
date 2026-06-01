package com.booking.repository;

import com.booking.entity.Booking;
import com.booking.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SessionRepository extends JpaRepository<Session, Long> {

    List<Session> findByOfferingIdOrderByStartTimeAsc(Long offeringId);


    @Query("""
        SELECT s1 FROM Session s1
        WHERE s1.offering.id IN (
            SELECT b.offering.id FROM Booking b
            WHERE b.parent.id = :parentId AND b.status = :status
        )
        AND EXISTS (
            SELECT 1 FROM Session s2
            WHERE s2.offering.id = :targetOfferingId
              AND s2.startTime < s1.endTime
              AND s2.endTime   > s1.startTime
        )
    """)
    List<Session> findConflictingSessionsForParent(
            @Param("parentId") Long parentId,
            @Param("targetOfferingId") Long targetOfferingId,
            @Param("status") Booking.BookingStatus status);
}
