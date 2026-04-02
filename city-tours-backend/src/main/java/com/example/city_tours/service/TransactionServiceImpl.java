package com.example.city_tours.service;

import com.example.city_tours.dto.request.Transaction.CreateTransactionRequestDto;
import com.example.city_tours.dto.response.Transaction.CreateTransactionResponseDto;
import com.example.city_tours.dto.response.Transaction.GetAllTransactionsResponseDto;
import com.example.city_tours.entity.TourBooking;
import com.example.city_tours.entity.Transaction;
import com.example.city_tours.entity.User;
import com.example.city_tours.enums.BookingStatus;
import com.example.city_tours.enums.PaymentStatus;
import com.example.city_tours.enums.TourBookingPaymentOption;
import com.example.city_tours.enums.TransactionStatus;
import com.example.city_tours.exception.ResourceNotFoundException;
import com.example.city_tours.repository.RoomBookingRepository;
import com.example.city_tours.repository.TourBookingRepository;
import com.example.city_tours.repository.TransactionRepository;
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
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final RoomBookingRepository roomBookingRepository;
    private final TourBookingRepository tourBookingRepository;
    private final MembershipService membershipService;

    @Override
    @Transactional
    public CreateTransactionResponseDto createTransaction(CreateTransactionRequestDto requestDto) {
        User user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Transaction transaction = new Transaction();
        transaction.setCode(requestDto.getCode());
        transaction.setType(requestDto.getType());
        transaction.setBankCode(requestDto.getBankCode());
        transaction.setBankTranNo(requestDto.getBankTranNo());
        transaction.setCardType(requestDto.getCardType());
        transaction.setAmount(requestDto.getAmount());
        transaction.setContent(requestDto.getContent());
        transaction.setPayDate(requestDto.getPayDate());
        transaction.setPaymentStatus(PaymentStatus.valueOf(requestDto.getPaymentStatus()));
        transaction.setTransactionStatus(TransactionStatus.valueOf(requestDto.getTransactionStatus()));
        transaction.setCreatedAt(LocalDateTime.now());
        transaction.setUser(user);

        Transaction savedTransaction = transactionRepository.save(transaction);

        if (savedTransaction.getTransactionStatus() == TransactionStatus.COMPLETED) {
            Object booking = resolveBookingFromTransactionContent(savedTransaction.getContent());
            if (booking instanceof TourBooking tourBooking) {
                syncTourBookingPaymentState(tourBooking);
            }

            if (booking != null) {
                EmailService.sendBookingDetailsEmail(user.getEmail(), booking);
            }
        }

        CreateTransactionResponseDto responseDto = new CreateTransactionResponseDto();
        responseDto.setId(savedTransaction.getId());
        responseDto.setCode(savedTransaction.getCode());
        responseDto.setType(savedTransaction.getType());
        responseDto.setBankCode(savedTransaction.getBankCode());
        responseDto.setBankTranNo(savedTransaction.getBankTranNo());
        responseDto.setCardType(savedTransaction.getCardType());
        responseDto.setAmount(savedTransaction.getAmount());
        responseDto.setContent(savedTransaction.getContent());
        responseDto.setPayDate(savedTransaction.getPayDate());
        responseDto.setPaymentStatus(savedTransaction.getPaymentStatus().toString());
        responseDto.setTransactionStatus(savedTransaction.getTransactionStatus().toString());
        return responseDto;
    }

    @Override
    public List<GetAllTransactionsResponseDto> getAllTransactions(int page, int limit, String search, String paymentStatus) {
        Pageable pageable = PageRequest.of(page - 1, limit);

        Specification<Transaction> spec = (root, query, cb) -> {
            Predicate predicate = cb.conjunction();

            if (search != null && !search.isEmpty()) {
                predicate = cb.or(cb.like(cb.lower(root.get("code")), "%" + search.toLowerCase() + "%"));
            }

            if (paymentStatus != null && !paymentStatus.isEmpty()) {
                predicate = cb.and(predicate, cb.equal(root.get("paymentStatus"), PaymentStatus.valueOf(paymentStatus.toUpperCase())));
            }

            return predicate;
        };

        Page<Transaction> transactionPage = transactionRepository.findAll(spec, pageable);
        List<Transaction> transactions = transactionPage.getContent();

        if (transactions.isEmpty()) {
            throw new ResourceNotFoundException("No users found");
        }

        return transactions.stream()
                .map(transaction -> {
                    GetAllTransactionsResponseDto responseDto = new GetAllTransactionsResponseDto();
                    responseDto.setId(transaction.getId());
                    responseDto.setCode(transaction.getCode());
                    responseDto.setType(transaction.getType());
                    responseDto.setBankCode(transaction.getBankCode());
                    responseDto.setBankTranNo(transaction.getBankTranNo());
                    responseDto.setCardType(transaction.getCardType());
                    responseDto.setAmount(transaction.getAmount());
                    responseDto.setContent(transaction.getContent());
                    responseDto.setPayDate(transaction.getPayDate());
                    responseDto.setPaymentStatus(transaction.getPaymentStatus().toString());
                    responseDto.setTransactionStatus(transaction.getTransactionStatus().toString());
                    return responseDto;
                })
                .collect(Collectors.toList());
    }

    private Object resolveBookingFromTransactionContent(String content) {
        if (content == null || content.isBlank()) {
            return null;
        }

        String[] parts = content.split(" ");
        if (parts.length < 3) {
            return null;
        }

        String type = parts[0] + " " + parts[1];
        Long id;
        try {
            id = Long.parseLong(parts[parts.length - 1]);
        } catch (NumberFormatException exception) {
            return null;
        }

        if ("BOOKING ROOM".equalsIgnoreCase(type)) {
            return roomBookingRepository.findById(id).orElse(null);
        }

        if ("BOOKING TOUR".equalsIgnoreCase(type)) {
            return tourBookingRepository.findById(id).orElse(null);
        }

        return null;
    }

    private void syncTourBookingPaymentState(TourBooking tourBooking) {
        TourBookingPaymentOption paymentOption = tourBooking.getPaymentOption() == null
                ? TourBookingPaymentOption.FULL
                : tourBooking.getPaymentOption();

        if (paymentOption == TourBookingPaymentOption.DEPOSIT) {
            double depositPercent = tourBooking.getDepositPercentApplied() == null ? 0d : tourBooking.getDepositPercentApplied();
            double paidAmount = Math.round(tourBooking.getAmount() * depositPercent / 100);
            double remainingAmount = Math.max(tourBooking.getAmount() - paidAmount, 0d);

            tourBooking.setPaidAmount(paidAmount);
            tourBooking.setRemainingAmount(remainingAmount);
            tourBooking.setPaymentStatus(remainingAmount > 0 ? PaymentStatus.PARTIALLY_PAID : PaymentStatus.SUCCESS);
            tourBooking.setBookingStatus(remainingAmount > 0 ? BookingStatus.PENDING : BookingStatus.SUCCESS);
        } else {
            tourBooking.setPaidAmount(tourBooking.getAmount());
            tourBooking.setRemainingAmount(0d);
            tourBooking.setPaymentStatus(PaymentStatus.SUCCESS);
            tourBooking.setBookingStatus(BookingStatus.SUCCESS);
        }

        tourBooking.setUpdatedAt(LocalDateTime.now());
        TourBooking savedTourBooking = tourBookingRepository.save(tourBooking);

        if (savedTourBooking.getBookingStatus() == BookingStatus.SUCCESS && savedTourBooking.getPaymentStatus() == PaymentStatus.SUCCESS) {
            membershipService.reevaluateCustomerMembership(savedTourBooking.getCustomer());
        }
    }
}
