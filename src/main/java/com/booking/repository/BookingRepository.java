package com.booking.repository;

import com.booking.entity.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Page<Booking> findByParentIdOrderByCreatedAtDesc(Long parentId, Pageable pageable);

    Optional<Booking> findByParentIdAndOfferingId(Long parentId, Long offeringId);

    long countByOfferingIdAndStatus(Long offeringId, Booking.BookingStatus status);
}
