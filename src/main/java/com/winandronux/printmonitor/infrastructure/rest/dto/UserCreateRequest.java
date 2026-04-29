package com.winandronux.printmonitor.infrastructure.rest.dto;

import com.winandronux.printmonitor.domain.model.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserCreateRequest(
    @NotBlank String username,
    @NotBlank String password,
    @NotNull Role role
) {}
