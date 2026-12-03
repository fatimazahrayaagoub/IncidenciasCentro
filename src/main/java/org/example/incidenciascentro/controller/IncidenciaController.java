package org.example.incidenciascentro.controller;

import jakarta.validation.Valid;
import org.example.incidenciascentro.DTOs.IncidenciaRequest;
import org.example.incidenciascentro.entity.Estado;
import org.example.incidenciascentro.entity.Incidencia;
import org.example.incidenciascentro.service.IncidenciaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incidencias")
public class IncidenciaController {

    private final IncidenciaService incidenciaService;

    public IncidenciaController(IncidenciaService incidenciaService) {
        this.incidenciaService = incidenciaService;
    }

    // USER, TECNICO y ADMIN pueden crear; el autor sale del token.
    @PostMapping
    public ResponseEntity<Incidencia> crearIncidencia(
            @Valid @RequestBody IncidenciaRequest request,
            Authentication autenticacion) {
        Incidencia creada = incidenciaService.crearIncidencia(request, autenticacion.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    // Todos pueden consultar su listado propio.
    @GetMapping
    public ResponseEntity< List<Incidencia>> listarPropias(Authentication autenticacion) {
        List<Incidencia> incidencias = incidenciaService.listarPropias(autenticacion.getName());
        return ResponseEntity.ok(incidencias);
    }

    // Solo TECNICO y ADMIN pueden consultar el listado completo.
    @GetMapping("/todas")
    @PreAuthorize("hasAnyRole('TECNICO', 'ADMIN')")
    public ResponseEntity< List<Incidencia>> listarTodas() {
        List<Incidencia> incidencias = incidenciaService.listarTodas();
        return ResponseEntity.ok(incidencias);
    }

    // Un USER solo puede consultar una incidencia propia.
    // TECNICO y ADMIN también pueden consultar incidencias ajenas.
    @GetMapping("/{id}")
    public ResponseEntity<Incidencia> consultarPorId(
            @PathVariable Long id,
            Authentication autenticacion) {
        Incidencia incidencia = incidenciaService.consultarPorId(id, autenticacion);
        return ResponseEntity.ok(incidencia);
    }

    // Solo TECNICO y ADMIN pueden cambiar el estado.
    @PutMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('TECNICO', 'ADMIN')")
    public ResponseEntity<Incidencia> cambiarEstado(
            @PathVariable Long id,
            @RequestBody Estado estado) {
        Incidencia incidencia = incidenciaService.cambiarEstado(id, estado);
        return ResponseEntity.ok(incidencia);
    }

    // Solo ADMIN puede eliminar.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        incidenciaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
