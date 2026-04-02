package com.example.city_tours.controller;

import com.example.city_tours.common.ApiErrorResponse;
import com.example.city_tours.common.ApiSuccessResponse;
import com.example.city_tours.common.ErrorCode;
import com.example.city_tours.dto.request.TourBooking.CreateTourBookingQuoteRequestDto;
import com.example.city_tours.dto.request.TourBooking.CreateTourBookingRequestDto;
import com.example.city_tours.dto.request.TourBooking.CreateTourBookingWithPaymentOptionRequestDto;
import com.example.city_tours.dto.request.TourBooking.UpdateStatusTourBookingRequestDto;
import com.example.city_tours.dto.request.TourRoomBooking.CreateTourRoomBookingRequestDto;
import com.example.city_tours.dto.response.TourBooking.CreateTourBookingQuoteResponseDto;
import com.example.city_tours.dto.response.TourBooking.CreateTourBookingResponseDto;
import com.example.city_tours.dto.response.TourBooking.GetAllTourBookingsResponseDto;
import com.example.city_tours.dto.response.TourBooking.UpdateStatusTourBookingResponseDto;
import com.example.city_tours.dto.response.TourRoomBooking.CreateTourRoomBookingResponseDto;
import com.example.city_tours.dto.response.User.PageResponseDto;
import com.example.city_tours.exception.MembershipOperationException;
import com.example.city_tours.exception.ResourceNotFoundException;
import com.example.city_tours.exception.ServerErrorException;
import com.example.city_tours.repository.TourBookingRepository;
import com.example.city_tours.service.TourBookingService;
import com.example.city_tours.service.TourRoomBookingService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/tourBookings")
public class TourBookingController {

    private TourBookingService tourBookingService;

