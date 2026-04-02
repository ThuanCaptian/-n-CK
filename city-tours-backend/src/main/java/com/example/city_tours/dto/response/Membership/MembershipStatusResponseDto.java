package com.example.city_tours.dto.response.Membership;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class MembershipStatusResponseDto {

    private Long userId;
    private Long customerId;
    private String username;
    private String customerName;
    private Boolean vip;
    private String vipSource;
    private String vipOverrideMode;
    private Integer totalCompletedTours;
    private Double totalCompletedAmount;
    private Integer vipMinCompletedTours;
    private Double vipMinCompletedAmount;
    private Integer remainingToursToVip;
    private Double remainingAmountToVip;
    private List<String> allowedPaymentOptions;
    private LocalDateTime lastVipEvaluatedAt;
}
