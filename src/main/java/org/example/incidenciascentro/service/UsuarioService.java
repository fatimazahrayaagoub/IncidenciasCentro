package org.example.incidenciascentro.service;

import org.example.incidenciascentro.DTOs.CambiarRolRequest;
import org.example.incidenciascentro.DTOs.UsuarioResponse;
import org.example.incidenciascentro.entity.Usuario;
import org.example.incidenciascentro.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarUsuarios() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        List<UsuarioResponse> respuestas = new ArrayList<>();

        for (Usuario usuario : usuarios) {
            UsuarioResponse respuesta = new UsuarioResponse(
                    usuario.getId(),
                    usuario.getNombre(),
                    usuario.getApellido(),
                    usuario.getEmail(),
                    usuario.getRoles()
            );
            respuestas.add(respuesta);
        }

        return respuestas;
    }

    @Transactional
    public UsuarioResponse cambiarRol(Long id, CambiarRolRequest request) {
        if (request == null || request.rol() == null
                || (!request.rol().equals("ROLE_USER")
                && !request.rol().equals("ROLE_TECNICO")
                && !request.rol().equals("ROLE_ADMIN"))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El rol debe ser ROLE_USER, ROLE_TECNICO o ROLE_ADMIN");
        }

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        usuario.setRoles(request.rol());
        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        return new UsuarioResponse(
                usuarioGuardado.getId(),
                usuarioGuardado.getNombre(),
                usuarioGuardado.getApellido(),
                usuarioGuardado.getEmail(),
                usuarioGuardado.getRoles()
        );
    }
}
