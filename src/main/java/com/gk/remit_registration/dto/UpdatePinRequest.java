package com.gk.remit_registration.dto;

import lombok.Data;

@Data
public class UpdatePinRequest {
    private String oldPin;
    private String newPin;
}
