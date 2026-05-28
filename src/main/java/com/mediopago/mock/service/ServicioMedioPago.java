package com.mediopago.mock.service;

import com.mediopago.mock.model.EstadoPago;
import com.mediopago.mock.model.RespuestaPago;
import com.mediopago.mock.model.SolicitudPago;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ServicioMedioPago {

    private final int ratioAprobados;
    private final int ratioRechazados;
    private final Map<String, EstadoPago> comportamientoTarjetasFijas;
    private final Set<String> tarjetasConDeudaPendiente = ConcurrentHashMap.newKeySet();

    public ServicioMedioPago(
            @Value("${mock.payment.accepted-ratio:5}") int ratioAprobados,
            @Value("${mock.payment.rejected-ratio:1}") int ratioRechazados) {
        this.ratioAprobados = ratioAprobados;
        this.ratioRechazados = ratioRechazados;
        this.comportamientoTarjetasFijas = Map.of(
                "4111111111111111", EstadoPago.APROBADO,
                "4000000000000002", EstadoPago.RECHAZADO
        );
    }

    public RespuestaPago autorizarPago(SolicitudPago solicitudPago) {
        String numeroTarjeta = solicitudPago.numeroTarjeta();
        if (tarjetasConDeudaPendiente.contains(numeroTarjeta)) {
            return new RespuestaPago(EstadoPago.RECHAZADO);
        }

        EstadoPago resultado = resolverEstadoPago(numeroTarjeta);
        if (resultado == EstadoPago.APROBADO) {
            return new RespuestaPago(EstadoPago.APROBADO);
        }

        tarjetasConDeudaPendiente.add(numeroTarjeta);
        return new RespuestaPago(EstadoPago.RECHAZADO);
    }

    public RespuestaPago pagarDeuda(String numeroTarjeta) {
        tarjetasConDeudaPendiente.remove(numeroTarjeta);
        return new RespuestaPago(EstadoPago.APROBADO);
    }

    public void limpiarEstado() {
        tarjetasConDeudaPendiente.clear();
    }

    private EstadoPago resolverEstadoPago(String numeroTarjeta) {
        EstadoPago estadoFijo = comportamientoTarjetasFijas.get(numeroTarjeta);
        if (estadoFijo != null) {
            return estadoFijo;
        }

        int total = ratioAprobados + ratioRechazados;
        int valorAleatorio = ThreadLocalRandom.current().nextInt(total);
        return valorAleatorio < ratioAprobados ? EstadoPago.APROBADO : EstadoPago.RECHAZADO;
    }
}
