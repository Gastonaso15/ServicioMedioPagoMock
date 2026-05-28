package com.mediopago.mock.model;

public class RespuestaPago {

    private EstadoPago estado;

    public RespuestaPago() {
    }

    public RespuestaPago(EstadoPago estado) {
        this.estado = estado;
    }

    public EstadoPago getEstado() {
        return estado;
    }

    public void setEstado(EstadoPago estado) {
        this.estado = estado;
    }
}
