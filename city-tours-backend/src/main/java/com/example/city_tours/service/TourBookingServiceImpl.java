package com.example.city_tours.service;

import com.example.city_tours.dto.request.TourBooking.CreateTourBookingQuoteRequestDto;
import com.example.city_tours.dto.request.TourBooking.CreateTourBookingRequestDto;
import com.example.city_tours.dto.request.TourBooking.CreateTourBookingWithPaymentOptionRequestDto;
import com.example.city_tours.dto.request.TourBooking.UpdateStatusTourBookingRequestDto;
import com.example.city_tours.dto.response.Membership.MembershipStatusResponseDto;
import com.example.city_tours.dto.response.TourBooking.CreateTourBookingQuoteResponseDto;
import com.example.city_tours.dto.response.TourBooking.CreateTourBookingResponseDto;
import com.example.city_tours.dto.response.TourBooking.GetAllTourBookingsByUserIdResponseDto;
import com.example.city_tours.dto.response.TourBooking.GetAllTourBookingsResponseDto;
import com.example.city_tours.dto.response.TourBooking.TourBookingOptionQuoteResponseDto;
import com.example.city_tours.dto.response.TourBooking.UpdateStatusTourBookingResponseDto;
import com.example.city_tours.dto.response.User.PageResponseDto;
import com.example.city_tours.entity.Customer;
import com.example.city_tours.entity.MembershipSetting;
import com.example.city_tours.entity.Tour;
import com.example.city_tours.entity.TourBooking;
import com.example.city_tours.entity.User;
import com.example.city_tours.enums.BookingStatus;
import com.example.city_tours.enums.PaymentStatus;
import com.example.city_tours.enums.ReviewStatus;
import com.example.city_tours.enums.TourBookingPaymentOption;
import com.example.city_tours.exception.MembershipOperationException;
import com.example.city_tours.exception.ResourceNotFoundException;
import com.example.city_tours.repository.TourBookingRepository;
import com.example.city_tours.repository.TourRepository;
import com.example.city_tours.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class TourBookingServiceImpl implements TourBookingService {

    private final TourRepository tourRepository;
    private final TourBookingRepository tourBookingRepository;
    private final UserRepository userRepository;
    private final MembershipService membershipService;

    @Override
    @Transactional
    public CreateTourBookingResponseDto createTourBooking(CreateTourBookingRequestDto requestDto) {
        Tour tour = getTourById(requestDto.getTourId());
        User user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        Customer customer = membershipService.getOrCreateCustomerForUser(user);

        validateBookingRequest(tour, requestDto.getStartTime(), requestDto.getAdults(), requestDto.getChildren(), requestDto.getBaby());
        consumeTourCapacity(tour, requestDto.getAdults(), requestDto.getChildren(), requestDto.getBaby());

        double totalAmount = calculateTotalAmount(tour, requestDto.getAdults(), requestDto.getChildren(), requestDto.getBaby());
        MembershipStatusResponseDto membershipStatusResponseDto = membershipService.buildMembershipStatus(customer);

        TourBooking tourBooking = new TourBooking();
        tourBooking.setStartTime(requestDto.getStartTime());
        tourBooking.setAdults(requestDto.getAdults());
        tourBooking.setChildren(requestDto.getChildren());
        tourBooking.setBaby(requestDto.getBaby());
        tourBooking.setAmount(totalAmount);
        tourBooking.setBookingStatus(parseBookingStatus(requestDto.getBookingStatus(), BookingStatus.PENDING));
        tourBooking.setPaymentStatus(parsePaymentStatus(requestDto.getPaymentStatus(), PaymentStatus.PENDING));
        tourBooking.setCreatedAt(LocalDateTime.now());
        tourBooking.setUpdatedAt(LocalDateTime.now());
        tourBooking.setTour(tour);
        tourBooking.setCustomer(customer);
        tourBooking.setReviewStatus(ReviewStatus.NOT_PROVIDED);
        tourBooking.setCode(generateCode());
        tourBooking.setPaymentOption(TourBookingPaymentOption.FULL);
        tourBooking.setVipApplied(membershipStatusResponseDto.getVip());
        tourBooking.setVipPriority(false);

        if (tourBooking.getPaymentStatus() == PaymentStatus.SUCCESS) {
            tourBooking.setPaidAmount(totalAmount);
            tourBooking.setRemainingAmount(0d);
        } else {
            tourBooking.setPaidAmount(0d);
            tourBooking.setRemainingAmount(totalAmount);
        }

        TourBooking savedTourBooking = tourBookingRepository.save(tourBooking);

        if (savedTourBooking.getBookingStatus() == BookingStatus.SUCCESS && savedTourBooking.getPaymentStatus() == PaymentStatus.SUCCESS) {
            membershipService.reevaluateCustomerMembership(savedTourBooking.getCustomer());
        }

        return toCreateResponse(savedTourBooking, totalAmount, tourBooking.getPaymentStatus() != PaymentStatus.SUCCESS);
    }

    @Override
    @Transactional
    public CreateTourBookingQuoteResponseDto quoteTourBooking(String username, CreateTourBookingQuoteRequestDto requestDto) {
        Customer customer = membershipService.getOrCreateCustomerByUsername(username);
        MembershipStatusResponseDto membershipStatusResponseDto = membershipService.buildMembershipStatus(customer);
        MembershipSetting membershipSetting = membershipService.getOrCreateMembershipSetting();
        Tour tour = getTourById(requestDto.getTourId());

        validateBookingRequest(tour, requestDto.getStartTime(), requestDto.getAdults(), requestDto.getChildren(), requestDto.getBaby());

        double totalAmount = calculateTotalAmount(tour, requestDto.getAdults(), requestDto.getChildren(), requestDto.getBaby());
        List<String> allowedPaymentOptions = membershipStatusResponseDto.getAllowedPaymentOptions();
        List<TourBookingOptionQuoteResponseDto> optionQuotes = new ArrayList<>();

        for (String allowedPaymentOption : allowedPaymentOptions) {
            TourBookingPaymentOption paymentOption = TourBookingPaymentOption.valueOf(allowedPaymentOption);
            optionQuotes.add(buildOptionQuote(paymentOption, totalAmount, membershipSetting.getDepositPercent()));
        }

        CreateTourBookingQuoteResponseDto responseDto = new CreateTourBookingQuoteResponseDto();
        responseDto.setTourId(tour.getId());
        responseDto.setTourName(tour.getName());
        responseDto.setVip(membershipStatusResponseDto.getVip());
        responseDto.setVipSource(membershipStatusResponseDto.getVipSource());
        responseDto.setVipOverrideMode(membershipStatusResponseDto.getVipOverrideMode());
        responseDto.setTotalAmount(totalAmount);
        responseDto.setDepositPercent(membershipSetting.getDepositPercent());
        responseDto.setAllowedPaymentOptions(allowedPaymentOptions);
        responseDto.setOptionQuotes(optionQuotes);
        return responseDto;
    }

    @Override
    @Transactional
    public CreateTourBookingResponseDto createTourBookingWithPaymentOption(String username, CreateTourBookingWithPaymentOptionRequestDto requestDto) {
        Customer customer = membershipService.getOrCreateCustomerByUsername(username);
        MembershipStatusResponseDto membershipStatusResponseDto = membershipService.buildMembershipStatus(customer);
        MembershipSetting membershipSetting = membershipService.getOrCreateMembershipSetting();
        Tour tour = getTourById(requestDto.getTourId());

        validateBookingRequest(tour, requestDto.getStartTime(), requestDto.getAdults(), requestDto.getChildren(), requestDto.getBaby());

        TourBookingPaymentOption paymentOption = parsePaymentOption(requestDto.getPaymentOption());
        validateAllowedPaymentOption(paymentOption, membershipStatusResponseDto.getAllowedPaymentOptions());

        double totalAmount = calculateTotalAmount(tour, requestDto.getAdults(), requestDto.getChildren(), requestDto.getBaby());
        double amountToPayNow = calculateAmountToPayNow(paymentOption, totalAmount, membershipSetting.getDepositPercent());

        consumeTourCapacity(tour, requestDto.getAdults(), requestDto.getChildren(), requestDto.getBaby());

        TourBooking tourBooking = new TourBooking();
        tourBooking.setStartTime(requestDto.getStartTime());
        tourBooking.setAdults(requestDto.getAdults());
        tourBooking.setChildren(requestDto.getChildren());
        tourBooking.setBaby(requestDto.getBaby());
        tourBooking.setAmount(totalAmount);
        tourBooking.setBookingStatus(BookingStatus.PENDING);
        tourBooking.setPaymentStatus(PaymentStatus.PENDING);
        tourBooking.setCreatedAt(LocalDateTime.now());
        tourBooking.setUpdatedAt(LocalDateTime.now());
        tourBooking.setTour(tour);
        tourBooking.setCustomer(customer);
        tourBooking.setReviewStatus(ReviewStatus.NOT_PROVIDED);
        tourBooking.setCode(generateCode());
        tourBooking.setPaymentOption(paymentOption);
        tourBooking.setPaidAmount(0d);
        tourBooking.setRemainingAmount(totalAmount);
        tourBooking.setDepositPercentApplied(paymentOption == TourBookingPaymentOption.DEPOSIT ? membershipSetting.getDepositPercent() : null);
        tourBooking.setVipApplied(membershipStatusResponseDto.getVip());
        tourBooking.setVipPriority(paymentOption == TourBookingPaymentOption.BOOK_FIRST);

        if (paymentOption == TourBookingPaymentOption.BOOK_FIRST) {
            tourBooking.setPaymentStatus(PaymentStatus.PENDING);
            tourBooking.setBookingStatus(BookingStatus.PENDING);
        }

        TourBooking savedTourBooking = tourBookingRepository.save(tourBooking);
        return toCreateResponse(savedTourBooking, amountToPayNow, paymentOption != TourBookingPaymentOption.BOOK_FIRST);
    }

    @Override
    @Transactional
    public UpdateStatusTourBookingResponseDto updateStatusTourBooking(Long tourBookingId, UpdateStatusTourBookingRequestDto requestDto) {
        TourBooking tourBooking = tourBookingRepository.findById(tourBookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Tour booking not found"));

        tourBooking.setBookingStatus(BookingStatus.valueOf(requestDto.getBookingStatus().toUpperCase()));
        tourBooking.setUpdatedAt(LocalDateTime.now());

        TourBooking savedTourBooking = tourBookingRepository.save(tourBooking);

        if (savedTourBooking.getBookingStatus() == BookingStatus.SUCCESS && savedTourBooking.getPaymentStatus() == PaymentStatus.SUCCESS) {
            membershipService.reevaluateCustomerMembership(savedTourBooking.getCustomer());
        }

        UpdateStatusTourBookingResponseDto responseDto = new UpdateStatusTourBookingResponseDto();
        responseDto.setId(savedTourBooking.getId());
        responseDto.setBookingStatus(savedTourBooking.getBookingStatus().toString());
        return responseDto;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto getAllTourBookings(int page, int limit, String tourName, Integer tourId) {
        Pageable pageable = PageRequest.of(page - 1, limit);

        Specification<TourBooking> spec = (root, query, cb) -> {
            Predicate predicate = cb.conjunction();

            if (tourName != null && !tourName.isEmpty()) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("tour").get("name")), "%" + tourName.toLowerCase() + "%"));
            }

            if (tourId != null) {
                predicate = cb.and(predicate, cb.equal(root.get("tour").get("id"), tourId));
            }

            return predicate;
        };

        Page<TourBooking> tourBookingPage = tourBookingRepository.findAll(spec, pageable);
        List<TourBooking> tourBookings = tourBookingPage.getContent();

        if (tourBookings.isEmpty()) {
            throw new ResourceNotFoundException("No tour bookings found");
        }

        List<GetAllTourBookingsResponseDto> responseDtoList = new ArrayList<>();
        for (TourBooking tourBooking : tourBookings) {
            responseDtoList.add(toAdminBookingResponse(tourBooking));
        }

        int skip = (page - 1) * limit;
        PageResponseDto<GetAllTourBookingsResponseDto> pageResponseDto = new PageResponseDto<>();
        pageResponseDto.setData(responseDtoList);
        pageResponseDto.setPage(page);
        pageResponseDto.setLimit(limit);
        pageResponseDto.setSkip(skip);
        pageResponseDto.setTotals(tourBookingPage.getTotalElements());
        return pageResponseDto;
    }

    @Override
    @Transactional
    public PageResponseDto getAllTourBookingsByUserId(Long userId, int page, int limit) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Customer customer = membershipService.getOrCreateCustomerForUser(user);

        Pageable pageable = PageRequest.of(page - 1, limit);
        Page<TourBooking> tourBookingPage = tourBookingRepository.findAllByCustomerId(customer.getId(), pageable);
        List<TourBooking> tourBookings = tourBookingPage.getContent();

        if (tourBookings.isEmpty()) {
            throw new ResourceNotFoundException("No tour bookings found");
        }

        List<GetAllTourBookingsByUserIdResponseDto> responseDtoList = new ArrayList<>();
        for (TourBooking tourBooking : tourBookings) {
            responseDtoList.add(toCustomerBookingResponse(tourBooking));
        }

        int skip = (page - 1) * limit;
        PageResponseDto<GetAllTourBookingsByUserIdResponseDto> pageResponseDto = new PageResponseDto<>();
        pageResponseDto.setData(responseDtoList);
        pageResponseDto.setPage(page);
        pageResponseDto.setLimit(limit);
        pageResponseDto.setSkip(skip);
        pageResponseDto.setTotals(tourBookingPage.getTotalElements());
        return pageResponseDto;
    }

    private Tour getTourById(Long tourId) {
        return tourRepository.findById(tourId)
                .orElseThrow(() -> new ResourceNotFoundException("Tour not found"));
    }

    private void validateBookingRequest(Tour tour, String startTime, int adults, int children, int baby) {
        if (startTime == null || startTime.isBlank()) {
            throw new MembershipOperationException("Start time is required");
        }

        if (adults < 0 || children < 0 || baby < 0) {
            throw new MembershipOperationException("Booking quantities are invalid");
        }

        if (adults + children + baby <= 0) {
            throw new MembershipOperationException("At least one passenger is required");
        }

        if (tour.getAdults() < adults || tour.getChildren() < children || tour.getBaby() < baby) {
            throw new MembershipOperationException("Tour does not have enough seats for this booking");
        }
    }

    private void consumeTourCapacity(Tour tour, int adults, int children, int baby) {
        tour.setAdults(tour.getAdults() - adults);
        tour.setChildren(tour.getChildren() - children);
        tour.setBaby(tour.getBaby() - baby);
        tour.setQuantityCustomerBooking(tour.getQuantityCustomerBooking() + adults + children + baby);
        tourRepository.save(tour);
    }

    private double calculateTotalAmount(Tour tour, int adults, int children, int baby) {
        double adultPrice = calculateNetPrice(tour.getPriceAdult(), tour.getDiscount());
        double childPrice = calculateNetPrice(tour.getPriceChild(), tour.getDiscount());
        double babyPrice = tour.getPriceBaby() != null && tour.getPriceBaby() == 0
                ? 0d
                : calculateNetPrice(tour.getPriceBaby(), tour.getDiscount());

        return (adults * adultPrice) + (children * childPrice) + (baby * babyPrice);
    }

    private double calculateNetPrice(Double basePrice, Double discount) {
        double safeBasePrice = basePrice == null ? 0d : basePrice;
        double safeDiscount = discount == null ? 0d : discount;
        return Math.max(safeBasePrice - safeDiscount, 0d);
    }

    private TourBookingPaymentOption parsePaymentOption(String paymentOption) {
        if (paymentOption == null || paymentOption.isBlank()) {
            throw new MembershipOperationException("Payment option is required");
        }

        try {
            return TourBookingPaymentOption.valueOf(paymentOption.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new MembershipOperationException("Payment option is invalid");
        }
    }

    private void validateAllowedPaymentOption(TourBookingPaymentOption paymentOption, List<String> allowedPaymentOptions) {
        if (!allowedPaymentOptions.contains(paymentOption.toString())) {
            if (paymentOption == TourBookingPaymentOption.BOOK_FIRST) {
                throw new MembershipOperationException("Only vip customers can choose BOOK_FIRST");
            }

            if (paymentOption == TourBookingPaymentOption.DEPOSIT) {
                throw new MembershipOperationException("Vip customers cannot choose DEPOSIT");
            }

            throw new MembershipOperationException("This payment option is not allowed");
        }
    }

    private TourBookingOptionQuoteResponseDto buildOptionQuote(TourBookingPaymentOption paymentOption, double totalAmount, Double depositPercent) {
        TourBookingOptionQuoteResponseDto responseDto = new TourBookingOptionQuoteResponseDto();
        responseDto.setPaymentOption(paymentOption.toString());
        responseDto.setAmountToPayNow(calculateAmountToPayNow(paymentOption, totalAmount, depositPercent));

        if (paymentOption == TourBookingPaymentOption.DEPOSIT) {
            responseDto.setRemainingAmount(totalAmount - responseDto.getAmountToPayNow());
        } else if (paymentOption == TourBookingPaymentOption.FULL) {
            responseDto.setRemainingAmount(0d);
        } else {
            responseDto.setRemainingAmount(totalAmount);
        }

        responseDto.setVipPriority(paymentOption == TourBookingPaymentOption.BOOK_FIRST);
        return responseDto;
    }

    private double calculateAmountToPayNow(TourBookingPaymentOption paymentOption, double totalAmount, Double depositPercent) {
        if (paymentOption == TourBookingPaymentOption.FULL) {
            return totalAmount;
        }

        if (paymentOption == TourBookingPaymentOption.DEPOSIT) {
            double safeDepositPercent = depositPercent == null ? 0d : depositPercent;
            return roundCurrency(totalAmount * safeDepositPercent / 100);
        }

        return 0d;
    }

    private double roundCurrency(double amount) {
        return Math.round(amount);
    }

    private BookingStatus parseBookingStatus(String value, BookingStatus defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        return BookingStatus.valueOf(value.trim().toUpperCase());
    }

    private PaymentStatus parsePaymentStatus(String value, PaymentStatus defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        return PaymentStatus.valueOf(value.trim().toUpperCase());
    }

    private CreateTourBookingResponseDto toCreateResponse(TourBooking tourBooking, double amountToPayNow, boolean paymentRequired) {
        CreateTourBookingResponseDto responseDto = new CreateTourBookingResponseDto();
        responseDto.setId(tourBooking.getId());
        responseDto.setStartTime(tourBooking.getStartTime());
        responseDto.setAdults(tourBooking.getAdults());
        responseDto.setChildren(tourBooking.getChildren());
        responseDto.setBaby(tourBooking.getBaby());
        responseDto.setAmount(tourBooking.getAmount());
        responseDto.setBookingStatus(tourBooking.getBookingStatus().toString());
        responseDto.setCreatedAt(tourBooking.getCreatedAt());
        responseDto.setTourId(tourBooking.getTour().getId());
        responseDto.setCustomerId(tourBooking.getCustomer().getId());
        responseDto.setPaymentStatus(tourBooking.getPaymentStatus().toString());
        responseDto.setCode(tourBooking.getCode());
        responseDto.setPaymentOption(tourBooking.getPaymentOption() != null ? tourBooking.getPaymentOption().toString() : null);
        responseDto.setPaidAmount(tourBooking.getPaidAmount());
        responseDto.setRemainingAmount(tourBooking.getRemainingAmount());
        responseDto.setDepositPercentApplied(tourBooking.getDepositPercentApplied());
        responseDto.setVipApplied(tourBooking.getVipApplied());
        responseDto.setVipPriority(tourBooking.getVipPriority());
        responseDto.setAmountToPayNow(amountToPayNow);
        responseDto.setPaymentRequired(paymentRequired);
        responseDto.setPaymentOrderInfo("BOOKING TOUR " + tourBooking.getId());
        return responseDto;
    }

    private GetAllTourBookingsResponseDto toAdminBookingResponse(TourBooking tourBooking) {
        GetAllTourBookingsResponseDto responseDto = new GetAllTourBookingsResponseDto();
        responseDto.setId(tourBooking.getId());
        responseDto.setAdults(tourBooking.getAdults());
        responseDto.setChild(tourBooking.getChildren());
        responseDto.setBaby(tourBooking.getBaby());
        responseDto.setAmount(tourBooking.getAmount());
        responseDto.setBookingStatus(tourBooking.getBookingStatus().toString());
        responseDto.setTourId(tourBooking.getTour().getId());
        responseDto.setTourName(tourBooking.getTour().getName());
        responseDto.setCustomerId(tourBooking.getCustomer().getId());
        responseDto.setCustomerName(tourBooking.getCustomer().getName());
        responseDto.setCreatedAt(tourBooking.getCreatedAt());
        responseDto.setUpdatedAt(tourBooking.getUpdatedAt());
        responseDto.setPaymentStatus(tourBooking.getPaymentStatus() != null ? tourBooking.getPaymentStatus().toString() : null);
        responseDto.setCode(tourBooking.getCode());
        responseDto.setPaymentOption(tourBooking.getPaymentOption() != null ? tourBooking.getPaymentOption().toString() : null);
        responseDto.setPaidAmount(tourBooking.getPaidAmount());
        responseDto.setRemainingAmount(tourBooking.getRemainingAmount());
        responseDto.setDepositPercentApplied(tourBooking.getDepositPercentApplied());
        responseDto.setVipApplied(tourBooking.getVipApplied());
        responseDto.setVipPriority(tourBooking.getVipPriority());
        responseDto.setStartTime(tourBooking.getStartTime());
        return responseDto;
    }

    private GetAllTourBookingsByUserIdResponseDto toCustomerBookingResponse(TourBooking tourBooking) {
        GetAllTourBookingsByUserIdResponseDto responseDto = new GetAllTourBookingsByUserIdResponseDto();
        responseDto.setId(tourBooking.getId());
        responseDto.setAdults(tourBooking.getAdults());
        responseDto.setChildren(tourBooking.getChildren());
        responseDto.setBaby(tourBooking.getBaby());
        responseDto.setAmount(tourBooking.getAmount());
        responseDto.setBookingStatus(tourBooking.getBookingStatus().toString());
        responseDto.setTourId(tourBooking.getTour().getId());
        responseDto.setTourName(tourBooking.getTour().getName());
        responseDto.setCustomerId(tourBooking.getCustomer().getId());
        responseDto.setCustomerName(tourBooking.getCustomer().getName());
        responseDto.setCreatedAt(tourBooking.getCreatedAt());
        responseDto.setUpdatedAt(tourBooking.getUpdatedAt());
        responseDto.setTourCode(tourBooking.getTour().getCode());
        responseDto.setThumbnail(tourBooking.getTour().getThumbnail());
        responseDto.setStartTime(tourBooking.getStartTime());
        responseDto.setPaymentStatus(tourBooking.getPaymentStatus() != null ? tourBooking.getPaymentStatus().toString() : null);
        responseDto.setCode(tourBooking.getCode());
        responseDto.setPaymentOption(tourBooking.getPaymentOption() != null ? tourBooking.getPaymentOption().toString() : null);
        responseDto.setPaidAmount(tourBooking.getPaidAmount());
        responseDto.setRemainingAmount(tourBooking.getRemainingAmount());
        responseDto.setDepositPercentApplied(tourBooking.getDepositPercentApplied());
        responseDto.setVipApplied(tourBooking.getVipApplied());
        responseDto.setVipPriority(tourBooking.getVipPriority());
        return responseDto;
    }

    private String generateCode() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return "BOOK-" + now.format(formatter);
    }
}
