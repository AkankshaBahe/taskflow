package com.akanksha.taskflow.web;

import com.akanksha.taskflow.domain.User;
import com.akanksha.taskflow.repo.UserRepository;
import com.akanksha.taskflow.security.CurrentUser;
import com.akanksha.taskflow.security.JwtService;
import com.akanksha.taskflow.web.dto.AuthResponse;
import com.akanksha.taskflow.web.dto.LoginRequest;
import com.akanksha.taskflow.web.dto.RegisterRequest;
import com.akanksha.taskflow.web.dto.UserResponse;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final CurrentUser currentUser;

    public AuthController(
            UserRepository users, PasswordEncoder encoder, JwtService jwt, CurrentUser currentUser) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
        this.currentUser = currentUser;
    }

    @PostMapping("/auth/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with that email already exists");
        }
        User saved = users.save(new User(email, request.displayName().trim(),
                encoder.encode(request.password())));
        AuthResponse body = new AuthResponse(
                jwt.issue(saved.getEmail()), jwt.ttlSeconds(), UserResponse.from(saved));
        return ResponseEntity.created(URI.create("/api/users/" + saved.getId())).body(body);
    }

    @PostMapping("/auth/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        User user = users.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        if (!encoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Wrong email or password");
        }
        return new AuthResponse(jwt.issue(user.getEmail()), jwt.ttlSeconds(), UserResponse.from(user));
    }

    @GetMapping("/me")
    public UserResponse me() {
        return UserResponse.from(currentUser.require());
    }

    @GetMapping("/health")
    public String health() {
        return "ok";
    }
}
