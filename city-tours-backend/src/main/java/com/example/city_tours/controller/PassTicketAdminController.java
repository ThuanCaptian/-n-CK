package com.example.city_tours.controller;

import com.example.city_tours.common.ApiErrorResponse;
import com.example.city_tours.common.ApiSuccessResponse;
import com.example.city_tours.common.ErrorCode;
import com.example.city_tours.dto.request.PassTicket.UpdatePassTicketListingStatusRequestDto;
import com.example.city_tours.dto.request.PassTicket.UpdatePassTicketOrderStatusRequestDto;
import com.example.city_tours.dto.response.PassTicket.GetPassTicketListingResponseDto;
import com.example.city_tours.dto.response.PassTicket.GetPassTicketOrderResponseDto;
import com.example.city_tours.dto.response.PassTicket.PassTicketStatisticsResponseDto;
import com.example.city_tours.dto.response.PassTicket.UpdatePassTicketListingStatusResponseDto;
import com.example.city_tours.dto.response.PassTicket.UpdatePassTicketOrderStatusResponseDto;
import com.example.city_tours.dto.response.User.PageResponseDto;
import com.example.city_tours.exception.PassTicketOperationException;
import com.example.city_tours.exception.ResourceNotFoundException;
import com.example.city_tours.service.PassTicketService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class PassTicketAdminController {

    private final PassTicketService passTicketService;

    @GetMapping("/passTicketListings")
    public ResponseEntity<?> getAdminListings(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "") String seller,
            @RequestParam(defaultValue = "") String buyer,
            @RequestParam(defaultValue = "") String startDate
    ) {
        PageResponseDto<GetPassTicketListingResponseDto> responseDto = passTicketService.getAdminListings(page, limit, search, status, seller, buyer, startDate);
        return ResponseEntity.ok(new ApiSuccessResponse<>(
                HttpStatus.OK.value(),
                "Get admin pass ticket listings successfully",
                responseDto
        ));
    }

    @GetMapping("/passTicketListings/{listingId}")
    public ResponseEntity<?> getAdminListingDetail(@PathVariable Long listingId) {
        try {
            GetPassTicketListingResponseDto responseDto = passTicketService.getAdminListingDetail(listingId);
            return ResponseEntity.ok(new ApiSuccessResponse<>(
                    HttpStatus.OK.value(),
                    "Get admin pass ticket listing detail successfully",
                    responseDto
            ));
        } catch (ResourceNotFoundException e) {
            return buildNotFoundResponse(e.getMessage());
        }
    }

    @PatchMapping("/passTicketListings/{listingId}/status")
    public ResponseEntity<?> updateListingStatus(@PathVariable Long listingId, @RequestBody UpdatePassTicketListingStatusRequestDto requestDto) {
        try {
            UpdatePassTicketListingStatusResponseDto responseDto = passTicketService.adminUpdateListingStatus(listingId, requestDto);
            return ResponseEntity.ok(new ApiSuccessResponse<>(
                    HttpStatus.OK.value(),
                    "Update pass ticket listing status successfully",
                    responseDto
            ));
        } catch (PassTicketOperationException e) {
            return buildConflictResponse(e.getMessage(), ErrorCode.PASS_TICKET_INVALID_STATUS, "http://localhost:5050/docs/errors/2003");
        } catch (ResourceNotFoundException e) {
            return buildNotFoundResponse(e.getMessage());
        }
    }

    @GetMapping("/passTicketOrders")
    public ResponseEntity<?> getAdminOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "") String seller,
            @RequestParam(defaultValue = "") String buyer,
            @RequestParam(required = false) Long listingId
    ) {
        PageResponseDto<GetPassTicketOrderResponseDto> responseDto = passTicketService.getAdminOrders(page, limit, status, seller, buyer, listingId);
        return ResponseEntity.ok(new ApiSuccessResponse<>(
                HttpStatus.OK.value(),
                "Get admin pass ticket orders successfully",
                responseDto
        ));
    }

    @PatchMapping("/passTicketOrders/{orderId}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long orderId, @RequestBody UpdatePassTicketOrderStatusRequestDto requestDto) {
        try {
            UpdatePassTicketOrderStatusResponseDto responseDto = passTicketService.adminUpdateOrderStatus(orderId, requestDto);
            return ResponseEntity.ok(new ApiSuccessResponse<>(
                    HttpStatus.OK.value(),
                    "Update pass ticket order status successfully",
                    responseDto
            ));
        } catch (PassTicketOperationException e) {
            return buildConflictResponse(e.getMessage(), ErrorCode.PASS_TICKET_INVALID_STATUS, "http://localhost:5050/docs/errors/2003");
        } catch (ResourceNotFoundException e) {
            return buildNotFoundResponse(e.getMessage());
        }
    }

    @GetMapping("/passTickets/statistics")
    public ResponseEntity<?> getStatistics() {
        PassTicketStatisticsResponseDto responseDto = passTicketService.getStatistics();
        return ResponseEntity.ok(new ApiSuccessResponse<>(
                HttpStatus.OK.value(),
                "Get pass ticket statistics successfully",
                responseDto
        ));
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
