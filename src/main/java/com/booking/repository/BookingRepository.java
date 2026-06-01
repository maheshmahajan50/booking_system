package com.booking.repository;

import com.booking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByParentIdOrderByCreatedAtDesc(Long parentId);

    Optional<Booking> findByParentIdAndOfferingId(Long parentId, Long offeringId);

    long countByOfferingIdAndStatus(Long offeringId, Booking.BookingStatus status);
}
