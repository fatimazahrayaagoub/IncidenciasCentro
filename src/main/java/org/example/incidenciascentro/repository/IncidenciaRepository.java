package org.example.incidenciascentro.repository;

import org.example.incidenciascentro.entity.Incidencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidenciaRepository extends JpaRepository<Incidencia,Long> {
    List<Incidencia> findByUsuario_EmailOrderByFechaCreacionDesc(String email);
    List<Incidencia> findAllByOrderByFechaCreacionDesc();
}
