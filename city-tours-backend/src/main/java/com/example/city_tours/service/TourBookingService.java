package com.example.city_tours.service;

import com.example.city_tours.dto.request.TourBooking.CreateTourBookingRequestDto;
import com.example.city_tours.dto.request.TourBooking.CreateTourBookingQuoteRequestDto;
import com.example.city_tours.dto.request.TourBooking.CreateTourBookingWithPaymentOptionRequestDto;
import com.example.city_tours.dto.request.TourBooking.UpdateStatusTourBookingRequestDto;
import com.example.city_tours.dto.request.TourBooking.UpdateTourBookingRequestDto;
import com.example.city_tours.dto.request.TourRoomBooking.CreateTourRoomBookingRequestDto;
import com.example.city_tours.dto.response.TourBooking.CreateTourBookingQuoteResponseDto;
import com.example.city_tours.dto.response.TourBooking.CreateTourBookingResponseDto;
import com.example.city_tours.dto.response.TourBooking.GetAllTourBookingsResponseDto;
import com.example.city_tours.dto.response.TourBooking.UpdateStatusTourBookingResponseDto;
import com.example.city_tours.dto.response.TourBooking.UpdateTourBookingResponseDto;
import com.example.city_tours.dto.response.TourRoomBooking.CreateTourRoomBookingResponseDto;
import com.example.city_tours.dto.response.User.PageResponseDto;

import java.util.List;

public interface TourBookingService {

    CreateTourBookingResponseDto createTourBooking(CreateTourBookingRequestDto createTourBookingRequestDto);
    CreateTourBookingQuoteResponseDto quoteTourBooking(String username, CreateTourBookingQuoteRequestDto requestDto);
    CreateTourBookingResponseDto createTourBookingWithPaymentOption(String username, CreateTourBookingWithPaymentOptionRequestDto requestDto);
    UpdateStatusTourBookingResponseDto updateStatusTourBooking(Long tourBookingId, UpdateStatusTourBookingRequestDto updateStatusTourBookingRequestDto);
//
//    void deleteTour(Long tourId);
//
    PageResponseDto getAllTourBookings(int page, int limit, String tourName, Integer tourId);

    PageResponseDto getAllTourBookingsByUserId(Long userId, int page, int limit);
//
//    GetTourByIdResponseDto getTourById(Long tourId);

//    UpdateTourResponseDto updateTour(Long tourId, UpdateTourRequestDto updateTourRequestDto);

}
