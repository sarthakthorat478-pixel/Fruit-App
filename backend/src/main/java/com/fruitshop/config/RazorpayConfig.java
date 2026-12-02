package com.fruitshop.config;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Exposes a single {@link RazorpayClient} built from the configured API keys.
 * The client is always created (the keys have sensible test defaults); whether it
 * is actually used is decided by {@code app.razorpay.enabled} in PaymentService,
 * which falls back to a mock flow when payments are disabled or the key is blank.
 */
@Configuration
public class RazorpayConfig {

    @Value("${app.razorpay.key-id:}")
    private String keyId;

    @Value("${app.razorpay.key-secret:}")
    private String keySecret;

    @Bean
    public RazorpayClient razorpayClient() throws RazorpayException {
        // A blank id still yields a usable bean; PaymentService simply won't call it in mock mode.
        return new RazorpayClient(keyId == null ? "" : keyId, keySecret == null ? "" : keySecret);
    }
}
