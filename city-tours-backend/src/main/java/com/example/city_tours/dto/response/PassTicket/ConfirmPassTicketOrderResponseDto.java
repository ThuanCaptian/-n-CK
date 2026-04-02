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
public class ConfirmPassTicketOrderResponseDto {

    private Long id;

    private String code;

    private Long listingId;

    private String orderStatus;

    private String listingStatus;

    private String paymentStatus;

    private String transactionCode;

    private LocalDateTime paidAt;
}
