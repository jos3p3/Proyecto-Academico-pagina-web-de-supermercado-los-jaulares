package com.tienda.domain;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/* Datos del formulario "Confirmación de compra" (no es una entidad) */
@Getter
@Setter
@NoArgsConstructor
public class DatosPago implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull
    private TipoEntrega tipoEntrega = TipoEntrega.DOMICILIO;

    @Size(max = 50)
    private String provincia;
    @Size(max = 50)
    private String canton;
    @Size(max = 50)
    private String distrito;

    @NotBlank(message = "Debe indicar un correo electrónico.")
    @Email(message = "El correo no tiene un formato válido.")
    @Size(max = 75)
    private String correo;

    @NotNull
    private MetodoPago metodoPago = MetodoPago.TARJETA;

    // Datos de la tarjeta: se validan pero nunca se guardan completos
    private String numeroTarjeta;
    private String vencimiento;
    private String cvc;
    @Size(max = 75)
    private String titularTarjeta;

    // Dirección de facturación
    @Size(max = 50)
    private String distritoFacturacion;
    @Size(max = 50)
    private String ciudad;
    @Size(max = 20)
    private String codigoPostal;
}
