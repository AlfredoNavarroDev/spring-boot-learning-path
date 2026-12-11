package com.alfredodev.miniproyectos9.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alfredodev.miniproyectos9.dto.LoginRequest;
import com.alfredodev.miniproyectos9.dto.RegistroRequest;
import com.alfredodev.miniproyectos9.dto.TokenResponse;
import com.alfredodev.miniproyectos9.dto.UsuarioResponse;
import com.alfredodev.miniproyectos9.service.AuthService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Registro y login con JWT")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        // TODO Paso 4: return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
        throw new UnsupportedOperationException("TODO"); // disparador Paso 4: POST /api/auth/registro debe devolver 201 con el UsuarioResponse
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        // TODO Paso 4: return ResponseEntity.ok(authService.login(request));
        throw new UnsupportedOperationException("TODO"); // disparador Paso 4: POST /api/auth/login debe devolver 200 con el TokenResponse
    }
}