    @PreAuthorize("hasAnyRole('ROLE_CUSTOMER', 'ROLE_STAFF', 'ROLE_ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<?> createTourBooking(@RequestBody CreateTourBookingRequestDto createTourBookingRequestDto) {
        try {
            CreateTourBookingResponseDto responseDto = tourBookingService.createTourBooking(createTourBookingRequestDto);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new ApiSuccessResponse<>(
                            HttpStatus.CREATED.value(),
                            "Created tour room booking successfully",
                            responseDto
                    ));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ApiErrorResponse(
                            HttpStatus.NOT_FOUND.value(),
                            e.getMessage(),
                            ErrorCode.NOT_FOUND,
                            "http://localhost:5050/docs/errors/1012"
                    ));
        } catch (MembershipOperationException e) {
            return buildConflictResponse(e.getMessage(), ErrorCode.INVALID_TOUR_BOOKING_PAYMENT_OPTION, "http://localhost:5050/docs/errors/3002");
        } catch (ServerErrorException e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiErrorResponse(
                            HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            e.getMessage(),
                            ErrorCode.INTERNAL_SERVER_ERROR,
                            "http://localhost:5050/docs/errors/1012"
                    ));
        }
    }

    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    @PostMapping("/quote")
    public ResponseEntity<?> quoteTourBooking(@RequestBody CreateTourBookingQuoteRequestDto requestDto) {
        try {
            CreateTourBookingQuoteResponseDto responseDto = tourBookingService.quoteTourBooking(getCurrentUsername(), requestDto);
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new ApiSuccessResponse<>(
                            HttpStatus.OK.value(),
                            "Get tour booking quote successfully",
                            responseDto
                    ));
        } catch (MembershipOperationException e) {
            return buildConflictResponse(e.getMessage(), ErrorCode.INVALID_TOUR_BOOKING_PAYMENT_OPTION, "http://localhost:5050/docs/errors/3002");
        } catch (ResourceNotFoundException e) {
            return buildNotFoundResponse(e.getMessage());
        }
    }

    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    @PostMapping("/create-with-payment-option")
    public ResponseEntity<?> createTourBookingWithPaymentOption(@RequestBody CreateTourBookingWithPaymentOptionRequestDto requestDto) {
        try {
            CreateTourBookingResponseDto responseDto = tourBookingService.createTourBookingWithPaymentOption(getCurrentUsername(), requestDto);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new ApiSuccessResponse<>(
                            HttpStatus.CREATED.value(),
                            "Create tour booking with payment option successfully",
                            responseDto
                    ));
        } catch (MembershipOperationException e) {
            return buildConflictResponse(e.getMessage(), ErrorCode.INVALID_TOUR_BOOKING_PAYMENT_OPTION, "http://localhost:5050/docs/errors/3002");
        } catch (ResourceNotFoundException e) {
            return buildNotFoundResponse(e.getMessage());
        }
    }

    @PreAuthorize("hasAnyRole('ROLE_STAFF', 'ROLE_ADMIN')")
    @GetMapping("")
    public ResponseEntity<?> getAllTourBookings(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "") String tourName,
            @RequestParam(required = false) Integer tourId
    ) {
        try {
            PageResponseDto responsePage = tourBookingService.getAllTourBookings(page, limit, tourName, tourId);

            // Return success response
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new ApiSuccessResponse<>(
                            HttpStatus.OK.value(),
                            "Get all tour bookings successfully",
                            responsePage
                    ));
        } catch (ResourceNotFoundException e) {
            // Return error response for resource not found
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ApiErrorResponse(
                            HttpStatus.NOT_FOUND.value(),
                            e.getMessage(),
                            ErrorCode.NOT_FOUND,
                            "http://localhost:5050/docs/errors/1015"
                    ));
        } catch (ServerErrorException e) {
            // Return error response for server error
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiErrorResponse(
                            HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            e.getMessage(),
                            ErrorCode.INTERNAL_SERVER_ERROR,
                            "http://localhost:5050/docs/errors/1012"
                    ));
        }
    }

    @PreAuthorize("hasAnyRole('ROLE_CUSTOMER', 'ROLE_STAFF', 'ROLE_ADMIN')")
    @GetMapping("/{userId}")
    public ResponseEntity<?> getAllTourBookingsByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit
    ) {
        try {
            PageResponseDto responsePage = tourBookingService.getAllTourBookingsByUserId(userId, page, limit);

            // Return success response
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new ApiSuccessResponse<>(
                            HttpStatus.OK.value(),
                            "Get all tour bookings by userId successfully",
                            responsePage
                    ));
        } catch (ResourceNotFoundException e) {
            // Return error response for resource not found
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ApiErrorResponse(
                            HttpStatus.NOT_FOUND.value(),
                            e.getMessage(),
                            ErrorCode.NOT_FOUND,
                            "http://localhost:5050/docs/errors/1015"
                    ));
        } catch (ServerErrorException e) {
            // Return error response for server error
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiErrorResponse(
                            HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            e.getMessage(),
                            ErrorCode.INTERNAL_SERVER_ERROR,
                            "http://localhost:5050/docs/errors/1012"
                    ));
        }
    }

    @PreAuthorize("hasAnyRole('ROLE_STAFF', 'ROLE_ADMIN')")
    @PatchMapping("/update-status/{tourBookingId}")
    public ResponseEntity<?> updateStatusTourBooking(@PathVariable Long tourBookingId, @RequestBody UpdateStatusTourBookingRequestDto requestDto) {
        try {
            UpdateStatusTourBookingResponseDto responseDto = tourBookingService.updateStatusTourBooking(tourBookingId, requestDto);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new ApiSuccessResponse<>(
                            HttpStatus.CREATED.value(),
                            "Updated tour booking successfully",
                            responseDto
                    ));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ApiErrorResponse(
                            HttpStatus.NOT_FOUND.value(),
                            e.getMessage(),
                            ErrorCode.NOT_FOUND,
                            "http://localhost:5050/docs/errors/1012"
                    ));
        } catch (ServerErrorException e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiErrorResponse(
                            HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            e.getMessage(),
                            ErrorCode.INTERNAL_SERVER_ERROR,
                            "http://localhost:5050/docs/errors/1012"
                    ));
        }
    }

    private String getCurrentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private ResponseEntity<ApiErrorResponse> buildNotFoundResponse(String message) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ApiErrorResponse(
                        HttpStatus.NOT_FOUND.value(),
                        message,
                        ErrorCode.NOT_FOUND,
                        "http://localhost:5050/docs/errors/1015"
                ));
    }

    private ResponseEntity<ApiErrorResponse> buildConflictResponse(String message, int errorCode, String moreInfo) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ApiErrorResponse(
                        HttpStatus.CONFLICT.value(),
                        message,
                        errorCode,
                        moreInfo
                ));
    }

}
