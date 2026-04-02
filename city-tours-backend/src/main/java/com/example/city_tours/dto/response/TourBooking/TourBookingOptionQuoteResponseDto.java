package com.example.city_tours.dto.response.TourBooking;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TourBookingOptionQuoteResponseDto {

    private String paymentOption;
    private Double amountToPayNow;
    private Double remainingAmount;
    private Boolean vipPriority;
}
