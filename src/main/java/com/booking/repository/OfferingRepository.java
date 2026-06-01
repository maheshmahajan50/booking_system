package com.booking.repository;

import com.booking.entity.Offering;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface OfferingRepository extends JpaRepository<Offering, Long> {

    List<Offering> findByTeacherIdOrderByIdDesc(Long teacherId);


    @Query("""
        SELECT DISTINCT o FROM Offering o
        JOIN o.sessions s
        WHERE s.endTime > :now
        ORDER BY o.id DESC
    """)
    List<Offering> findOfferingsWithUpcomingSessions(@Param("now") Instant now);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Offering o WHERE o.id = :id")
    Optional<Offering> findByIdForUpdate(@Param("id") Long id);
}
