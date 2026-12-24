package com.everrent.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.Principal;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuthController {
    public record Signup(@NotBlank @Email @Size(max=320) String email,
        @NotBlank @Size(min=8,max=72) String password, @NotBlank @Size(max=40) String nickname,
        @Pattern(regexp="(?:[0-9+ -]{7,30})?") String phone) {}
    public record Address(@NotBlank @Email @Size(max=320) String email) {}
    public record Verification(@NotBlank @Email @Size(max=320) String email,
        @NotNull @Pattern(regexp="[0-9]{6}") String code) {}
    public record Profile(String email, String nickname, String role) {}

    private final AuthService service;
    AuthController(AuthService service) { this.service=service; }

    @GetMapping("/api/auth/csrf")
    Map<String,String> csrf(CsrfToken token) { return Map.of("token",token.getToken()); }

    @PostMapping("/api/auth/register")
    ResponseEntity<Void> register(@RequestBody @Valid Signup body) {
        service.register(body);
        return ResponseEntity.status(201).build();
    }

    @PostMapping("/api/auth/resend")
    ResponseEntity<Void> resend(@RequestBody @Valid Address body) {
        service.resend(body.email());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/auth/verify")
    ResponseEntity<Void> verify(@RequestBody @Valid Verification body) {
        service.verify(body.email(),body.code());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/users/me")
    Profile me(Principal principal) { return service.profile(principal.getName()); }

    @ExceptionHandler(AuthService.Problem.class)
    ResponseEntity<Map<String,String>> problem(AuthService.Problem ex) {
        return ResponseEntity.status(ex.status).body(Map.of("message",ex.getMessage()));
    }
    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    ResponseEntity<Map<String,String>> invalid() {
        return ResponseEntity.badRequest().body(Map.of("message","입력값의 길이와 형식을 확인하세요."));
    }
}
