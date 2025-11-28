package com.gk.remit_registration.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PinService {
    private final BCryptPasswordEncoder encoder;

    public PinService(@Value("${app.security.pin-encoder-strength:10}") int strength) {
        this.encoder = new BCryptPasswordEncoder(strength);
    }

    public String hash(String raw) {
        return encoder.encode(raw);
    }

    public boolean matches(String raw, String hashed) {
        return encoder.matches(raw, hashed);
    }
}