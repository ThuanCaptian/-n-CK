package com.example.city_tours.repository;

import com.example.city_tours.entity.PassTicketOrder;
import com.example.city_tours.enums.PassTicketOrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PassTicketOrderRepository extends JpaRepository<PassTicketOrder, Long>, JpaSpecificationExecutor<PassTicketOrder> {

    List<PassTicketOrder> findByListingIdAndStatus(Long listingId, PassTicketOrderStatus status);

    List<PassTicketOrder> findByListingIdOrderByCreatedAtDesc(Long listingId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select orderEntity from PassTicketOrder orderEntity where orderEntity.id = :orderId")
    Optional<PassTicketOrder> findByIdForUpdate(@Param("orderId") Long orderId);
}
