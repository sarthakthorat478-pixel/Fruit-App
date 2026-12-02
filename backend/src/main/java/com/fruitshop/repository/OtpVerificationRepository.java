package com.fruitshop.repository;

import com.fruitshop.model.OtpPurpose;
import com.fruitshop.model.OtpVerification;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {

    Optional<OtpVerification> findByEmailAndPurpose(String email, OtpPurpose purpose);
}
