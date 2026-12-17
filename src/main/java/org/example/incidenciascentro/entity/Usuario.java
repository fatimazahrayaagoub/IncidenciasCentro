package org.example.incidenciascentro.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
public class Usuario implements UserDetails {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotEmpty
    @Column(length = 100)
    private String nombre;

    @NotEmpty
    @Column(length = 100)
    private String apellido;

    @NotBlank
    @Pattern(regexp = "^[0-9]{8}[A-Za-z]$",message = "el dni debe tener 9 caracteres")
    @Column(length = 9)
    @JsonIgnore
    private String dni;

    @Email(message = "lo que has introducido no es un email")
    @Column(length = 100)
    private String email;

    @Pattern(regexp = "^[6-9][0-9]{8}$" ,message = "lo que has introducido no es  un telefono")
    @Column(length = 15)
    @JsonIgnore
    private String telefono;

    @NotBlank
    @JsonIgnore
    private String password;

    private String roles;

    private boolean enabled=true;

    @OneToMany(mappedBy = "usuario" ,cascade = CascadeType.ALL,orphanRemoval = true,fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Incidencia> incidencias;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
      List<GrantedAuthority> authorities = new ArrayList<>();
      for(String role:roles.split(",")){
          authorities.add(new SimpleGrantedAuthority(role.trim()));
      }
      return authorities;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return UserDetails.super.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return UserDetails.super.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return UserDetails.super.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {
        return UserDetails.super.isEnabled();
    }
}
