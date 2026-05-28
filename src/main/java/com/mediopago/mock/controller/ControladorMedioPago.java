package com.mediopago.mock.controller;

import com.mediopago.mock.model.EstadoPago;
import com.mediopago.mock.model.RespuestaPago;
import com.mediopago.mock.model.SolicitudPago;
import com.mediopago.mock.model.SolicitudPagoDeuda;
import com.mediopago.mock.service.ServicioMedioPago;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/pagos")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ControladorMedioPago {

    @Inject
    private ServicioMedioPago servicioMedioPago;

    /*
      este num de tarjeta retorna siempre aprobado, este numero siempre retorna rechazado 4000000000000002
      cualquier otro numero esta randomizado
      curl -X POST "http://localhost:8080/ServicioMedioPagoMock-1.0.0/api/pagos/autorizar" \
        -H "Content-Type: application/json" \
        -d '{
          "idCliente": "cli-1",
          "numeroTarjeta": "4111111111111111",
          "monto": 100.50
        }'
     */
    @POST
    @Path("/autorizar")
    public Response autorizarPago(@Valid SolicitudPago solicitudPago) {
        RespuestaPago respuesta = servicioMedioPago.autorizarPago(solicitudPago);
        int status = respuesta.getEstado() == EstadoPago.APROBADO ? Response.Status.OK.getStatusCode() : Response.Status.PAYMENT_REQUIRED.getStatusCode();
        return Response.status(status).entity(respuesta).build();
    }

    /*
      curl -X POST "http://localhost:8080/ServicioMedioPagoMock-1.0.0/api/pagos/deuda/pagar" \
        -H "Content-Type: application/json" \
        -d '{
          "numeroTarjeta": "4000000000000002"
        }'
     */
    @POST
    @Path("/deuda/pagar")
    public Response pagarDeuda(@Valid SolicitudPagoDeuda solicitud) {
        RespuestaPago respuesta = servicioMedioPago.pagarDeuda(solicitud.getNumeroTarjeta());
        return Response.ok(respuesta).build();
    }
}
