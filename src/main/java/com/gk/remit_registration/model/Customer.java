package com.gk.remit_registration.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

@Entity
@Table(name = "customers")
@Data
public class Customer {


    @Id
    @Column(name = "uid", nullable = false, length = 128)
    private String uid;  // Firebase UID as primary key

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String phone;

    @Column(name = "pin_hash", nullable = false)
    private String pinHash;

    @Column(name = "reset_code")
    private String resetCode;

    @Column(name = "reset_code_expires_at")
    private Instant resetCodeExpiresAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

}
