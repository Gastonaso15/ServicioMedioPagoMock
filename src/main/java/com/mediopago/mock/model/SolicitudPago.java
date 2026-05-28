package com.mediopago.mock.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public class SolicitudPago {

    @NotBlank(message = "El idCliente es obligatorio")
    private String idCliente;

    @NotBlank(message = "El numero de tarjeta es obligatorio")
    @Pattern(regexp = "\\d{16}", message = "El numero de tarjeta debe tener 16 digitos")
    private String numeroTarjeta;

    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
    private BigDecimal monto;

    public SolicitudPago() {
    }

    public String getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(String idCliente) {
        this.idCliente = idCliente;
    }

    public String getNumeroTarjeta() {
        return numeroTarjeta;
    }

    public void setNumeroTarjeta(String numeroTarjeta) {
        this.numeroTarjeta = numeroTarjeta;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }
}
