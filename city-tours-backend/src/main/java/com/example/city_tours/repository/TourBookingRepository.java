package com.example.city_tours.repository;

import com.example.city_tours.entity.TourBooking;
import com.example.city_tours.enums.BookingStatus;
import com.example.city_tours.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface TourBookingRepository extends JpaRepository<TourBooking, Long> {
    Page<TourBooking> findAll(Specification<TourBooking> spec, Pageable pageable);
    List<TourBooking> findByCustomerId(Long customerId);
    Page<TourBooking> findAllByCustomerId(Long customerId, Pageable pageable);
    boolean existsByTourId(Long tourId);
    List<TourBooking> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    @Query("select count(tb) from TourBooking tb where tb.customer.id = :customerId and tb.bookingStatus = :bookingStatus and tb.paymentStatus = :paymentStatus")
    long countByCustomerIdAndBookingStatusAndPaymentStatus(
            @Param("customerId") Long customerId,
            @Param("bookingStatus") BookingStatus bookingStatus,
            @Param("paymentStatus") PaymentStatus paymentStatus
    );

    @Query("select coalesce(sum(tb.amount), 0) from TourBooking tb where tb.customer.id = :customerId and tb.bookingStatus = :bookingStatus and tb.paymentStatus = :paymentStatus")
    Double sumAmountByCustomerIdAndBookingStatusAndPaymentStatus(
            @Param("customerId") Long customerId,
            @Param("bookingStatus") BookingStatus bookingStatus,
            @Param("paymentStatus") PaymentStatus paymentStatus
    );

}
