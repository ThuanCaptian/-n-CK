package com.example.city_tours.dto.response.PassTicket;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PassTicketStatisticsResponseDto {

    private long totalListings;

    private long listedListings;

    private long soldListings;

    private long hiddenListings;

    private long totalOrders;

    private long completedOrders;

    private double revenue;
}
