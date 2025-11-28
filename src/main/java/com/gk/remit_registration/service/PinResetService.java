package com.gk.remit_registration.service;

import com.gk.remit_registration.model.Customer;
import com.gk.remit_registration.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Stores reset code directly in the Customer entity (simple approach).
 * For heavier load consider separate token table or Redis with expiry.
 */
@Service
public class PinResetService {

    private static final Logger log = LoggerFactory.getLogger(PinResetService.class);

    private final CustomerRepository repository;
    private final int ttlMinutes;

    public PinResetService(CustomerRepository repository,
                           @Value("${app.security.reset-code-ttl-minutes:10}") int ttlMinutes) {
        this.repository = repository;
        this.ttlMinutes = ttlMinutes;
    }

    @Transactional
    public void storeResetCode(String uid, String code) {
        Customer c = repository.findById(uid).orElseThrow();
        c.setResetCode(code);
        c.setResetCodeExpiresAt(Instant.now().plusSeconds(ttlMinutes * 60L));
        repository.save(c);
    }

    public void sendResetCode(Customer customer, String code) {
        log.info("Sending reset code to {} code: {}", customer.getEmail(), code);
    }

    @Transactional
    public boolean verifyAndConsumeCode(String uid, String code) {
        Customer c = repository.findById(uid).orElseThrow();
        if (c.getResetCode() == null) return false;
        if (!c.getResetCode().equals(code)) return false;
        if (c.getResetCodeExpiresAt() == null || c.getResetCodeExpiresAt().isBefore(Instant.now())) return false;
        c.setResetCode(null);
        c.setResetCodeExpiresAt(null);
        repository.save(c);
        return true;
    }
}