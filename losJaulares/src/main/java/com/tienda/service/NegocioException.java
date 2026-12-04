package com.tienda.service;

/*
 * Excepción de reglas de negocio. Lleva la llave del mensaje (messages.properties)
 * para que el controlador lo muestre en el idioma seleccionado.
 */
public class NegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String codigo;
    private final transient Object[] argumentos;

    public NegocioException(String codigo, Object... argumentos) {
        super(codigo);
        this.codigo = codigo;
        this.argumentos = argumentos;
    }

    public String getCodigo() {
        return codigo;
    }

    public Object[] getArgumentos() {
        return argumentos;
    }
}
