package com.example.city_tours.dto.response.TourBooking;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CreateTourBookingQuoteResponseDto {

    private Long tourId;
    private String tourName;
    private Boolean vip;
    private String vipSource;
    private String vipOverrideMode;
    private Double totalAmount;
    private Double depositPercent;
    private List<String> allowedPaymentOptions;
    private List<TourBookingOptionQuoteResponseDto> optionQuotes;
}
