package com.example.city_tours.service;

import com.example.city_tours.dto.request.PassTicket.ConfirmPassTicketOrderRequestDto;
import com.example.city_tours.dto.request.PassTicket.CreatePassTicketListingRequestDto;
import com.example.city_tours.dto.request.PassTicket.CreatePassTicketOrderRequestDto;
import com.example.city_tours.dto.request.PassTicket.UpdatePassTicketListingStatusRequestDto;
import com.example.city_tours.dto.request.PassTicket.UpdatePassTicketOrderStatusRequestDto;
import com.example.city_tours.dto.response.PassTicket.ConfirmPassTicketOrderResponseDto;
import com.example.city_tours.dto.response.PassTicket.CreatePassTicketListingResponseDto;
import com.example.city_tours.dto.response.PassTicket.CreatePassTicketOrderResponseDto;
import com.example.city_tours.dto.response.PassTicket.GetEligiblePassTicketBookingResponseDto;
import com.example.city_tours.dto.response.PassTicket.GetPassTicketListingResponseDto;
import com.example.city_tours.dto.response.PassTicket.GetPassTicketOrderResponseDto;
import com.example.city_tours.dto.response.PassTicket.PassTicketStatisticsResponseDto;
import com.example.city_tours.dto.response.PassTicket.UpdatePassTicketListingStatusResponseDto;
import com.example.city_tours.dto.response.PassTicket.UpdatePassTicketOrderStatusResponseDto;
import com.example.city_tours.dto.response.User.PageResponseDto;

public interface PassTicketService {

    CreatePassTicketListingResponseDto createListing(String username, CreatePassTicketListingRequestDto requestDto);

    PageResponseDto<GetPassTicketListingResponseDto> getPublicListings(int page, int limit, String search, String startDate);

    GetPassTicketListingResponseDto getPublicListingDetail(Long listingId);

    PageResponseDto<GetPassTicketListingResponseDto> getMyListings(String username, int page, int limit, String status);

    PageResponseDto<GetEligiblePassTicketBookingResponseDto> getEligibleBookings(String username, int page, int limit, String search);

    UpdatePassTicketListingStatusResponseDto cancelListing(String username, Long listingId);

    CreatePassTicketOrderResponseDto createOrder(String username, CreatePassTicketOrderRequestDto requestDto);

    ConfirmPassTicketOrderResponseDto confirmOrder(String username, Long orderId, ConfirmPassTicketOrderRequestDto requestDto);

    PageResponseDto<GetPassTicketListingResponseDto> getAdminListings(int page, int limit, String search, String status, String seller, String buyer, String startDate);

    GetPassTicketListingResponseDto getAdminListingDetail(Long listingId);

    UpdatePassTicketListingStatusResponseDto adminUpdateListingStatus(Long listingId, UpdatePassTicketListingStatusRequestDto requestDto);

    PageResponseDto<GetPassTicketOrderResponseDto> getAdminOrders(int page, int limit, String status, String seller, String buyer, Long listingId);

    UpdatePassTicketOrderStatusResponseDto adminUpdateOrderStatus(Long orderId, UpdatePassTicketOrderStatusRequestDto requestDto);

    PassTicketStatisticsResponseDto getStatistics();
}
