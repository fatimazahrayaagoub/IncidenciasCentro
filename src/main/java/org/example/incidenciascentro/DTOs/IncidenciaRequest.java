package org.example.incidenciascentro.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class IncidenciaRequest {

    @NotBlank
    @Size(max = 100)
    private String titulo;

    @NotBlank
    private String descripcion;

}
