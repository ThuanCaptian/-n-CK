package com.example.city_tours.dto.response.Membership;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UpdateUserVipOverrideResponseDto {

    private Long userId;
    private Long customerId;
    private String vipOverrideMode;
    private Boolean vip;
    private String vipSource;
}
