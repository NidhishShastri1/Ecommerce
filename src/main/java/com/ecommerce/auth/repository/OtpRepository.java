package com.ecommerce.auth.repository;

import com.ecommerce.auth.entity.Otp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OtpRepository extends JpaRepository<Otp, UUID> {
    Optional<Otp> findTopByMobileNumberOrderByExpiryTimeDesc(String mobileNumber);

    void deleteByMobileNumber(String mobileNumber);
}
