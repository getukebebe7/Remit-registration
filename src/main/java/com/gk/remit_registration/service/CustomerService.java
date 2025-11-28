package com.gk.remit_registration.service;


import com.gk.remit_registration.dto.*;
import com.mpesa.remit_registration.dto.*;
import com.gk.remit_registration.model.Customer;
import com.gk.remit_registration.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.Random;

@Service
public class CustomerService {

    private static final Logger logger = LoggerFactory.getLogger(CustomerService.class);


    private final CustomerRepository repository;
    private final PinService pinService;
    private final PinResetService pinResetService;

    public CustomerService(CustomerRepository repository, PinService pinService, PinResetService pinResetService) {
        this.repository = repository;
        this.pinService = pinService;
        this.pinResetService = pinResetService;
    }

        @Transactional
        public CustomerResponse register(String uid, RegisterRequest req) {
            // Log incoming request
            logger.info("Registering customer with UID: {}, Request: {}", uid, req);

            // Check if the customer already exists
            Optional<Customer> existing = repository.findById(uid);
            if (existing.isPresent()) {
                Customer c = existing.get();
                logger.info("Customer with UID: {} already exists. Returning existing customer.", uid);
                return new CustomerResponse(c.getUid(), c.getName(), c.getEmail(), c.getPhone());
            }

            Customer c = new Customer();
            c.setUid(uid);
            c.setName(req.getName());
            c.setEmail(req.getEmail());
            c.setPhone(req.getPhone());
            c.setPinHash(pinService.hash(req.getPin()));
            c.setCreatedAt(Instant.now());

            repository.save(c);
            CustomerResponse response = new CustomerResponse(c.getUid(), c.getName(), c.getEmail(), c.getPhone());

            logger.info("Customer registered successfully. Response: {}", response);

            return response;
        }


    public CustomerResponse getProfile(String uid) {
        Customer c = repository.findById(uid).orElseThrow(() -> new RuntimeException("User not found"));
        return new CustomerResponse(c.getUid(), c.getName(), c.getEmail(), c.getPhone());
    }

    @Transactional
    public void changePin(String uid, ChangePinRequest req) {
        Customer c = repository.findById(uid).orElseThrow(() -> new RuntimeException("User not found"));
        if (!pinService.matches(req.getOldPin(), c.getPinHash())) {
            throw new IllegalArgumentException("Old PIN is incorrect");
        }
        c.setPinHash(pinService.hash(req.getNewPin()));
        repository.save(c);
    }

    @Transactional
    public void forgotPin(ForgotPinRequest req) {
        Customer c = findByEmailOrPhone(req.getEmailOrPhone());
        String code = generate6DigitCode();
        pinResetService.storeResetCode(c.getUid(), code);
        pinResetService.sendResetCode(c, code); // this method should send via FCM/email/SMS
    }

    @Transactional
    public void resetPin(ResetPinRequest req) {
        Customer c = findByEmailOrPhone(req.getEmailOrPhone());
        boolean ok = pinResetService.verifyAndConsumeCode(c.getUid(), req.getResetCode());
        if (!ok) throw new IllegalArgumentException("Invalid or expired reset code");
        c.setPinHash(pinService.hash(req.getNewPin()));
        repository.save(c);
    }

    private Customer findByEmailOrPhone(String emailOrPhone) {
        return repository.findByEmail(emailOrPhone)
                .or(() -> repository.findByPhone(emailOrPhone))
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private String generate6DigitCode() {
        int code = new Random().nextInt(900_000) + 100_000;
        return String.valueOf(code);
    }
}