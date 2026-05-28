package com.mediopago.mock.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record SolicitudPagoDeuda(
        @NotBlank(message = "El numero de tarjeta es obligatorio")
        @Pattern(regexp = "\\d{16}", message = "El numero de tarjeta debe tener 16 digitos")
        String numeroTarjeta
) {
}
