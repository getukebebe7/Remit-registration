package com.gk.remit_registration.controller;



import com.gk.remit_registration.dto.ChangePinRequest;
import com.gk.remit_registration.dto.ResetPinRequest;
import com.gk.remit_registration.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @PostMapping("/change-pin")
    public String changePin(@AuthenticationPrincipal String uid,
                            @Valid @RequestBody ChangePinRequest req) {
        service.changePin(uid, req);
        return "PIN changed";
    }

    @PostMapping("/reset-pin")
    public String resetPin(@Valid @RequestBody ResetPinRequest req) {
        service.resetPin(req);
        return "PIN reset";
    }
}