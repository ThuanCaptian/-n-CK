package com.example.city_tours.controller;

import com.example.city_tours.common.ApiErrorResponse;
import com.example.city_tours.common.ApiSuccessResponse;
import com.example.city_tours.common.ErrorCode;
import com.example.city_tours.dto.request.Membership.UpdateMembershipSettingsRequestDto;
import com.example.city_tours.dto.request.Membership.UpdateUserVipOverrideRequestDto;
import com.example.city_tours.dto.response.Membership.MembershipSettingResponseDto;
import com.example.city_tours.dto.response.Membership.MembershipStatusResponseDto;
import com.example.city_tours.dto.response.Membership.UpdateUserVipOverrideResponseDto;
import com.example.city_tours.exception.MembershipOperationException;
import com.example.city_tours.exception.ResourceNotFoundException;
import com.example.city_tours.service.MembershipService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/admin/memberships")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class MembershipAdminController {

    private final MembershipService membershipService;

    @GetMapping("/settings")
    public ResponseEntity<?> getMembershipSettings() {
        MembershipSettingResponseDto responseDto = membershipService.getMembershipSettings();
        return ResponseEntity.ok(new ApiSuccessResponse<>(
                HttpStatus.OK.value(),
                "Get membership settings successfully",
                responseDto
        ));
    }

    @PatchMapping("/settings")
    public ResponseEntity<?> updateMembershipSettings(@RequestBody UpdateMembershipSettingsRequestDto requestDto) {
        try {
            MembershipSettingResponseDto responseDto = membershipService.updateMembershipSettings(requestDto);
            return ResponseEntity.ok(new ApiSuccessResponse<>(
                    HttpStatus.OK.value(),
                    "Update membership settings successfully",
                    responseDto
            ));
        } catch (MembershipOperationException e) {
            return buildConflictResponse(e.getMessage(), ErrorCode.INVALID_MEMBERSHIP_SETTING, "http://localhost:5050/docs/errors/3001");
        }
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<?> getMembershipStatusByUserId(@PathVariable Long userId) {
        try {
            MembershipStatusResponseDto responseDto = membershipService.getMembershipStatusByUserId(userId);
            return ResponseEntity.ok(new ApiSuccessResponse<>(
                    HttpStatus.OK.value(),
                    "Get membership status successfully",
                    responseDto
            ));
        } catch (ResourceNotFoundException e) {
            return buildNotFoundResponse(e.getMessage());
        }
    }

    @PatchMapping("/users/{userId}/override")
    public ResponseEntity<?> updateUserVipOverride(@PathVariable Long userId, @RequestBody UpdateUserVipOverrideRequestDto requestDto) {
        try {
            UpdateUserVipOverrideResponseDto responseDto = membershipService.updateUserVipOverride(userId, requestDto);
            return ResponseEntity.ok(new ApiSuccessResponse<>(
                    HttpStatus.OK.value(),
                    "Update user vip override successfully",
                    responseDto
            ));
        } catch (MembershipOperationException e) {
            return buildConflictResponse(e.getMessage(), ErrorCode.VIP_OVERRIDE_OPERATION_FAILED, "http://localhost:5050/docs/errors/3003");
        } catch (ResourceNotFoundException e) {
            return buildNotFoundResponse(e.getMessage());
        }
    }

    private ResponseEntity<ApiErrorResponse> buildNotFoundResponse(String message) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                message,
                ErrorCode.NOT_FOUND,
                "http://localhost:5050/docs/errors/1015"
        ));
    }

    private ResponseEntity<ApiErrorResponse> buildConflictResponse(String message, int errorCode, String moreInfo) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErrorResponse(
                HttpStatus.CONFLICT.value(),
                message,
                errorCode,
                moreInfo
        ));
    }
}
