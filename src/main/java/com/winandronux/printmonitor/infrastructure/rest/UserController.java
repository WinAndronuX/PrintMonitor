package com.winandronux.printmonitor.infrastructure.rest;

import com.winandronux.printmonitor.domain.model.User;
import com.winandronux.printmonitor.domain.port.in.UserManager;
import com.winandronux.printmonitor.infrastructure.rest.dto.ChangePasswordRequest;
import com.winandronux.printmonitor.infrastructure.rest.dto.UserCreateRequest;
import com.winandronux.printmonitor.infrastructure.rest.dto.UserResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserManager userManager;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPERUSER')")
    public UserResponse createUser(
        @Valid @RequestBody UserCreateRequest request
    ) {
        User user = new User(
            null,
            request.username(),
            request.password(),
            request.role()
        );
        User created = userManager.createUser(user);
        return new UserResponse(
            created.id(),
            created.username(),
            created.role()
        );
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPERUSER')")
    public List<UserResponse> getAllUsers() {
        return userManager
            .findAll()
            .stream()
            .map(u -> new UserResponse(u.id(), u.username(), u.role()))
            .collect(Collectors.toList());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPERUSER')")
    public void deleteUser(@PathVariable UUID id) {
        userManager.deleteUser(id);
    }

    @PatchMapping("/{id}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(
        @PathVariable UUID id,
        @Valid @RequestBody ChangePasswordRequest request
    ) {
        userManager.changePassword(id, request.newPassword());
    }
}
