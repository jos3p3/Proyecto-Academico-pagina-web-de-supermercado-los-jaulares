package com.tienda.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.*;

/* Mensajes del chat de soporte */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "mensaje")
public class Mensaje implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mensaje")
    private Integer idMensaje;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 500)
    @NotBlank
    @Size(max = 500)
    private String texto;

    // true = respuesta del equipo de soporte, false = mensaje del cliente
    @Column(name = "de_soporte", nullable = false)
    private boolean deSoporte;

    @Column(nullable = false)
    private LocalDateTime fecha;
}
