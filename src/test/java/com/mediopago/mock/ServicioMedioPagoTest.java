package com.mediopago.mock;

import com.mediopago.mock.model.EstadoPago;
import com.mediopago.mock.model.RespuestaPago;
import com.mediopago.mock.model.SolicitudPago;
import com.mediopago.mock.service.ServicioMedioPago;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServicioMedioPagoTest {

    private ServicioMedioPago servicioMedioPago;

    @BeforeEach
    void setUp() {
        servicioMedioPago = new ServicioMedioPago();
        servicioMedioPago.limpiarEstado();
    }

    @Test
    void deberiaAprobarTarjetaConfiguradaComoExitosa() {
        RespuestaPago respuesta = servicioMedioPago.autorizarPago(crearSolicitud("4111111111111111"));
        assertEquals(EstadoPago.APROBADO, respuesta.getEstado());
    }

    @Test
    void deberiaBloquearNuevasCargasLuegoDeUnRechazoFijo() {
        RespuestaPago primera = servicioMedioPago.autorizarPago(crearSolicitud("4000000000000002"));
        RespuestaPago segunda = servicioMedioPago.autorizarPago(crearSolicitud("4000000000000002"));
        assertEquals(EstadoPago.RECHAZADO, primera.getEstado());
        assertEquals(EstadoPago.RECHAZADO, segunda.getEstado());
    }

    @Test
    void deberiaPermitirNuevaCargaLuegoDePagarDeuda() {
        servicioMedioPago.autorizarPago(crearSolicitud("4000000000000002"));
        RespuestaPago pagoDeuda = servicioMedioPago.pagarDeuda("4000000000000002");
        RespuestaPago nuevaCarga = servicioMedioPago.autorizarPago(crearSolicitud("4000000000000002"));
        assertEquals(EstadoPago.APROBADO, pagoDeuda.getEstado());
        assertEquals(EstadoPago.RECHAZADO, nuevaCarga.getEstado());
    }

    private SolicitudPago crearSolicitud(String numeroTarjeta) {
        SolicitudPago solicitud = new SolicitudPago();
        solicitud.setIdCliente("cliente-test");
        solicitud.setNumeroTarjeta(numeroTarjeta);
        solicitud.setMonto(BigDecimal.TEN);
        return solicitud;
    }
}
