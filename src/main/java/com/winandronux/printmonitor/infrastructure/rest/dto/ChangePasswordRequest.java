package com.winandronux.printmonitor.infrastructure.rest.dto;

import jakarta.validation.constraints.NotBlank;

public record ChangePasswordRequest(@NotBlank String newPassword) {}
