package org.example.incidenciascentro.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Setter @Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
public class Incidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String descripcion;

    @Column(nullable = false)
    private LocalDate fechaCreacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Estado estado;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private  Usuario usuario;

    @PrePersist
    public void prePersist(){
        if (fechaCreacion==null){
            fechaCreacion = LocalDate.now();
        }
    }

}
