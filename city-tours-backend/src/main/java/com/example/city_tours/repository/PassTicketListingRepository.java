package com.example.city_tours.repository;

import com.example.city_tours.entity.PassTicketListing;
import com.example.city_tours.enums.PassTicketListingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PassTicketListingRepository extends JpaRepository<PassTicketListing, Long>, JpaSpecificationExecutor<PassTicketListing> {

    boolean existsByTourBookingIdAndStatusIn(Long tourBookingId, Collection<PassTicketListingStatus> statuses);

    List<PassTicketListing> findByTourBookingIdOrderByCreatedAtDesc(Long tourBookingId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select listing from PassTicketListing listing where listing.id = :listingId")
    Optional<PassTicketListing> findByIdForUpdate(@Param("listingId") Long listingId);
}
