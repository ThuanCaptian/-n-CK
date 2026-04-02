package com.example.city_tours.dto.request.Membership;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UpdateMembershipSettingsRequestDto {

    private Double depositPercent;
    private Integer vipMinCompletedTours;
    private Double vipMinCompletedAmount;
}
