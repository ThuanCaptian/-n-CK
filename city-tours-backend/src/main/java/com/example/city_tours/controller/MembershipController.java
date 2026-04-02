package com.example.city_tours.controller;

import com.example.city_tours.common.ApiErrorResponse;
import com.example.city_tours.common.ApiSuccessResponse;
import com.example.city_tours.common.ErrorCode;
import com.example.city_tours.dto.response.Membership.MembershipSettingResponseDto;
import com.example.city_tours.dto.response.Membership.MembershipStatusResponseDto;
import com.example.city_tours.exception.ResourceNotFoundException;
import com.example.city_tours.service.MembershipService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/memberships")
public class MembershipController {

    private final MembershipService membershipService;

    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentMembershipStatus() {
        try {
            MembershipStatusResponseDto responseDto = membershipService.getCurrentMembershipStatus(getCurrentUsername());
            return ResponseEntity.ok(new ApiSuccessResponse<>(
                    HttpStatus.OK.value(),
                    "Get current membership status successfully",
                    responseDto
            ));
        } catch (ResourceNotFoundException e) {
            return buildNotFoundResponse(e.getMessage());
        }
    }

    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    @GetMapping("/settings")
    public ResponseEntity<?> getMembershipSettings() {
        MembershipSettingResponseDto responseDto = membershipService.getMembershipSettings();
        return ResponseEntity.ok(new ApiSuccessResponse<>(
                HttpStatus.OK.value(),
                "Get membership settings successfully",
                responseDto
        ));
    }

    private String getCurrentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private ResponseEntity<ApiErrorResponse> buildNotFoundResponse(String message) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                message,
                ErrorCode.NOT_FOUND,
                "http://localhost:5050/docs/errors/1015"
        ));
    }
}
