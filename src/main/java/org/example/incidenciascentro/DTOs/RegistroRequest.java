package org.example.incidenciascentro.DTOs;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegistroRequest {

    @NotBlank
    @Size(max = 100)
    private String nombre;

    @NotBlank
    @Size(max = 100)
    private String apellido;

    @NotBlank
    @Pattern(regexp = "^[0-9]{8}[A-Za-z]$")
    private String dni;

    @NotBlank
    @Email
    @Size(max = 100)
    private String email;

    private String telefono;

    @NotBlank
    @Size(min = 8, max = 72)
    private String password;
}
