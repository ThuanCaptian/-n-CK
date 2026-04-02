package com.example.city_tours.controller;

import com.example.city_tours.common.ApiErrorResponse;
import com.example.city_tours.common.ApiSuccessResponse;
import com.example.city_tours.common.ErrorCode;
import com.example.city_tours.dto.request.PassTicket.CreatePassTicketListingRequestDto;
import com.example.city_tours.dto.response.PassTicket.CreatePassTicketListingResponseDto;
import com.example.city_tours.dto.response.PassTicket.GetEligiblePassTicketBookingResponseDto;
import com.example.city_tours.dto.response.PassTicket.GetPassTicketListingResponseDto;
import com.example.city_tours.dto.response.PassTicket.UpdatePassTicketListingStatusResponseDto;
import com.example.city_tours.dto.response.User.PageResponseDto;
import com.example.city_tours.exception.PassTicketOperationException;
import com.example.city_tours.exception.ResourceNotFoundException;
import com.example.city_tours.service.PassTicketService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/passTicketListings")
public class PassTicketListingController {

    private final PassTicketService passTicketService;

    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    @PostMapping("")
    public ResponseEntity<?> createListing(@RequestBody CreatePassTicketListingRequestDto requestDto) {
        try {
            CreatePassTicketListingResponseDto responseDto = passTicketService.createListing(getCurrentUsername(), requestDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiSuccessResponse<>(
                    HttpStatus.CREATED.value(),
                    "Pass ticket listing created successfully",
                    responseDto
            ));
        } catch (PassTicketOperationException e) {
            return buildConflictResponse(e.getMessage(), ErrorCode.PASS_TICKET_NOT_ELIGIBLE, "http://localhost:5050/docs/errors/2001");
        } catch (ResourceNotFoundException e) {
            return buildNotFoundResponse(e.getMessage());
        }
    }

    @GetMapping("/public")
    public ResponseEntity<?> getPublicListings(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "") String startDate
    ) {
        PageResponseDto<GetPassTicketListingResponseDto> responseDto = passTicketService.getPublicListings(page, limit, search, startDate);
        return ResponseEntity.ok(new ApiSuccessResponse<>(
                HttpStatus.OK.value(),
                "Get public pass ticket listings successfully",
                responseDto
        ));
    }

    @GetMapping("/public/{listingId}")
    public ResponseEntity<?> getPublicListingDetail(@PathVariable Long listingId) {
        try {
            GetPassTicketListingResponseDto responseDto = passTicketService.getPublicListingDetail(listingId);
            return ResponseEntity.ok(new ApiSuccessResponse<>(
                    HttpStatus.OK.value(),
                    "Get pass ticket listing detail successfully",
                    responseDto
            ));
        } catch (ResourceNotFoundException e) {
            return buildNotFoundResponse(e.getMessage());
        }
    }

    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    @GetMapping("/my")
    public ResponseEntity<?> getMyListings(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "") String status
    ) {
        PageResponseDto<GetPassTicketListingResponseDto> responseDto = passTicketService.getMyListings(getCurrentUsername(), page, limit, status);
        return ResponseEntity.ok(new ApiSuccessResponse<>(
                HttpStatus.OK.value(),
                "Get my pass ticket listings successfully",
                responseDto
        ));
    }

    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    @GetMapping("/eligible-bookings")
    public ResponseEntity<?> getEligibleBookings(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "") String search
    ) {
        PageResponseDto<GetEligiblePassTicketBookingResponseDto> responseDto = passTicketService.getEligibleBookings(getCurrentUsername(), page, limit, search);
        return ResponseEntity.ok(new ApiSuccessResponse<>(
                HttpStatus.OK.value(),
                "Get eligible pass ticket bookings successfully",
                responseDto
        ));
    }

    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    @PatchMapping("/{listingId}/cancel")
    public ResponseEntity<?> cancelListing(@PathVariable Long listingId) {
        try {
            UpdatePassTicketListingStatusResponseDto responseDto = passTicketService.cancelListing(getCurrentUsername(), listingId);
            return ResponseEntity.ok(new ApiSuccessResponse<>(
                    HttpStatus.OK.value(),
                    "Pass ticket listing cancelled successfully",
                    responseDto
            ));
        } catch (PassTicketOperationException e) {
            return buildConflictResponse(e.getMessage(), ErrorCode.PASS_TICKET_INVALID_STATUS, "http://localhost:5050/docs/errors/2003");
        } catch (ResourceNotFoundException e) {
            return buildNotFoundResponse(e.getMessage());
        }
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

    private ResponseEntity<ApiErrorResponse> buildConflictResponse(String message, int code, String moreInfo) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErrorResponse(
                HttpStatus.CONFLICT.value(),
                message,
                code,
                moreInfo
        ));
    }
}
