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
public class GetEligiblePassTicketBookingResponseDto {

    private Long bookingId;

    private String bookingCode;

    private Long tourId;

    private String tourName;

    private String tourCode;

    private String thumbnail;

    private int adults;

    private int children;

    private int baby;

    private Double originalAmount;

    private Double passAmount;

    private String startTime;

    private boolean eligible;

    private String reason;

    private Long activeListingId;
}
