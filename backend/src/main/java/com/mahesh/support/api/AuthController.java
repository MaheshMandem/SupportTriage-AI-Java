package com.mahesh.support.api;

import com.mahesh.support.api.dto.SupportDtos.AuthResponse;
import com.mahesh.support.api.dto.SupportDtos.LoginRequest;
import com.mahesh.support.security.DemoSupportUsers;
import com.mahesh.support.security.JwtService;
import com.mahesh.support.security.SupportUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final DemoSupportUsers users;
    private final JwtService jwtService;

    public AuthController(DemoSupportUsers users, JwtService jwtService) {
        this.users = users;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        SupportUser user = users.authenticate(request.username(), request.password())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        return new AuthResponse(jwtService.generateToken(user), user.username(), user.displayName(), user.role());
    }
}
