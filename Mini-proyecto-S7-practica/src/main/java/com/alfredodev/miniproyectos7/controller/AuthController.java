package com.alfredodev.miniproyectos7.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alfredodev.miniproyectos7.dto.LoginRequest;
import com.alfredodev.miniproyectos7.dto.RegistroRequest;
import com.alfredodev.miniproyectos7.dto.TokenResponse;
import com.alfredodev.miniproyectos7.dto.UsuarioResponse;
import com.alfredodev.miniproyectos7.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        // TODO (Paso 6): delegar en authService.registrar(request) y devolver 201 CREATED con el resultado
        throw new UnsupportedOperationException("TODO"); // Disparador PASO 6: POST /api/auth/registro -> 201
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        // TODO (Paso 6): delegar en authService.login(request) y devolver 200 OK con el resultado
        throw new UnsupportedOperationException("TODO"); // Disparador PASO 6: POST /api/auth/login -> 200
    }
}
