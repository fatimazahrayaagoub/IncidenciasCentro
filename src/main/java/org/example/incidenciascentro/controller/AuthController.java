package org.example.incidenciascentro.controller;

import jakarta.validation.Valid;
import org.example.incidenciascentro.DTOs.LoginRequest;
import org.example.incidenciascentro.DTOs.RegistroRequest;
import org.example.incidenciascentro.DTOs.TokenResponse;
import org.example.incidenciascentro.DTOs.UsuarioResponse;
import org.example.incidenciascentro.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest request) {
        return authService.registrar(request);
    }

    @PostMapping("/login")
    public TokenResponse iniciarSesion(@Valid @RequestBody LoginRequest request) {
        return authService.iniciarSesion(request);
    }
}
