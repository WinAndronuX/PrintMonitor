package com.winandronux.printmonitor.infrastructure.rest.dto;

import com.winandronux.printmonitor.domain.model.Role;
import java.util.UUID;

public record UserResponse(UUID id, String username, Role role) {}
