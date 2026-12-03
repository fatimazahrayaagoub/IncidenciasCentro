package org.example.incidenciascentro.service;

import org.example.incidenciascentro.DTOs.IncidenciaRequest;
import org.example.incidenciascentro.entity.Estado;
import org.example.incidenciascentro.entity.Incidencia;
import org.example.incidenciascentro.entity.Usuario;
import org.example.incidenciascentro.repository.IncidenciaRepository;
import org.example.incidenciascentro.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class IncidenciaService {

    private final IncidenciaRepository incidenciaRepository;
    private final UsuarioRepository usuarioRepository;

    public IncidenciaService(IncidenciaRepository incidenciaRepository,
                             UsuarioRepository usuarioRepository) {
        this.incidenciaRepository = incidenciaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Incidencia crearIncidencia(IncidenciaRequest request, String emailAutor) {
        Usuario autor = usuarioRepository.findByEmail(emailAutor)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "No se encontró el usuario autenticado"));

        Incidencia incidencia = new Incidencia();
        incidencia.setTitulo(request.getTitulo());
        incidencia.setDescripcion(request.getDescripcion());
        incidencia.setEstado(Estado.ABIERTA);
        incidencia.setUsuario(autor);

        return incidenciaRepository.save(incidencia);
    }

    @Transactional(readOnly = true)
    public List<Incidencia> listarPropias(String emailAutor) {
        return incidenciaRepository.findByUsuario_EmailOrderByFechaCreacionDesc(emailAutor);
    }

    @Transactional(readOnly = true)
    public List<Incidencia> listarTodas() {
        return incidenciaRepository.findAllByOrderByFechaCreacionDesc();
    }

    @Transactional(readOnly = true)
    public Incidencia consultarPorId(Long id, Authentication autenticacion) {
        Incidencia incidencia = incidenciaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Incidencia no encontrada"));

        boolean puedeConsultarTodas = autenticacion.getAuthorities().stream()
                .anyMatch(autoridad ->
                        autoridad.getAuthority().equals("ROLE_TECNICO")
                                || autoridad.getAuthority().equals("ROLE_ADMIN"));

        boolean esSuya = incidencia.getUsuario().getEmail().equals(autenticacion.getName());
        if (!puedeConsultarTodas && !esSuya) {
            // Se devuelve 404 para no revelar que existe una incidencia ajena.
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Incidencia no encontrada");
        }

        return incidencia;
    }

    @Transactional
    public Incidencia cambiarEstado(Long id, Estado estadoNuevo) {
        Incidencia incidencia = incidenciaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Incidencia no encontrada"));

        incidencia.setEstado(estadoNuevo);
        return incidenciaRepository.save(incidencia);
    }

    @Transactional
    public void eliminar(Long id) {
        Incidencia incidencia = incidenciaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Incidencia no encontrada"));

        incidenciaRepository.delete(incidencia);
    }
}
