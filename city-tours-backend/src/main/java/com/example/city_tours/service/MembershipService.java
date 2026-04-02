package com.example.city_tours.service;

import com.example.city_tours.dto.request.Membership.UpdateMembershipSettingsRequestDto;
import com.example.city_tours.dto.request.Membership.UpdateUserVipOverrideRequestDto;
import com.example.city_tours.dto.response.Membership.MembershipSettingResponseDto;
import com.example.city_tours.dto.response.Membership.MembershipStatusResponseDto;
import com.example.city_tours.dto.response.Membership.UpdateUserVipOverrideResponseDto;
import com.example.city_tours.entity.Customer;
import com.example.city_tours.entity.MembershipSetting;
import com.example.city_tours.entity.User;

import java.util.List;

public interface MembershipService {

    MembershipStatusResponseDto getCurrentMembershipStatus(String username);

    MembershipStatusResponseDto getMembershipStatusByUserId(Long userId);

    MembershipStatusResponseDto buildMembershipStatus(Customer customer);

    MembershipSettingResponseDto getMembershipSettings();

    MembershipSettingResponseDto updateMembershipSettings(UpdateMembershipSettingsRequestDto requestDto);

    UpdateUserVipOverrideResponseDto updateUserVipOverride(Long userId, UpdateUserVipOverrideRequestDto requestDto);

    Customer getOrCreateCustomerByUsername(String username);

    Customer getOrCreateCustomerForUser(User user);

    Customer reevaluateCustomerMembership(Customer customer);

    MembershipSetting getOrCreateMembershipSetting();

    List<String> getAllowedPaymentOptions(Customer customer);
}
