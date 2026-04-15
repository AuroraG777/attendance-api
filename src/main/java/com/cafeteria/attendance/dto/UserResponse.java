package com.cafeteria.attendance.dto;

import java.util.UUID;

public record UserResponse(
    UUID   id,
    String username,
    String fullName,
    String role,
    boolean active
) {}
