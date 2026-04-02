package com.example.city_tours.dto.response.Membership;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class MembershipSettingResponseDto {

    private Long id;
    private Double depositPercent;
    private Integer vipMinCompletedTours;
    private Double vipMinCompletedAmount;
    private LocalDateTime updatedAt;
}
