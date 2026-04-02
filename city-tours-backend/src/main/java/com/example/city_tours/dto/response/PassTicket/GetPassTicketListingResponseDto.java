package com.example.city_tours.dto.response.PassTicket;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class GetPassTicketListingResponseDto {

    private Long id;

    private String code;

    private Long tourBookingId;

    private String bookingCode;

    private String status;

    private Double originalAmount;

    private Double passAmount;

    private Double passRate;

    private String startTime;

    private String tourName;

    private String tourCode;

    private String thumbnail;

    private int adults;

    private int children;

    private int baby;

    private String note;

    private Long sellerCustomerId;

    private String sellerName;

    private Long buyerCustomerId;

    private String buyerName;

    private LocalDateTime reservedUntil;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime cancelledAt;

    private LocalDateTime soldAt;
}
