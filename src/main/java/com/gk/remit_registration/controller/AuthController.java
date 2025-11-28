package com.gk.remit_registration.controller;



import com.gk.remit_registration.dto.CustomerResponse;
import com.gk.remit_registration.dto.ForgotPinRequest;
import com.gk.remit_registration.dto.RegisterRequest;
import com.gk.remit_registration.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final CustomerService service;

    public AuthController(CustomerService service) {
        this.service = service;
    }

    /**
     * Register: client must include Firebase ID token in Authorization header.
     * Security filter decodes token and sets principal to UID.
     */
    @PostMapping("/register")
    public CustomerResponse register(@AuthenticationPrincipal String uid,
                                     @Valid @RequestBody RegisterRequest req) {
        // uid is extracted by FirebaseTokenFilter from Authorization header
        return service.register(uid, req);
    }

    /**
     * Login: token validated by filter — we simply return profile
     */
    @GetMapping("/login")
    public CustomerResponse login(@AuthenticationPrincipal String uid) {
        return service.getProfile(uid);
    }

    /**
     * Forgot PIN - user requests a reset code (pass email or phone)
     */
    @PostMapping("/forgot-pin")
    public String forgotPin(@Valid @RequestBody ForgotPinRequest req) {
        service.forgotPin(req);
        return "Reset code sent";
    }
}