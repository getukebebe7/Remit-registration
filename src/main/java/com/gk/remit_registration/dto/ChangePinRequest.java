package com.gk.remit_registration.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangePinRequest {
    @NotBlank
    private String oldPin;
    @NotBlank @Size(min = 4, max = 8)
    private String newPin;
}