package com.example.city_tours.controller;

import com.example.city_tours.common.ApiErrorResponse;
import com.example.city_tours.common.ApiSuccessResponse;
import com.example.city_tours.common.ErrorCode;
import com.example.city_tours.config.VNPayService;
import com.example.city_tours.dto.request.PassTicket.ConfirmPassTicketOrderRequestDto;
import com.example.city_tours.dto.request.PassTicket.CreatePassTicketOrderRequestDto;
import com.example.city_tours.dto.response.PassTicket.ConfirmPassTicketOrderResponseDto;
import com.example.city_tours.dto.response.PassTicket.CreatePassTicketOrderResponseDto;
import com.example.city_tours.exception.PassTicketOperationException;
import com.example.city_tours.exception.ResourceNotFoundException;
import com.example.city_tours.service.PassTicketService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/passTicketOrders")
public class PassTicketOrderController {

    private final PassTicketService passTicketService;
    private final VNPayService vnPayService;

    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    @PostMapping("")
    public ResponseEntity<?> createOrder(@RequestBody CreatePassTicketOrderRequestDto requestDto, HttpServletRequest request) {
        try {
            CreatePassTicketOrderResponseDto responseDto = passTicketService.createOrder(getCurrentUsername(), requestDto);
            String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + "4200";
            String paymentUrl = vnPayService.createOrder(request, responseDto.getPassAmount().intValue(), responseDto.getOrderInfo(), baseUrl, "/pass-tickets/payment-result");
            responseDto.setPaymentUrl(paymentUrl);

            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiSuccessResponse<>(
                    HttpStatus.CREATED.value(),
                    "Pass ticket order created successfully",
                    responseDto
            ));
        } catch (PassTicketOperationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErrorResponse(
                    HttpStatus.CONFLICT.value(),
                    e.getMessage(),
                    ErrorCode.PASS_TICKET_SELF_PURCHASE,
                    "http://localhost:5050/docs/errors/2004"
            ));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorResponse(
                    HttpStatus.NOT_FOUND.value(),
                    e.getMessage(),
                    ErrorCode.NOT_FOUND,
                    "http://localhost:5050/docs/errors/1015"
            ));
        }
    }

    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    @PostMapping("/{orderId}/confirm")
    public ResponseEntity<?> confirmOrder(@PathVariable Long orderId, @RequestBody ConfirmPassTicketOrderRequestDto requestDto) {
        try {
            ConfirmPassTicketOrderResponseDto responseDto = passTicketService.confirmOrder(getCurrentUsername(), orderId, requestDto);
            return ResponseEntity.ok(new ApiSuccessResponse<>(
                    HttpStatus.OK.value(),
                    "Pass ticket order confirmed successfully",
                    responseDto
            ));
        } catch (PassTicketOperationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErrorResponse(
                    HttpStatus.CONFLICT.value(),
                    e.getMessage(),
                    ErrorCode.PASS_TICKET_ORDER_EXPIRED,
                    "http://localhost:5050/docs/errors/2005"
            ));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorResponse(
                    HttpStatus.NOT_FOUND.value(),
                    e.getMessage(),
                    ErrorCode.NOT_FOUND,
                    "http://localhost:5050/docs/errors/1015"
            ));
        }
    }

    private String getCurrentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
