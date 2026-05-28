package com.mediopago.mock.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class SolicitudPagoDeuda {

    @NotBlank(message = "El numero de tarjeta es obligatorio")
    @Pattern(regexp = "\\d{16}", message = "El numero de tarjeta debe tener 16 digitos")
    private String numeroTarjeta;

    public SolicitudPagoDeuda() {
    }

    public String getNumeroTarjeta() {
        return numeroTarjeta;
    }

    public void setNumeroTarjeta(String numeroTarjeta) {
        this.numeroTarjeta = numeroTarjeta;
    }
}
