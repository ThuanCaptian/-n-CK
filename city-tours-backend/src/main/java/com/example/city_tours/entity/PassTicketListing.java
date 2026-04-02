package com.example.city_tours.entity;

import com.example.city_tours.enums.PassTicketListingStatus;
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
@Table(name = "pass_ticket_listings")
public class PassTicketListing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    @Enumerated(EnumType.STRING)
    private PassTicketListingStatus status;

    private Double originalAmount;

    private Double passAmount;

    private Double passRate;

    private String startTimeSnapshot;

    private String bookingCodeSnapshot;

    private String tourNameSnapshot;

    private String tourCodeSnapshot;

    private String thumbnailSnapshot;

    private int adults;

    private int children;

    private int baby;

    @Column(columnDefinition = "TEXT")
    private String note;

    private LocalDateTime reservedUntil;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime cancelledAt;

    private LocalDateTime soldAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tour_booking_id", nullable = false)
    private TourBooking tourBooking;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seller_customer_id", nullable = false)
    private Customer sellerCustomer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "buyer_customer_id")
    private Customer buyerCustomer;
}
