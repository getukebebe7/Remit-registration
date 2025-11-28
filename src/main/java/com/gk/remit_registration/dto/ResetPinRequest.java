package com.gk.remit_registration.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResetPinRequest {
    @NotBlank
    private String emailOrPhone;
    @NotBlank
    private String resetCode;
    @NotBlank @Size(min = 4, max = 8)
    private String newPin;
}