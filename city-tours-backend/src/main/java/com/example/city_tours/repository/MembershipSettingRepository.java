package com.example.city_tours.repository;

import com.example.city_tours.entity.MembershipSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MembershipSettingRepository extends JpaRepository<MembershipSetting, Long> {

    Optional<MembershipSetting> findFirstByOrderByIdAsc();
}
