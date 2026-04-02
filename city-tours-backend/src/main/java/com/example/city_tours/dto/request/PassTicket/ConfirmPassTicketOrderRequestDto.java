package com.example.city_tours.dto.request.PassTicket;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ConfirmPassTicketOrderRequestDto {

    private String transactionCode;

    private String bankCode;

    private String bankTranNo;

    private String cardType;

    private int amount;

    private String orderInfo;

    private String payDate;

    private String responseCode;

    private String transactionStatus;
}
