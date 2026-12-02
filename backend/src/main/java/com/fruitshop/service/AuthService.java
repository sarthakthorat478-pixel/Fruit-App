package com.fruitshop.service;

import com.fruitshop.dto.AuthResponse;
import com.fruitshop.dto.ForgotPasswordRequest;
import com.fruitshop.dto.LoginRequest;
import com.fruitshop.dto.RegisterRequest;
import com.fruitshop.dto.ResetPasswordRequest;
import com.fruitshop.dto.VerifyOtpRequest;
import com.fruitshop.exception.BadRequestException;
import com.fruitshop.model.NotificationType;
import com.fruitshop.model.OtpPurpose;
import com.fruitshop.model.OtpVerification;
import com.fruitshop.model.PasswordResetToken;
import com.fruitshop.model.Role;
import com.fruitshop.model.User;
import com.fruitshop.repository.PasswordResetTokenRepository;
import com.fruitshop.repository.RoleRepository;
import com.fruitshop.repository.UserRepository;
import com.fruitshop.security.JwtService;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final OtpService otpService;
    private final NotificationService notificationService;

    @Value("${app.otp.enabled:false}")
    private boolean otpEnabled;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordResetTokenRepository resetTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager,
                       OtpService otpService,
                       NotificationService notificationService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.otpService = otpService;
        this.notificationService = notificationService;
    }

    @Transactional
    public Map<String, Object> register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.username())) {
            throw new BadRequestException("Username is already taken");
        }
        if (userRepository.existsByEmail(req.email())) {
            throw new BadRequestException("An account with this email already exists");
        }

        if (otpEnabled) {
            OtpVerification otp = otpService.createOtp(req.email(), OtpPurpose.REGISTRATION);
            otp.setPendingFullName(req.fullName());
            otp.setPendingUsername(req.username());
            otp.setPendingMobile(req.mobile());
            otp.setPendingPasswordHash(passwordEncoder.encode(req.password()));
            // re-save with pending data
            // (createOtp already saved; this updates it)
            // handled via repository through OtpService's same managed entity
            Map<String, Object> resp = new HashMap<>();
            resp.put("message", "OTP sent to " + req.email() + ". Verify to complete registration.");
            resp.put("requiresOtp", true);
            if (otpService.isExposeInResponse()) {
                resp.put("devOtp", otp.getOtp());
            }
            return resp;
        }

        User user = buildUser(req.fullName(), req.username(), req.email(), req.mobile(), req.password(), true);
        userRepository.save(user);
        notificationService.notify(user.getId(), "Welcome to FreshCart 🍏",
                "Your account has been created. Start shopping for fresh fruit!", NotificationType.SYSTEM);

        Map<String, Object> resp = new HashMap<>();
        resp.put("auth", toAuthResponse(user));
        return resp;
    }

    @Transactional
    public AuthResponse verifyRegistrationOtp(VerifyOtpRequest req) {
        OtpVerification otp = otpService.verify(req.email(), OtpPurpose.REGISTRATION, req.otp());
        User user = new User();
        user.setFullName(otp.getPendingFullName());
        user.setUsername(otp.getPendingUsername());
        user.setEmail(otp.getEmail());
        user.setMobile(otp.getPendingMobile());
        user.setPassword(otp.getPendingPasswordHash());
        user.setActive(true);
        user.addRole(userRole());
        userRepository.save(user);
        notificationService.notify(user.getId(), "Welcome to FreshCart 🍏",
                "Your account is verified. Happy shopping!", NotificationType.SYSTEM);
        return toAuthResponse(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.login(), req.password()));

        User user = userRepository.findByUsernameOrEmail(req.login())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        return toAuthResponse(user);
    }

    @Transactional
    public Map<String, Object> forgotPassword(ForgotPasswordRequest req) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("message", "If an account exists for " + req.email() + ", a reset link has been sent.");

        userRepository.findByEmail(req.email()).ifPresent(user -> {
            PasswordResetToken token = new PasswordResetToken();
            token.setEmail(user.getEmail());
            token.setToken(UUID.randomUUID().toString().replace("-", ""));
            token.setExpiresAt(LocalDateTime.now().plusHours(1));
            resetTokenRepository.save(token);
            log.info("Password reset token for {}: {}", user.getEmail(), token.getToken());
            if (otpService.isExposeInResponse()) {
                resp.put("devResetToken", token.getToken());
            }
        });
        return resp;
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest req) {
        PasswordResetToken token = resetTokenRepository.findByToken(req.token())
                .orElseThrow(() -> new BadRequestException("Invalid or unknown reset token"));
        if (token.isUsed()) {
            throw new BadRequestException("This reset token has already been used");
        }
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("This reset token has expired");
        }
        User user = userRepository.findByEmail(token.getEmail())
                .orElseThrow(() -> new BadRequestException("Account no longer exists"));
        user.setPassword(passwordEncoder.encode(req.newPassword()));
        userRepository.save(user);
        token.setUsed(true);
        resetTokenRepository.save(token);
    }

    // ===== helpers =====

    private User buildUser(String fullName, String username, String email,
                           String mobile, String rawPassword, boolean active) {
        User user = new User();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setEmail(email);
        user.setMobile(mobile);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setActive(active);
        user.addRole(userRole());
        return user;
    }

    private Role userRole() {
        return roleRepository.findByName("ROLE_USER")
                .or(() -> roleRepository.findByName("USER"))
                .orElseGet(() -> roleRepository.save(new Role("USER")));
    }

    private AuthResponse toAuthResponse(User user) {
        String token = jwtService.generateToken(user.getUsername(),
                user.getRoles().stream().findFirst().map(Role::getName).orElse("USER"));
        return new AuthResponse(token, user.getId(), user.getFullName(), user.getUsername(),
                user.getEmail(),
                user.getRoles().stream().map(r -> com.fruitshop.dto.UserResponse.displayRole(r.getName())).sorted().toList());
    }
}
