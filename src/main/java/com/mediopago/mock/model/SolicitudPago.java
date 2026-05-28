package com.mediopago.mock.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record SolicitudPago(
        @NotBlank(message = "El idCliente es obligatorio")
        String idCliente,
        @NotBlank(message = "El numero de tarjeta es obligatorio")
        @Pattern(regexp = "\\d{16}", message = "El numero de tarjeta debe tener 16 digitos")
        String numeroTarjeta,
        @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
        BigDecimal monto
) {
}
