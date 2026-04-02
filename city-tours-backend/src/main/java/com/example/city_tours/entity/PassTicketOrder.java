package com.example.city_tours.entity;

import com.example.city_tours.enums.PassTicketOrderStatus;
import com.example.city_tours.enums.PaymentStatus;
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
@Table(name = "pass_ticket_orders")
public class PassTicketOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    @Enumerated(EnumType.STRING)
    private PassTicketOrderStatus status;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    private Double originalAmount;

    private Double passAmount;

    private String paymentMethod;

    private String transactionCode;

    private String bankCode;

    private String bankTranNo;

    private String cardType;

    private String responseCode;

    private String orderInfo;

    private String payDate;

    private LocalDateTime paymentExpiredAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime paidAt;

    private LocalDateTime cancelledAt;

    private LocalDateTime expiredAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "listing_id", nullable = false)
    private PassTicketListing listing;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seller_customer_id", nullable = false)
    private Customer sellerCustomer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "buyer_customer_id", nullable = false)
    private Customer buyerCustomer;
}
