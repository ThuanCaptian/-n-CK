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
import com.example.city_tours.entity.Customer;
import com.example.city_tours.entity.PassTicketListing;
import com.example.city_tours.entity.PassTicketOrder;
import com.example.city_tours.entity.TourBooking;
import com.example.city_tours.entity.Transaction;
import com.example.city_tours.entity.User;
import com.example.city_tours.enums.BookingStatus;
import com.example.city_tours.enums.PassTicketListingStatus;
import com.example.city_tours.enums.PassTicketOrderStatus;
import com.example.city_tours.enums.PaymentStatus;
import com.example.city_tours.enums.TransactionStatus;
import com.example.city_tours.exception.PassTicketOperationException;
import com.example.city_tours.exception.ResourceNotFoundException;
import com.example.city_tours.repository.CustomerRepository;
import com.example.city_tours.repository.PassTicketListingRepository;
import com.example.city_tours.repository.PassTicketOrderRepository;
import com.example.city_tours.repository.TourBookingRepository;
import com.example.city_tours.repository.TransactionRepository;
import com.example.city_tours.repository.UserRepository;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class PassTicketServiceImpl implements PassTicketService {

    private static final List<PassTicketListingStatus> ACTIVE_LISTING_STATUSES = Arrays.asList(
            PassTicketListingStatus.LISTED,
            PassTicketListingStatus.RESERVED
    );

    private static final List<DateTimeFormatter> DATE_TIME_FORMATTERS = Arrays.asList(
            DateTimeFormatter.ofPattern("HH:mm:ss - dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("HH:mm:ss - d/M/yyyy"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ISO_LOCAL_DATE_TIME
    );

    private static final List<DateTimeFormatter> DATE_FORMATTERS = Arrays.asList(
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("d/M/yyyy"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ISO_LOCAL_DATE
    );

    private final PassTicketListingRepository passTicketListingRepository;
    private final PassTicketOrderRepository passTicketOrderRepository;
    private final TourBookingRepository tourBookingRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;

    @Override
    @Transactional
    public CreatePassTicketListingResponseDto createListing(String username, CreatePassTicketListingRequestDto requestDto) {
        Customer seller = getCustomerByUsername(username);
        TourBooking booking = getTourBooking(requestDto.getTourBookingId());

        validateBookingOwnership(booking, seller);
        ensureBookingEligibleForListing(booking, seller);

        PassTicketListing listing = new PassTicketListing();
        listing.setCode(generateCode("PTL"));
        listing.setStatus(PassTicketListingStatus.LISTED);
        listing.setOriginalAmount(booking.getAmount());
        listing.setPassAmount(calculatePassAmount(booking.getAmount()));
        listing.setPassRate(0.7);
        listing.setStartTimeSnapshot(booking.getStartTime());
        listing.setBookingCodeSnapshot(booking.getCode());
        listing.setTourNameSnapshot(booking.getTour().getName());
        listing.setTourCodeSnapshot(booking.getTour().getCode());
        listing.setThumbnailSnapshot(booking.getTour().getThumbnail());
        listing.setAdults(booking.getAdults());
        listing.setChildren(booking.getChildren());
        listing.setBaby(booking.getBaby());
        listing.setNote(requestDto.getNote());
        listing.setCreatedAt(LocalDateTime.now());
        listing.setUpdatedAt(LocalDateTime.now());
        listing.setTourBooking(booking);
        listing.setSellerCustomer(seller);

        PassTicketListing savedListing = passTicketListingRepository.save(listing);
        return toCreateListingResponse(savedListing);
    }

    @Override
    @Transactional
    public PageResponseDto<GetPassTicketListingResponseDto> getPublicListings(int page, int limit, String search, String startDate) {
        Pageable pageable = PageRequest.of(page - 1, limit);
        Specification<PassTicketListing> spec = (root, query, cb) -> {
            Predicate predicate = cb.equal(root.get("status"), PassTicketListingStatus.LISTED);

            if (search != null && !search.isBlank()) {
                String searchTerm = "%" + search.toLowerCase() + "%";
                predicate = cb.and(predicate, cb.or(
                        cb.like(cb.lower(root.get("code")), searchTerm),
                        cb.like(cb.lower(root.get("tourNameSnapshot")), searchTerm),
                        cb.like(cb.lower(root.get("tourCodeSnapshot")), searchTerm)
                ));
            }

            if (startDate != null && !startDate.isBlank()) {
                predicate = cb.and(predicate, cb.like(root.get("startTimeSnapshot"), "%" + startDate + "%"));
            }

            return predicate;
        };

        Page<PassTicketListing> listingPage = passTicketListingRepository.findAll(spec, pageable);
        List<GetPassTicketListingResponseDto> responseList = listingPage.getContent()
                .stream()
                .map(this::refreshAndMapListing)
                .filter(Objects::nonNull)
                .filter(item -> PassTicketListingStatus.LISTED.toString().equals(item.getStatus()))
                .collect(Collectors.toList());

        return buildPageResponse(page, limit, listingPage.getTotalElements(), responseList);
    }

    @Override
    @Transactional
    public GetPassTicketListingResponseDto getPublicListingDetail(Long listingId) {
        PassTicketListing listing = getListing(listingId);
        refreshListingLifecycle(listing);

        if (listing.getStatus() == PassTicketListingStatus.HIDDEN || listing.getStatus() == PassTicketListingStatus.CANCELLED) {
            throw new ResourceNotFoundException("Pass ticket listing not found");
        }

        return toListingResponse(listing);
    }

    @Override
    @Transactional
    public PageResponseDto<GetPassTicketListingResponseDto> getMyListings(String username, int page, int limit, String status) {
        Customer customer = getCustomerByUsername(username);
        Pageable pageable = PageRequest.of(page - 1, limit);

        Specification<PassTicketListing> spec = (root, query, cb) -> {
            Predicate predicate = cb.equal(root.get("sellerCustomer").get("id"), customer.getId());

            if (status != null && !status.isBlank()) {
                predicate = cb.and(predicate, cb.equal(root.get("status"), PassTicketListingStatus.valueOf(status.toUpperCase())));
            }

            return predicate;
        };

        Page<PassTicketListing> listingPage = passTicketListingRepository.findAll(spec, pageable);
        List<GetPassTicketListingResponseDto> responseList = listingPage.getContent()
                .stream()
                .map(this::refreshAndMapListing)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return buildPageResponse(page, limit, listingPage.getTotalElements(), responseList);
    }

    @Override
    @Transactional
    public PageResponseDto<GetEligiblePassTicketBookingResponseDto> getEligibleBookings(String username, int page, int limit, String search) {
        Customer customer = getCustomerByUsername(username);
        List<TourBooking> bookings = tourBookingRepository.findByCustomerId(customer.getId());

        List<GetEligiblePassTicketBookingResponseDto> eligibleBookings = bookings.stream()
                .sorted(Comparator.comparing(TourBooking::getCreatedAt).reversed())
                .filter(booking -> matchesBookingSearch(booking, search))
                .map(booking -> toEligibleBookingResponse(booking, customer))
                .collect(Collectors.toList());

        Page<GetEligiblePassTicketBookingResponseDto> bookingPage = paginateInMemory(eligibleBookings, page, limit);
        return buildPageResponse(page, limit, eligibleBookings.size(), bookingPage.getContent());
    }

    @Override
    @Transactional
    public UpdatePassTicketListingStatusResponseDto cancelListing(String username, Long listingId) {
        Customer customer = getCustomerByUsername(username);
        PassTicketListing listing = passTicketListingRepository.findByIdForUpdate(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Pass ticket listing not found"));

        refreshListingLifecycle(listing);

        if (!listing.getSellerCustomer().getId().equals(customer.getId())) {
            throw new PassTicketOperationException("You can only cancel your own pass ticket listing");
        }

        if (listing.getStatus() != PassTicketListingStatus.LISTED) {
            throw new PassTicketOperationException("Only listed pass ticket listings can be cancelled");
        }

        listing.setStatus(PassTicketListingStatus.CANCELLED);
        listing.setCancelledAt(LocalDateTime.now());
        listing.setReservedUntil(null);
        listing.setUpdatedAt(LocalDateTime.now());
        passTicketListingRepository.save(listing);

        UpdatePassTicketListingStatusResponseDto responseDto = new UpdatePassTicketListingStatusResponseDto();
        responseDto.setId(listing.getId());
        responseDto.setStatus(listing.getStatus().toString());
        return responseDto;
    }

    @Override
    @Transactional
    public CreatePassTicketOrderResponseDto createOrder(String username, CreatePassTicketOrderRequestDto requestDto) {
        Customer buyer = getCustomerByUsername(username);
        PassTicketListing listing = passTicketListingRepository.findByIdForUpdate(requestDto.getListingId())
                .orElseThrow(() -> new ResourceNotFoundException("Pass ticket listing not found"));

        refreshListingLifecycle(listing);

        if (listing.getSellerCustomer().getId().equals(buyer.getId())) {
            throw new PassTicketOperationException("You cannot buy your own pass ticket");
        }

        if (listing.getStatus() == PassTicketListingStatus.RESERVED
                && listing.getReservedUntil() != null
                && listing.getReservedUntil().isAfter(LocalDateTime.now())) {
            List<PassTicketOrder> pendingOrders = passTicketOrderRepository.findByListingIdAndStatus(listing.getId(), PassTicketOrderStatus.PENDING_PAYMENT);
            Optional<PassTicketOrder> existingOrder = pendingOrders.stream()
                    .filter(order -> order.getBuyerCustomer().getId().equals(buyer.getId()))
                    .findFirst();

            if (existingOrder.isPresent()) {
                return toCreateOrderResponse(existingOrder.get());
            }

            throw new PassTicketOperationException("This pass ticket is being processed by another buyer");
        }

        if (listing.getStatus() != PassTicketListingStatus.LISTED) {
            throw new PassTicketOperationException("This pass ticket is no longer available");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiredAt = now.plusMinutes(15);

        PassTicketOrder order = new PassTicketOrder();
        order.setCode(generateCode("PTO"));
        order.setStatus(PassTicketOrderStatus.PENDING_PAYMENT);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setOriginalAmount(listing.getOriginalAmount());
        order.setPassAmount(listing.getPassAmount());
        order.setPaymentMethod("VNPAY");
        order.setOrderInfo("PASS TICKET ORDER " + listing.getCode());
        order.setPaymentExpiredAt(expiredAt);
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        order.setListing(listing);
        order.setSellerCustomer(listing.getSellerCustomer());
        order.setBuyerCustomer(buyer);

        PassTicketOrder savedOrder = passTicketOrderRepository.save(order);

        listing.setStatus(PassTicketListingStatus.RESERVED);
        listing.setReservedUntil(expiredAt);
        listing.setUpdatedAt(now);
        passTicketListingRepository.save(listing);

        return toCreateOrderResponse(savedOrder);
    }

    @Override
    @Transactional
    public ConfirmPassTicketOrderResponseDto confirmOrder(String username, Long orderId, ConfirmPassTicketOrderRequestDto requestDto) {
        Customer buyer = getCustomerByUsername(username);
        PassTicketOrder order = passTicketOrderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Pass ticket order not found"));
        PassTicketListing listing = passTicketListingRepository.findByIdForUpdate(order.getListing().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Pass ticket listing not found"));

        if (!order.getBuyerCustomer().getId().equals(buyer.getId())) {
            throw new PassTicketOperationException("You can only confirm your own pass ticket order");
        }

        refreshListingLifecycle(listing);

        if (order.getStatus() == PassTicketOrderStatus.COMPLETED) {
            return toConfirmOrderResponse(order, listing);
        }

        if (order.getStatus() == PassTicketOrderStatus.CANCELLED || order.getStatus() == PassTicketOrderStatus.EXPIRED) {
            throw new PassTicketOperationException("This pass ticket order can no longer be confirmed");
        }

        if (order.getPaymentExpiredAt() != null && order.getPaymentExpiredAt().isBefore(LocalDateTime.now())) {
            markOrderAsExpired(order, listing);
            throw new PassTicketOperationException("This pass ticket order has expired");
        }

        boolean paymentSuccess = "00".equals(requestDto.getResponseCode()) && "00".equals(requestDto.getTransactionStatus());

        order.setTransactionCode(requestDto.getTransactionCode());
        order.setBankCode(requestDto.getBankCode());
        order.setBankTranNo(requestDto.getBankTranNo());
        order.setCardType(requestDto.getCardType());
        order.setResponseCode(requestDto.getResponseCode());
        order.setOrderInfo(requestDto.getOrderInfo());
        order.setPayDate(requestDto.getPayDate());
        order.setUpdatedAt(LocalDateTime.now());

        if (paymentSuccess) {
            completeOrder(order, listing);
            createTransactionIfNeeded(order, requestDto, buyer.getUser(), true);
        } else {
            order.setStatus(PassTicketOrderStatus.FAILED);
            order.setPaymentStatus(PaymentStatus.FAILED);
            order.setCancelledAt(LocalDateTime.now());
            passTicketOrderRepository.save(order);

            releaseListingFromReserved(listing);
            createTransactionIfNeeded(order, requestDto, buyer.getUser(), false);
        }

        return toConfirmOrderResponse(order, listing);
    }

    @Override
    @Transactional
    public PageResponseDto<GetPassTicketListingResponseDto> getAdminListings(int page, int limit, String search, String status, String seller, String buyer, String startDate) {
        Pageable pageable = PageRequest.of(page - 1, limit);
        Specification<PassTicketListing> spec = (root, query, cb) -> {
            Predicate predicate = cb.conjunction();

            if (search != null && !search.isBlank()) {
                String searchTerm = "%" + search.toLowerCase() + "%";
                predicate = cb.and(predicate, cb.or(
                        cb.like(cb.lower(root.get("code")), searchTerm),
                        cb.like(cb.lower(root.get("tourNameSnapshot")), searchTerm),
                        cb.like(cb.lower(root.get("tourCodeSnapshot")), searchTerm),
                        cb.like(cb.lower(root.get("bookingCodeSnapshot")), searchTerm)
                ));
            }

            if (status != null && !status.isBlank()) {
                predicate = cb.and(predicate, cb.equal(root.get("status"), PassTicketListingStatus.valueOf(status.toUpperCase())));
            }

            if (seller != null && !seller.isBlank()) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.join("sellerCustomer", JoinType.LEFT).get("name")), "%" + seller.toLowerCase() + "%"));
            }

            if (buyer != null && !buyer.isBlank()) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.join("buyerCustomer", JoinType.LEFT).get("name")), "%" + buyer.toLowerCase() + "%"));
            }

            if (startDate != null && !startDate.isBlank()) {
                predicate = cb.and(predicate, cb.like(root.get("startTimeSnapshot"), "%" + startDate + "%"));
            }

            return predicate;
        };

        Page<PassTicketListing> listingPage = passTicketListingRepository.findAll(spec, pageable);
        List<GetPassTicketListingResponseDto> responseList = listingPage.getContent()
                .stream()
                .map(this::refreshAndMapListing)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return buildPageResponse(page, limit, listingPage.getTotalElements(), responseList);
    }

    @Override
    @Transactional
    public GetPassTicketListingResponseDto getAdminListingDetail(Long listingId) {
        PassTicketListing listing = getListing(listingId);
        refreshListingLifecycle(listing);
        return toListingResponse(listing);
    }

    @Override
    @Transactional
    public UpdatePassTicketListingStatusResponseDto adminUpdateListingStatus(Long listingId, UpdatePassTicketListingStatusRequestDto requestDto) {
        PassTicketListing listing = passTicketListingRepository.findByIdForUpdate(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Pass ticket listing not found"));
        refreshListingLifecycle(listing);

        PassTicketListingStatus targetStatus = parseListingStatus(requestDto.getStatus());

        if (listing.getStatus() == PassTicketListingStatus.SOLD && targetStatus != PassTicketListingStatus.SOLD) {
            throw new PassTicketOperationException("A sold pass ticket listing can not be changed");
        }

        if (targetStatus == PassTicketListingStatus.HIDDEN
                || targetStatus == PassTicketListingStatus.CANCELLED
                || targetStatus == PassTicketListingStatus.EXPIRED) {
            listing.setStatus(targetStatus);
            listing.setReservedUntil(null);
            listing.setUpdatedAt(LocalDateTime.now());
            if (targetStatus == PassTicketListingStatus.CANCELLED) {
                listing.setCancelledAt(LocalDateTime.now());
            }
            expirePendingOrders(listing.getId(), targetStatus == PassTicketListingStatus.EXPIRED ? PassTicketOrderStatus.EXPIRED : PassTicketOrderStatus.CANCELLED);
        } else if (targetStatus == PassTicketListingStatus.LISTED) {
            ensureBookingStillEligibleForRelist(listing);
            listing.setStatus(PassTicketListingStatus.LISTED);
            listing.setReservedUntil(null);
            listing.setUpdatedAt(LocalDateTime.now());
        } else {
            throw new PassTicketOperationException("This listing status is not allowed for admin update");
        }

        passTicketListingRepository.save(listing);

        UpdatePassTicketListingStatusResponseDto responseDto = new UpdatePassTicketListingStatusResponseDto();
        responseDto.setId(listing.getId());
        responseDto.setStatus(listing.getStatus().toString());
        return responseDto;
    }

    @Override
    @Transactional
    public PageResponseDto<GetPassTicketOrderResponseDto> getAdminOrders(int page, int limit, String status, String seller, String buyer, Long listingId) {
        Pageable pageable = PageRequest.of(page - 1, limit);
        Specification<PassTicketOrder> spec = (root, query, cb) -> {
            Predicate predicate = cb.conjunction();

            if (status != null && !status.isBlank()) {
                predicate = cb.and(predicate, cb.equal(root.get("status"), PassTicketOrderStatus.valueOf(status.toUpperCase())));
            }

            if (seller != null && !seller.isBlank()) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.join("sellerCustomer", JoinType.LEFT).get("name")), "%" + seller.toLowerCase() + "%"));
            }

            if (buyer != null && !buyer.isBlank()) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.join("buyerCustomer", JoinType.LEFT).get("name")), "%" + buyer.toLowerCase() + "%"));
            }

            if (listingId != null) {
                predicate = cb.and(predicate, cb.equal(root.get("listing").get("id"), listingId));
            }

            return predicate;
        };

        Page<PassTicketOrder> orderPage = passTicketOrderRepository.findAll(spec, pageable);
        List<GetPassTicketOrderResponseDto> responseList = orderPage.getContent()
                .stream()
                .map(this::toOrderResponse)
                .collect(Collectors.toList());

        return buildPageResponse(page, limit, orderPage.getTotalElements(), responseList);
    }

    @Override
    @Transactional
    public UpdatePassTicketOrderStatusResponseDto adminUpdateOrderStatus(Long orderId, UpdatePassTicketOrderStatusRequestDto requestDto) {
        PassTicketOrder order = passTicketOrderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Pass ticket order not found"));
        PassTicketListing listing = passTicketListingRepository.findByIdForUpdate(order.getListing().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Pass ticket listing not found"));

        PassTicketOrderStatus targetStatus = parseOrderStatus(requestDto.getStatus());

        if (order.getStatus() == PassTicketOrderStatus.COMPLETED && targetStatus != PassTicketOrderStatus.COMPLETED) {
            throw new PassTicketOperationException("A completed pass ticket order can not be changed");
        }

        if (targetStatus == PassTicketOrderStatus.COMPLETED) {
            completeOrder(order, listing);
        } else if (targetStatus == PassTicketOrderStatus.CANCELLED
                || targetStatus == PassTicketOrderStatus.FAILED
                || targetStatus == PassTicketOrderStatus.EXPIRED) {
            order.setStatus(targetStatus);
            order.setPaymentStatus(targetStatus == PassTicketOrderStatus.FAILED ? PaymentStatus.FAILED : PaymentStatus.PENDING);
            order.setUpdatedAt(LocalDateTime.now());
            if (targetStatus == PassTicketOrderStatus.CANCELLED) {
                order.setCancelledAt(LocalDateTime.now());
            }
            if (targetStatus == PassTicketOrderStatus.EXPIRED) {
                order.setExpiredAt(LocalDateTime.now());
            }
            passTicketOrderRepository.save(order);
            releaseListingFromReserved(listing);
        } else {
            throw new PassTicketOperationException("This pass ticket order status is not supported");
        }

        UpdatePassTicketOrderStatusResponseDto responseDto = new UpdatePassTicketOrderStatusResponseDto();
        responseDto.setId(order.getId());
        responseDto.setStatus(order.getStatus().toString());
        return responseDto;
    }

    @Override
    public PassTicketStatisticsResponseDto getStatistics() {
        List<PassTicketListing> listings = passTicketListingRepository.findAll();
        List<PassTicketOrder> orders = passTicketOrderRepository.findAll();

        PassTicketStatisticsResponseDto responseDto = new PassTicketStatisticsResponseDto();
        responseDto.setTotalListings(listings.size());
        responseDto.setListedListings(countListingsByStatus(listings, PassTicketListingStatus.LISTED));
        responseDto.setSoldListings(countListingsByStatus(listings, PassTicketListingStatus.SOLD));
        responseDto.setHiddenListings(countListingsByStatus(listings, PassTicketListingStatus.HIDDEN));
        responseDto.setTotalOrders(orders.size());
        responseDto.setCompletedOrders(countOrdersByStatus(orders, PassTicketOrderStatus.COMPLETED));
        responseDto.setRevenue(
                orders.stream()
                        .filter(order -> order.getStatus() == PassTicketOrderStatus.COMPLETED)
                        .map(PassTicketOrder::getPassAmount)
                        .filter(Objects::nonNull)
                        .reduce(0.0, Double::sum)
        );
        return responseDto;
    }

    private void createTransactionIfNeeded(PassTicketOrder order, ConfirmPassTicketOrderRequestDto requestDto, User user, boolean success) {
        if (requestDto.getTransactionCode() == null || requestDto.getTransactionCode().isBlank()) {
            return;
        }

        if (transactionRepository.existsByCode(requestDto.getTransactionCode())) {
            return;
        }

        Transaction transaction = new Transaction();
        transaction.setCode(requestDto.getTransactionCode());
        transaction.setType("Pass ticket");
        transaction.setBankCode(requestDto.getBankCode());
        transaction.setBankTranNo(requestDto.getBankTranNo());
        transaction.setCardType(requestDto.getCardType());
        transaction.setAmount(requestDto.getAmount());
        transaction.setContent(
                requestDto.getOrderInfo() == null || requestDto.getOrderInfo().isBlank()
                        ? order.getOrderInfo()
                        : requestDto.getOrderInfo()
        );
        transaction.setPayDate(requestDto.getPayDate());
        transaction.setPaymentStatus(success ? PaymentStatus.SUCCESS : PaymentStatus.FAILED);
        transaction.setTransactionStatus(success ? TransactionStatus.COMPLETED : TransactionStatus.FAILED);
        transaction.setCreatedAt(LocalDateTime.now());
        transaction.setUpdatedAt(LocalDateTime.now());
        transaction.setUser(user);
        transactionRepository.save(transaction);
    }

    private void completeOrder(PassTicketOrder order, PassTicketListing listing) {
        if (listing.getStatus() != PassTicketListingStatus.RESERVED && listing.getStatus() != PassTicketListingStatus.SOLD) {
            throw new PassTicketOperationException("This pass ticket listing is no longer reserved for payment");
        }

        Customer buyer = order.getBuyerCustomer();
        TourBooking booking = listing.getTourBooking();

        booking.setCustomer(buyer);
        tourBookingRepository.save(booking);

        order.setStatus(PassTicketOrderStatus.COMPLETED);
        order.setPaymentStatus(PaymentStatus.SUCCESS);
        order.setPaidAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        passTicketOrderRepository.save(order);

        listing.setStatus(PassTicketListingStatus.SOLD);
        listing.setBuyerCustomer(buyer);
        listing.setReservedUntil(null);
        listing.setSoldAt(LocalDateTime.now());
        listing.setUpdatedAt(LocalDateTime.now());
        passTicketListingRepository.save(listing);

        if (buyer.getUser() != null && buyer.getUser().getEmail() != null) {
            EmailService.sendBookingDetailsEmail(buyer.getUser().getEmail(), booking);
        }
    }

    private void ensureBookingStillEligibleForRelist(PassTicketListing listing) {
        TourBooking booking = listing.getTourBooking();
        validateBookingOwnership(booking, listing.getSellerCustomer());
        String reason = evaluateBookingEligibility(booking, listing.getSellerCustomer(), listing.getId());
        if (reason != null) {
            throw new PassTicketOperationException(reason);
        }
    }

    private void markOrderAsExpired(PassTicketOrder order, PassTicketListing listing) {
        order.setStatus(PassTicketOrderStatus.EXPIRED);
        order.setExpiredAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        passTicketOrderRepository.save(order);
        releaseListingFromReserved(listing);
    }

    private void releaseListingFromReserved(PassTicketListing listing) {
        refreshListingLifecycle(listing);

        if (listing.getStatus() != PassTicketListingStatus.RESERVED) {
            return;
        }

        LocalDateTime startAt = parseDateTime(listing.getStartTimeSnapshot());
        listing.setReservedUntil(null);
        listing.setUpdatedAt(LocalDateTime.now());

        if (startAt != null && !startAt.isAfter(LocalDateTime.now())) {
            listing.setStatus(PassTicketListingStatus.EXPIRED);
        } else {
            listing.setStatus(PassTicketListingStatus.LISTED);
        }

        passTicketListingRepository.save(listing);
    }

    private GetEligiblePassTicketBookingResponseDto toEligibleBookingResponse(TourBooking booking, Customer seller) {
        PassTicketListing latestListing = getLatestListing(booking.getId());
        String reason = evaluateBookingEligibility(booking, seller, latestListing == null ? null : latestListing.getId());

        GetEligiblePassTicketBookingResponseDto responseDto = new GetEligiblePassTicketBookingResponseDto();
        responseDto.setBookingId(booking.getId());
        responseDto.setBookingCode(booking.getCode());
        responseDto.setTourId(booking.getTour().getId());
        responseDto.setTourName(booking.getTour().getName());
        responseDto.setTourCode(booking.getTour().getCode());
        responseDto.setThumbnail(booking.getTour().getThumbnail());
        responseDto.setAdults(booking.getAdults());
        responseDto.setChildren(booking.getChildren());
        responseDto.setBaby(booking.getBaby());
        responseDto.setOriginalAmount(booking.getAmount());
        responseDto.setPassAmount(calculatePassAmount(booking.getAmount()));
        responseDto.setStartTime(booking.getStartTime());
        responseDto.setEligible(reason == null);
        responseDto.setReason(reason);
        responseDto.setActiveListingId(
                latestListing != null && ACTIVE_LISTING_STATUSES.contains(latestListing.getStatus())
                        ? latestListing.getId()
                        : null
        );
        return responseDto;
    }

    private GetPassTicketListingResponseDto refreshAndMapListing(PassTicketListing listing) {
        refreshListingLifecycle(listing);
        return toListingResponse(listing);
    }

    private GetPassTicketListingResponseDto toListingResponse(PassTicketListing listing) {
        GetPassTicketListingResponseDto responseDto = new GetPassTicketListingResponseDto();
        responseDto.setId(listing.getId());
        responseDto.setCode(listing.getCode());
        responseDto.setTourBookingId(listing.getTourBooking().getId());
        responseDto.setBookingCode(listing.getBookingCodeSnapshot());
        responseDto.setStatus(listing.getStatus().toString());
        responseDto.setOriginalAmount(listing.getOriginalAmount());
        responseDto.setPassAmount(listing.getPassAmount());
        responseDto.setPassRate(listing.getPassRate());
        responseDto.setStartTime(listing.getStartTimeSnapshot());
        responseDto.setTourName(listing.getTourNameSnapshot());
        responseDto.setTourCode(listing.getTourCodeSnapshot());
        responseDto.setThumbnail(listing.getThumbnailSnapshot());
        responseDto.setAdults(listing.getAdults());
        responseDto.setChildren(listing.getChildren());
        responseDto.setBaby(listing.getBaby());
        responseDto.setNote(listing.getNote());
        responseDto.setSellerCustomerId(listing.getSellerCustomer().getId());
        responseDto.setSellerName(resolveCustomerName(listing.getSellerCustomer()));
        responseDto.setBuyerCustomerId(listing.getBuyerCustomer() != null ? listing.getBuyerCustomer().getId() : null);
        responseDto.setBuyerName(listing.getBuyerCustomer() != null ? resolveCustomerName(listing.getBuyerCustomer()) : null);
        responseDto.setReservedUntil(listing.getReservedUntil());
        responseDto.setCreatedAt(listing.getCreatedAt());
        responseDto.setUpdatedAt(listing.getUpdatedAt());
        responseDto.setCancelledAt(listing.getCancelledAt());
        responseDto.setSoldAt(listing.getSoldAt());
        return responseDto;
    }

    private GetPassTicketOrderResponseDto toOrderResponse(PassTicketOrder order) {
        GetPassTicketOrderResponseDto responseDto = new GetPassTicketOrderResponseDto();
        responseDto.setId(order.getId());
        responseDto.setCode(order.getCode());
        responseDto.setListingId(order.getListing().getId());
        responseDto.setListingCode(order.getListing().getCode());
        responseDto.setListingStatus(order.getListing().getStatus().toString());
        responseDto.setOrderStatus(order.getStatus().toString());
        responseDto.setPaymentStatus(order.getPaymentStatus().toString());
        responseDto.setOriginalAmount(order.getOriginalAmount());
        responseDto.setPassAmount(order.getPassAmount());
        responseDto.setSellerCustomerId(order.getSellerCustomer().getId());
        responseDto.setSellerName(resolveCustomerName(order.getSellerCustomer()));
        responseDto.setBuyerCustomerId(order.getBuyerCustomer().getId());
        responseDto.setBuyerName(resolveCustomerName(order.getBuyerCustomer()));
        responseDto.setPaymentMethod(order.getPaymentMethod());
        responseDto.setTransactionCode(order.getTransactionCode());
        responseDto.setBankCode(order.getBankCode());
        responseDto.setBankTranNo(order.getBankTranNo());
        responseDto.setCardType(order.getCardType());
        responseDto.setOrderInfo(order.getOrderInfo());
        responseDto.setPayDate(order.getPayDate());
        responseDto.setPaymentExpiredAt(order.getPaymentExpiredAt());
        responseDto.setCreatedAt(order.getCreatedAt());
        responseDto.setUpdatedAt(order.getUpdatedAt());
        responseDto.setPaidAt(order.getPaidAt());
        return responseDto;
    }

    private CreatePassTicketListingResponseDto toCreateListingResponse(PassTicketListing listing) {
        CreatePassTicketListingResponseDto responseDto = new CreatePassTicketListingResponseDto();
        responseDto.setId(listing.getId());
        responseDto.setCode(listing.getCode());
        responseDto.setTourBookingId(listing.getTourBooking().getId());
        responseDto.setStatus(listing.getStatus().toString());
        responseDto.setOriginalAmount(listing.getOriginalAmount());
        responseDto.setPassAmount(listing.getPassAmount());
        responseDto.setPassRate(listing.getPassRate());
        responseDto.setStartTime(listing.getStartTimeSnapshot());
        responseDto.setBookingCode(listing.getBookingCodeSnapshot());
        responseDto.setTourName(listing.getTourNameSnapshot());
        responseDto.setTourCode(listing.getTourCodeSnapshot());
        responseDto.setThumbnail(listing.getThumbnailSnapshot());
        responseDto.setAdults(listing.getAdults());
        responseDto.setChildren(listing.getChildren());
        responseDto.setBaby(listing.getBaby());
        responseDto.setNote(listing.getNote());
        responseDto.setCreatedAt(listing.getCreatedAt());
        return responseDto;
    }

    private CreatePassTicketOrderResponseDto toCreateOrderResponse(PassTicketOrder order) {
        CreatePassTicketOrderResponseDto responseDto = new CreatePassTicketOrderResponseDto();
        responseDto.setId(order.getId());
        responseDto.setCode(order.getCode());
        responseDto.setListingId(order.getListing().getId());
        responseDto.setStatus(order.getStatus().toString());
        responseDto.setPaymentStatus(order.getPaymentStatus().toString());
        responseDto.setOriginalAmount(order.getOriginalAmount());
        responseDto.setPassAmount(order.getPassAmount());
        responseDto.setPaymentMethod(order.getPaymentMethod());
        responseDto.setOrderInfo(order.getOrderInfo());
        responseDto.setPaymentExpiredAt(order.getPaymentExpiredAt());
        responseDto.setCreatedAt(order.getCreatedAt());
        return responseDto;
    }

    private ConfirmPassTicketOrderResponseDto toConfirmOrderResponse(PassTicketOrder order, PassTicketListing listing) {
        ConfirmPassTicketOrderResponseDto responseDto = new ConfirmPassTicketOrderResponseDto();
        responseDto.setId(order.getId());
        responseDto.setCode(order.getCode());
        responseDto.setListingId(listing.getId());
        responseDto.setOrderStatus(order.getStatus().toString());
        responseDto.setListingStatus(listing.getStatus().toString());
        responseDto.setPaymentStatus(order.getPaymentStatus().toString());
        responseDto.setTransactionCode(order.getTransactionCode());
        responseDto.setPaidAt(order.getPaidAt());
        return responseDto;
    }

    private void ensureBookingEligibleForListing(TourBooking booking, Customer seller) {
        String reason = evaluateBookingEligibility(booking, seller, null);
        if (reason != null) {
            throw new PassTicketOperationException(reason);
        }
    }

    private String evaluateBookingEligibility(TourBooking booking, Customer seller, Long currentListingId) {
        if (booking.getCustomer() == null || !booking.getCustomer().getId().equals(seller.getId())) {
            return "This booking does not belong to the current user";
        }

        if (booking.getBookingStatus() != BookingStatus.SUCCESS) {
            return "Only successful bookings can be listed on the pass ticket marketplace";
        }

        if (booking.getPaymentStatus() != PaymentStatus.SUCCESS) {
            return "Only fully paid bookings can be listed on the pass ticket marketplace";
        }

        LocalDateTime startAt = parseDateTime(booking.getStartTime());
        if (startAt == null) {
            return "The booking start time is invalid";
        }

        if (!startAt.isAfter(LocalDateTime.now())) {
            return "The booking has already started or has already been used";
        }

        long remainingHours = Duration.between(LocalDateTime.now(), startAt).toHours();
        if (remainingHours > 48) {
            return "The booking can only be passed within 48 hours before departure";
        }

        List<PassTicketListing> listingHistory = passTicketListingRepository.findByTourBookingIdOrderByCreatedAtDesc(booking.getId());
        for (PassTicketListing listing : listingHistory) {
            refreshListingLifecycle(listing);
            if (currentListingId != null && listing.getId().equals(currentListingId)) {
                continue;
            }
            if (ACTIVE_LISTING_STATUSES.contains(listing.getStatus())) {
                return "This booking already has an active pass ticket listing";
            }
        }

        return null;
    }

    private void validateBookingOwnership(TourBooking booking, Customer customer) {
        if (booking.getCustomer() == null || !booking.getCustomer().getId().equals(customer.getId())) {
            throw new PassTicketOperationException("This booking does not belong to the current user");
        }
    }

    private PassTicketListing getListing(Long listingId) {
        return passTicketListingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Pass ticket listing not found"));
    }

    private PassTicketListing getLatestListing(Long bookingId) {
        List<PassTicketListing> listings = passTicketListingRepository.findByTourBookingIdOrderByCreatedAtDesc(bookingId);
        return listings.isEmpty() ? null : listings.get(0);
    }

    private TourBooking getTourBooking(Long bookingId) {
        return tourBookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Tour booking not found"));
    }

    private Customer getCustomerByUsername(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new ResourceNotFoundException("User not found");
        }

        Customer customer = customerRepository.findByUserId(user.getId());
        if (customer == null) {
            customer = new Customer();
            customer.setUser(user);
            customer.setName(
                    user.getFullName() != null && !user.getFullName().isBlank()
                            ? user.getFullName()
                            : user.getUsername()
            );
            customer.setCreatedAt(LocalDateTime.now());
            customer.setUpdatedAt(LocalDateTime.now());

            customer = customerRepository.save(customer);
            user.setCustomer(customer);
        }

        return customer;
    }

    private String resolveCustomerName(Customer customer) {
        if (customer == null) {
            return null;
        }
        if (customer.getName() != null && !customer.getName().isBlank()) {
            return customer.getName();
        }
        if (customer.getUser() != null && customer.getUser().getFullName() != null && !customer.getUser().getFullName().isBlank()) {
            return customer.getUser().getFullName();
        }
        return customer.getUser() != null ? customer.getUser().getUsername() : "Unknown";
    }

    private Double calculatePassAmount(Double originalAmount) {
        if (originalAmount == null) {
            return 0.0;
        }
        return (double) Math.round(originalAmount * 0.7);
    }

    private String generateCode(String prefix) {
        return prefix + "-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
    }

    private void refreshListingLifecycle(PassTicketListing listing) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startAt = parseDateTime(listing.getStartTimeSnapshot());
        boolean changed = false;

        if (listing.getStatus() != PassTicketListingStatus.SOLD
                && listing.getStatus() != PassTicketListingStatus.CANCELLED
                && listing.getStatus() != PassTicketListingStatus.HIDDEN
                && startAt != null
                && !startAt.isAfter(now)) {
            listing.setStatus(PassTicketListingStatus.EXPIRED);
            listing.setReservedUntil(null);
            listing.setUpdatedAt(now);
            changed = true;
            expirePendingOrders(listing.getId(), PassTicketOrderStatus.EXPIRED);
        } else if (listing.getStatus() == PassTicketListingStatus.RESERVED
                && listing.getReservedUntil() != null
                && !listing.getReservedUntil().isAfter(now)) {
            listing.setStatus(PassTicketListingStatus.LISTED);
            listing.setReservedUntil(null);
            listing.setUpdatedAt(now);
            changed = true;
            expirePendingOrders(listing.getId(), PassTicketOrderStatus.EXPIRED);
        }

        if (changed) {
            passTicketListingRepository.save(listing);
        }
    }

    private void expirePendingOrders(Long listingId, PassTicketOrderStatus targetStatus) {
        List<PassTicketOrder> pendingOrders = passTicketOrderRepository.findByListingIdAndStatus(listingId, PassTicketOrderStatus.PENDING_PAYMENT);
        if (pendingOrders.isEmpty()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        for (PassTicketOrder order : pendingOrders) {
            order.setStatus(targetStatus);
            order.setUpdatedAt(now);
            if (targetStatus == PassTicketOrderStatus.EXPIRED) {
                order.setExpiredAt(now);
            } else if (targetStatus == PassTicketOrderStatus.CANCELLED) {
                order.setCancelledAt(now);
            }
        }
        passTicketOrderRepository.saveAll(pendingOrders);
    }

    private boolean matchesBookingSearch(TourBooking booking, String search) {
        if (search == null || search.isBlank()) {
            return true;
        }

        String searchTerm = search.toLowerCase();
        return (booking.getTour().getName() != null && booking.getTour().getName().toLowerCase().contains(searchTerm))
                || (booking.getCode() != null && booking.getCode().toLowerCase().contains(searchTerm))
                || (booking.getTour().getCode() != null && booking.getTour().getCode().toLowerCase().contains(searchTerm));
    }

    private LocalDateTime parseDateTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        for (DateTimeFormatter formatter : DATE_TIME_FORMATTERS) {
            try {
                return LocalDateTime.parse(value, formatter);
            } catch (DateTimeParseException ignored) {
            }
        }

        for (DateTimeFormatter formatter : DATE_FORMATTERS) {
            try {
                return LocalDate.parse(value, formatter).atStartOfDay();
            } catch (DateTimeParseException ignored) {
            }
        }

        return null;
    }

    private PassTicketListingStatus parseListingStatus(String status) {
        try {
            return PassTicketListingStatus.valueOf(status.toUpperCase());
        } catch (Exception ex) {
            throw new PassTicketOperationException("Invalid pass ticket listing status");
        }
    }

    private PassTicketOrderStatus parseOrderStatus(String status) {
        try {
            return PassTicketOrderStatus.valueOf(status.toUpperCase());
        } catch (Exception ex) {
            throw new PassTicketOperationException("Invalid pass ticket order status");
        }
    }

    private long countListingsByStatus(List<PassTicketListing> listings, PassTicketListingStatus status) {
        return listings.stream().filter(listing -> listing.getStatus() == status).count();
    }

    private long countOrdersByStatus(List<PassTicketOrder> orders, PassTicketOrderStatus status) {
        return orders.stream().filter(order -> order.getStatus() == status).count();
    }

    private <T> PageResponseDto<T> buildPageResponse(int page, int limit, long total, List<T> data) {
        PageResponseDto<T> responseDto = new PageResponseDto<>();
        responseDto.setData(data);
        responseDto.setPage(page);
        responseDto.setLimit(limit);
        responseDto.setSkip((page - 1) * limit);
        responseDto.setTotals(total);
        return responseDto;
    }

    private <T> Page<T> paginateInMemory(List<T> items, int page, int limit) {
        int fromIndex = Math.max((page - 1) * limit, 0);
        int toIndex = Math.min(fromIndex + limit, items.size());

        if (fromIndex >= items.size()) {
            return new PageImpl<>(Collections.emptyList(), PageRequest.of(page - 1, limit), items.size());
        }

        return new PageImpl<>(items.subList(fromIndex, toIndex), PageRequest.of(page - 1, limit), items.size());
    }
}
