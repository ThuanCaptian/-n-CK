package com.example.city_tours.service;

import com.example.city_tours.dto.request.Membership.UpdateMembershipSettingsRequestDto;
import com.example.city_tours.dto.request.Membership.UpdateUserVipOverrideRequestDto;
import com.example.city_tours.dto.response.Membership.MembershipSettingResponseDto;
import com.example.city_tours.dto.response.Membership.MembershipStatusResponseDto;
import com.example.city_tours.dto.response.Membership.UpdateUserVipOverrideResponseDto;
import com.example.city_tours.entity.Customer;
import com.example.city_tours.entity.MembershipSetting;
import com.example.city_tours.entity.User;
import com.example.city_tours.enums.BookingStatus;
import com.example.city_tours.enums.TourBookingPaymentOption;
import com.example.city_tours.enums.PaymentStatus;
import com.example.city_tours.enums.VipOverrideMode;
import com.example.city_tours.exception.MembershipOperationException;
import com.example.city_tours.exception.ResourceNotFoundException;
import com.example.city_tours.repository.CustomerRepository;
import com.example.city_tours.repository.MembershipSettingRepository;
import com.example.city_tours.repository.TourBookingRepository;
import com.example.city_tours.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@AllArgsConstructor
public class MembershipServiceImpl implements MembershipService {

    private static final double DEFAULT_DEPOSIT_PERCENT = 10.0;
    private static final int DEFAULT_VIP_MIN_COMPLETED_TOURS = 10;
    private static final double DEFAULT_VIP_MIN_COMPLETED_AMOUNT = 10_000_000d;

    private final MembershipSettingRepository membershipSettingRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final TourBookingRepository tourBookingRepository;

    @Override
    @Transactional
    public MembershipStatusResponseDto getCurrentMembershipStatus(String username) {
        Customer customer = getOrCreateCustomerByUsername(username);
        return buildMembershipStatus(customer);
    }

