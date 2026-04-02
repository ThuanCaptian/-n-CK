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
public class CreatePassTicketOrderResponseDto {

    private Long id;

    private String code;

    private Long listingId;

    private String status;

    private String paymentStatus;

    private Double originalAmount;

    private Double passAmount;

    private String paymentMethod;

    private String orderInfo;

    private String paymentUrl;

    private LocalDateTime paymentExpiredAt;

    private LocalDateTime createdAt;
}
