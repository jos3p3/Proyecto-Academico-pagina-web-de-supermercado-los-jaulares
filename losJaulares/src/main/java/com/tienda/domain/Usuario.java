package com.tienda.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "usuario")
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(nullable = false, unique = true, length = 30)
    @NotBlank(message = "El usuario no puede estar vacío.")
    @Size(max = 30, message = "El usuario no puede tener más de 30 caracteres.")
    private String username;

    // Se almacena encriptada con BCrypt
    @Column(nullable = false, length = 512)
    private String password;

    @Column(name = "primer_nombre", length = 30)
    @Size(max = 30, message = "El primer nombre no puede tener más de 30 caracteres.")
    private String primerNombre;

    @Column(name = "segundo_nombre", length = 30)
    @Size(max = 30, message = "El segundo nombre no puede tener más de 30 caracteres.")
    private String segundoNombre;

    @Column(nullable = false, unique = true, length = 75)
    @NotBlank(message = "El correo no puede estar vacío.")
    @Email(message = "El correo no tiene un formato válido.")
    @Size(max = 75, message = "El correo no puede tener más de 75 caracteres.")
    private String correo;

    @Column(length = 25)
    @Size(max = 25, message = "El teléfono no puede tener más de 25 caracteres.")
    private String telefono;

    @Column(name = "ruta_imagen", length = 1024)
    private String rutaImagen;

    @Column(nullable = false)
    private boolean activo = true;

    // Relación muchos a muchos con Rol mediante la tabla usuario_rol
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "usuario_rol",
            joinColumns = @JoinColumn(name = "id_usuario"),
            inverseJoinColumns = @JoinColumn(name = "id_rol"))
    private Set<Rol> roles = new HashSet<>();

    /* Nombre que se muestra en Ajustes / Perfil */
    public String getNombreMostrar() {
        if (primerNombre != null && !primerNombre.isBlank()) {
            return primerNombre;
        }
        return username;
    }

    public String getNombreCompleto() {
        String nombre = (primerNombre == null ? "" : primerNombre) + " " + (segundoNombre == null ? "" : segundoNombre);
        return nombre.isBlank() ? username : nombre.trim();
    }

    public String getImagenMostrar() {
        return rutaImagen == null || rutaImagen.isBlank() ? "/img/iconos/avatar.png" : rutaImagen;
    }

    public boolean tieneRol(String nombreRol) {
        return roles != null && roles.stream().anyMatch(r -> r.getRol().equalsIgnoreCase(nombreRol));
    }

    public boolean isAdmin() {
        return tieneRol("ADMIN");
    }

    public String getRolesTexto() {
        return roles == null ? "" : String.join(", ", roles.stream().map(Rol::getRol).sorted().toList());
    }
}
