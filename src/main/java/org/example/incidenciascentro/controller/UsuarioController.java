package org.example.incidenciascentro.controller;

import org.example.incidenciascentro.DTOs.CambiarRolRequest;
import org.example.incidenciascentro.DTOs.UsuarioResponse;
import org.example.incidenciascentro.service.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listarUsuarios() {
        List<UsuarioResponse> usuarios = usuarioService.listarUsuarios();
        return ResponseEntity.ok(usuarios);
    }

    @PutMapping("/{id}/rol")
    public ResponseEntity<UsuarioResponse> cambiarRol(
            @PathVariable Long id,
            @RequestBody CambiarRolRequest request) {
        UsuarioResponse usuario = usuarioService.cambiarRol(id, request);
        return ResponseEntity.ok(usuario);
    }
}
