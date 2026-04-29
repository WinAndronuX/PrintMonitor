package com.winandronux.printmonitor.infrastructure.rest;

import com.winandronux.printmonitor.domain.model.User;
import com.winandronux.printmonitor.domain.port.in.UserManager;
import com.winandronux.printmonitor.infrastructure.rest.dto.LoginRequest;
import com.winandronux.printmonitor.infrastructure.rest.dto.LoginResponse;
import com.winandronux.printmonitor.infrastructure.security.jwt.JwtProvider;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserManager userManager;
    private final JwtProvider jwtProvider;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.username(),
                request.password()
            )
        );

        User user = userManager.findByUsername(request.username());
        String token = jwtProvider.generateToken(user);

        return new LoginResponse(token);
    }
}