    @Override
    @Transactional
    public MembershipStatusResponseDto getMembershipStatusByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Customer customer = getOrCreateCustomerForUser(user);
        return buildMembershipStatus(customer);
    }

    @Override
    @Transactional
    public MembershipStatusResponseDto buildMembershipStatus(Customer customer) {
        Customer evaluatedCustomer = reevaluateCustomerMembership(customer);
        MembershipSetting membershipSetting = getOrCreateMembershipSetting();

        MembershipStatusResponseDto responseDto = new MembershipStatusResponseDto();
        responseDto.setUserId(evaluatedCustomer.getUser().getId());
        responseDto.setCustomerId(evaluatedCustomer.getId());
        responseDto.setUsername(evaluatedCustomer.getUser().getUsername());
        responseDto.setCustomerName(evaluatedCustomer.getName());
        responseDto.setVip(Boolean.TRUE.equals(evaluatedCustomer.getIsVip()));
        responseDto.setVipSource(resolveVipSource(evaluatedCustomer));
        responseDto.setVipOverrideMode(getVipOverrideModeValue(evaluatedCustomer));
        responseDto.setTotalCompletedTours(defaultInteger(evaluatedCustomer.getTotalCompletedTours()));
        responseDto.setTotalCompletedAmount(defaultDouble(evaluatedCustomer.getTotalCompletedAmount()));
        responseDto.setVipMinCompletedTours(defaultInteger(membershipSetting.getVipMinCompletedTours()));
        responseDto.setVipMinCompletedAmount(defaultDouble(membershipSetting.getVipMinCompletedAmount()));
        responseDto.setRemainingToursToVip(calculateRemainingTours(evaluatedCustomer, membershipSetting));
        responseDto.setRemainingAmountToVip(calculateRemainingAmount(evaluatedCustomer, membershipSetting));
        responseDto.setAllowedPaymentOptions(getAllowedPaymentOptions(evaluatedCustomer));
        responseDto.setLastVipEvaluatedAt(evaluatedCustomer.getLastVipEvaluatedAt());

        return responseDto;
    }

    @Override
    @Transactional
    public MembershipSettingResponseDto getMembershipSettings() {
        return toMembershipSettingResponse(getOrCreateMembershipSetting());
    }

    @Override
    @Transactional
    public MembershipSettingResponseDto updateMembershipSettings(UpdateMembershipSettingsRequestDto requestDto) {
        validateMembershipSettings(requestDto.getDepositPercent(), requestDto.getVipMinCompletedTours(), requestDto.getVipMinCompletedAmount());

        MembershipSetting membershipSetting = getOrCreateMembershipSetting();
        membershipSetting.setDepositPercent(requestDto.getDepositPercent());
        membershipSetting.setVipMinCompletedTours(requestDto.getVipMinCompletedTours());
        membershipSetting.setVipMinCompletedAmount(requestDto.getVipMinCompletedAmount());
        membershipSetting.setUpdatedAt(LocalDateTime.now());

        MembershipSetting savedMembershipSetting = membershipSettingRepository.save(membershipSetting);
        reevaluateAllCustomers();
        return toMembershipSettingResponse(savedMembershipSetting);
    }

    @Override
    @Transactional
    public UpdateUserVipOverrideResponseDto updateUserVipOverride(Long userId, UpdateUserVipOverrideRequestDto requestDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Customer customer = getOrCreateCustomerForUser(user);

        VipOverrideMode vipOverrideMode = parseVipOverrideMode(requestDto.getVipOverrideMode());
        customer.setVipOverrideMode(vipOverrideMode);
        customer.setUpdatedAt(LocalDateTime.now());

        Customer savedCustomer = reevaluateCustomerMembership(customerRepository.save(customer));

        UpdateUserVipOverrideResponseDto responseDto = new UpdateUserVipOverrideResponseDto();
        responseDto.setUserId(savedCustomer.getUser().getId());
        responseDto.setCustomerId(savedCustomer.getId());
        responseDto.setVipOverrideMode(getVipOverrideModeValue(savedCustomer));
        responseDto.setVip(Boolean.TRUE.equals(savedCustomer.getIsVip()));
        responseDto.setVipSource(resolveVipSource(savedCustomer));
        return responseDto;
    }

    @Override
    @Transactional
    public Customer getOrCreateCustomerByUsername(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new ResourceNotFoundException("User not found");
        }
        return getOrCreateCustomerForUser(user);
    }

    @Override
    @Transactional
    public Customer getOrCreateCustomerForUser(User user) {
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
            applyMembershipDefaults(customer);
            customer = customerRepository.save(customer);
            user.setCustomer(customer);
        } else if (applyMembershipDefaults(customer)) {
            customer.setUpdatedAt(LocalDateTime.now());
            customer = customerRepository.save(customer);
        }

        return customer;
    }

    @Override
    @Transactional
    public Customer reevaluateCustomerMembership(Customer customer) {
        MembershipSetting membershipSetting = getOrCreateMembershipSetting();
        boolean dirty = applyMembershipDefaults(customer);

        long totalCompletedTours = tourBookingRepository.countByCustomerIdAndBookingStatusAndPaymentStatus(
                customer.getId(),
                BookingStatus.SUCCESS,
                PaymentStatus.SUCCESS
        );
        double totalCompletedAmount = defaultDouble(tourBookingRepository.sumAmountByCustomerIdAndBookingStatusAndPaymentStatus(
                customer.getId(),
                BookingStatus.SUCCESS,
                PaymentStatus.SUCCESS
        ));

        customer.setTotalCompletedTours((int) totalCompletedTours);
        customer.setTotalCompletedAmount(totalCompletedAmount);
        customer.setLastVipEvaluatedAt(LocalDateTime.now());

        boolean isVip;
        if (customer.getVipOverrideMode() == VipOverrideMode.FORCE_VIP) {
            isVip = true;
        } else if (customer.getVipOverrideMode() == VipOverrideMode.FORCE_STANDARD) {
            isVip = false;
        } else {
            isVip = totalCompletedTours >= defaultInteger(membershipSetting.getVipMinCompletedTours())
                    && totalCompletedAmount >= defaultDouble(membershipSetting.getVipMinCompletedAmount());
        }

        customer.setIsVip(isVip);
        customer.setUpdatedAt(LocalDateTime.now());

        if (dirty || customer.getId() != null) {
            return customerRepository.save(customer);
        }

        return customer;
    }

    @Override
    @Transactional
    public MembershipSetting getOrCreateMembershipSetting() {
        return membershipSettingRepository.findFirstByOrderByIdAsc()
                .orElseGet(() -> {
                    MembershipSetting membershipSetting = new MembershipSetting();
                    membershipSetting.setDepositPercent(DEFAULT_DEPOSIT_PERCENT);
                    membershipSetting.setVipMinCompletedTours(DEFAULT_VIP_MIN_COMPLETED_TOURS);
                    membershipSetting.setVipMinCompletedAmount(DEFAULT_VIP_MIN_COMPLETED_AMOUNT);
                    membershipSetting.setCreatedAt(LocalDateTime.now());
                    membershipSetting.setUpdatedAt(LocalDateTime.now());
                    return membershipSettingRepository.save(membershipSetting);
                });
    }

    @Override
    @Transactional
    public List<String> getAllowedPaymentOptions(Customer customer) {
        Customer evaluatedCustomer = reevaluateCustomerMembership(customer);
        if (Boolean.TRUE.equals(evaluatedCustomer.getIsVip())) {
            return Arrays.asList(
                    TourBookingPaymentOption.BOOK_FIRST.toString(),
                    TourBookingPaymentOption.FULL.toString()
            );
        }

        return Arrays.asList(
                TourBookingPaymentOption.DEPOSIT.toString(),
                TourBookingPaymentOption.FULL.toString()
        );
    }

    private void reevaluateAllCustomers() {
        List<Customer> customers = customerRepository.findAll();
        for (Customer customer : customers) {
            reevaluateCustomerMembership(customer);
        }
    }

    private MembershipSettingResponseDto toMembershipSettingResponse(MembershipSetting membershipSetting) {
        MembershipSettingResponseDto responseDto = new MembershipSettingResponseDto();
        responseDto.setId(membershipSetting.getId());
        responseDto.setDepositPercent(defaultDouble(membershipSetting.getDepositPercent()));
        responseDto.setVipMinCompletedTours(defaultInteger(membershipSetting.getVipMinCompletedTours()));
        responseDto.setVipMinCompletedAmount(defaultDouble(membershipSetting.getVipMinCompletedAmount()));
        responseDto.setUpdatedAt(membershipSetting.getUpdatedAt());
        return responseDto;
    }

    private VipOverrideMode parseVipOverrideMode(String vipOverrideMode) {
        if (vipOverrideMode == null || vipOverrideMode.isBlank()) {
            throw new MembershipOperationException("Vip override mode is required");
        }

        try {
            return VipOverrideMode.valueOf(vipOverrideMode.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new MembershipOperationException("Vip override mode is invalid");
        }
    }

    private void validateMembershipSettings(Double depositPercent, Integer vipMinCompletedTours, Double vipMinCompletedAmount) {
        if (depositPercent == null || depositPercent <= 0 || depositPercent > 100) {
            throw new MembershipOperationException("Deposit percent must be between 1 and 100");
        }

        if (vipMinCompletedTours == null || vipMinCompletedTours < 0) {
            throw new MembershipOperationException("Vip minimum completed tours must be greater than or equal to 0");
        }

        if (vipMinCompletedAmount == null || vipMinCompletedAmount < 0) {
            throw new MembershipOperationException("Vip minimum completed amount must be greater than or equal to 0");
        }
    }

    private boolean applyMembershipDefaults(Customer customer) {
        boolean dirty = false;

        if (customer.getVipOverrideMode() == null) {
            customer.setVipOverrideMode(VipOverrideMode.AUTO);
            dirty = true;
        }

        if (customer.getIsVip() == null) {
            customer.setIsVip(false);
            dirty = true;
        }

        if (customer.getTotalCompletedTours() == null) {
            customer.setTotalCompletedTours(0);
            dirty = true;
        }

        if (customer.getTotalCompletedAmount() == null) {
            customer.setTotalCompletedAmount(0d);
            dirty = true;
        }

        return dirty;
    }

    private String resolveVipSource(Customer customer) {
        return customer.getVipOverrideMode() == VipOverrideMode.AUTO ? "AUTO" : "ADMIN_OVERRIDE";
    }

    private String getVipOverrideModeValue(Customer customer) {
        return customer.getVipOverrideMode() == null
                ? VipOverrideMode.AUTO.toString()
                : customer.getVipOverrideMode().toString();
    }

    private Integer calculateRemainingTours(Customer customer, MembershipSetting membershipSetting) {
        int vipMinCompletedTours = defaultInteger(membershipSetting.getVipMinCompletedTours());
        int totalCompletedTours = defaultInteger(customer.getTotalCompletedTours());
        return Math.max(vipMinCompletedTours - totalCompletedTours, 0);
    }

    private Double calculateRemainingAmount(Customer customer, MembershipSetting membershipSetting) {
        double vipMinCompletedAmount = defaultDouble(membershipSetting.getVipMinCompletedAmount());
        double totalCompletedAmount = defaultDouble(customer.getTotalCompletedAmount());
        return Math.max(vipMinCompletedAmount - totalCompletedAmount, 0d);
    }

    private int defaultInteger(Integer value) {
        return value == null ? 0 : value;
    }

    private double defaultDouble(Double value) {
        return value == null ? 0d : value;
    }
}
