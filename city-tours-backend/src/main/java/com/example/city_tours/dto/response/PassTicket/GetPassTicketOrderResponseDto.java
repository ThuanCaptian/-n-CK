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
public class GetPassTicketOrderResponseDto {

    private Long id;

    private String code;

    private Long listingId;

    private String listingCode;

    private String listingStatus;

    private String orderStatus;

    private String paymentStatus;

    private Double originalAmount;

    private Double passAmount;

    private Long sellerCustomerId;

    private String sellerName;

    private Long buyerCustomerId;

    private String buyerName;

    private String paymentMethod;

    private String transactionCode;

    private String bankCode;

    private String bankTranNo;

    private String cardType;

    private String orderInfo;

    private String payDate;

    private LocalDateTime paymentExpiredAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime paidAt;
}
