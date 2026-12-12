package com.rincongurumi.backend.dto;

import com.rincongurumi.backend.enums.Role;

public record AuthResponse(
        String token,
        String email,
        String name,
        Role role
) {}
