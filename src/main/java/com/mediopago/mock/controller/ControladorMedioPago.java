package com.mediopago.mock.controller;

import com.mediopago.mock.model.EstadoPago;
import com.mediopago.mock.model.RespuestaPago;
import com.mediopago.mock.model.SolicitudPago;
import com.mediopago.mock.model.SolicitudPagoDeuda;
import com.mediopago.mock.service.ServicioMedioPago;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pagos")
public class ControladorMedioPago {

    private final ServicioMedioPago servicioMedioPago;

    public ControladorMedioPago(ServicioMedioPago servicioMedioPago) {
        this.servicioMedioPago = servicioMedioPago;
    }


    /* este num de tarjeta retorna siempre aprobado, este numero siempre retorna rechazado 4000000000000002
    cualquier otro numero esta randomizado
    curl -X POST "http://localhost:8080/api/pagos/autorizar" \
      -H "Content-Type: application/json" \
      -d '{
        "idCliente": "cli-1",
        "numeroTarjeta": "4111111111111111",
        "monto": 100.50
      }'
     */

    @PostMapping("/autorizar")
    public ResponseEntity<RespuestaPago> autorizarPago(@Valid @RequestBody SolicitudPago solicitudPago) {
        RespuestaPago respuesta = servicioMedioPago.autorizarPago(solicitudPago);
        HttpStatus status = respuesta.estado() == EstadoPago.APROBADO ? HttpStatus.OK : HttpStatus.PAYMENT_REQUIRED;
        return ResponseEntity.status(status).body(respuesta);
    }


    /*curl -X POST "http://localhost:8080/api/pagos/deuda/pagar" \
      -H "Content-Type: application/json" \
      -d '{
        "numeroTarjeta": "4000000000000002"
      }'
      */

    @PostMapping("/deuda/pagar")
    public ResponseEntity<RespuestaPago> pagarDeuda(@Valid @RequestBody SolicitudPagoDeuda solicitud) {
        RespuestaPago respuesta = servicioMedioPago.pagarDeuda(solicitud.numeroTarjeta());
        return ResponseEntity.ok(respuesta);
    }
}
