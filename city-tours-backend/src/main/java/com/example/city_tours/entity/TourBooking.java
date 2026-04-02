package com.example.city_tours.entity;

import com.example.city_tours.enums.BookingStatus;
import com.example.city_tours.enums.PaymentStatus;
import com.example.city_tours.enums.ReviewStatus;
import com.example.city_tours.enums.TourBookingPaymentOption;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "tour_bookings")
public class TourBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int adults;
    private int children;
    private int baby;
    private Double amount;
    private String startTime;
    private BookingStatus bookingStatus;
    private PaymentStatus paymentStatus;
    private String code;
    private ReviewStatus reviewStatus;
    @Enumerated(EnumType.STRING)
    private TourBookingPaymentOption paymentOption;
    private Double paidAmount;
    private Double remainingAmount;
    private Double depositPercentApplied;
    private Boolean vipApplied;
    private Boolean vipPriority;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tour_id")
    private Tour tour;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id")
    private Customer customer;

}
