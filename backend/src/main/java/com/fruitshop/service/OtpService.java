package com.fruitshop.service;

import com.fruitshop.exception.BadRequestException;
import com.fruitshop.model.OtpPurpose;
import com.fruitshop.model.OtpVerification;
import com.fruitshop.repository.OtpVerificationRepository;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Generates and verifies one-time passwords. In dev there is no SMTP server, so the
 * code is logged and (optionally) returned to the caller via {@link #lastOtpFor}.
 */
@Service
public class OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
    private final SecureRandom random = new SecureRandom();

    private final OtpVerificationRepository otpRepository;
    private final EmailService emailService;

    @Value("${app.otp.expiry-minutes:10}")
    private long expiryMinutes;

    @Value("${app.otp.expose-in-response:true}")
    private boolean exposeInResponse;

    public OtpService(OtpVerificationRepository otpRepository, EmailService emailService) {
        this.otpRepository = otpRepository;
        this.emailService = emailService;
    }

    public boolean isExposeInResponse() {
        return exposeInResponse;
    }

    /** Create (or replace) an OTP for the given email + purpose. Returns the generated code. */
    public OtpVerification createOtp(String email, OtpPurpose purpose) {
        OtpVerification otp = otpRepository.findByEmailAndPurpose(email, purpose)
                .orElseGet(OtpVerification::new);
        otp.setEmail(email);
        otp.setPurpose(purpose);
        otp.setOtp(String.format("%06d", random.nextInt(1_000_000)));
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(expiryMinutes));
        otp.setAttempts(0);
        otpRepository.save(otp);
        log.info("OTP for {} ({}): {}", email, purpose, otp.getOtp());
        // Email the code to the user (best-effort; failures are logged, not thrown).
        emailService.sendOtpEmail(email, otp.getOtp());
        return otp;
    }

    /** Verify and consume an OTP. Returns the record (with pending data) on success. */
    public OtpVerification verify(String email, OtpPurpose purpose, String code) {
        OtpVerification otp = otpRepository.findByEmailAndPurpose(email, purpose)
                .orElseThrow(() -> new BadRequestException("No OTP requested for this email"));

        if (otp.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("OTP has expired, please request a new one");
        }
        if (otp.getAttempts() >= 5) {
            throw new BadRequestException("Too many attempts, please request a new OTP");
        }
        if (!otp.getOtp().equals(code)) {
            otp.setAttempts(otp.getAttempts() + 1);
            otpRepository.save(otp);
            throw new BadRequestException("Invalid OTP");
        }
        otpRepository.delete(otp);
        return otp;
    }
}
