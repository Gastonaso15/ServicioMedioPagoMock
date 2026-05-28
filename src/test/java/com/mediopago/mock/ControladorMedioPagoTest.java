package com.mediopago.mock;

import com.mediopago.mock.service.ServicioMedioPago;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ControladorMedioPagoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ServicioMedioPago servicioMedioPago;

    @BeforeEach
    void limpiarEstado() {
        servicioMedioPago.limpiarEstado();
    }

    @Test
    void deberiaAprobarTarjetaConfiguradaComoExitosa() throws Exception {
        mockMvc.perform(post("/api/pagos/autorizar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idCliente": "cli-1",
                                  "numeroTarjeta": "4111111111111111",
                                  "monto": 100.50
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADO"));
    }

    @Test
    void deberiaBloquearNuevasCargasLuegoDeUnRechazoFijo() throws Exception {
        String body = """
                {
                  "idCliente": "cli-2",
                  "numeroTarjeta": "4000000000000002",
                  "monto": 99.99
                }
                """;

        mockMvc.perform(post("/api/pagos/autorizar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.estado").value("RECHAZADO"));

        mockMvc.perform(post("/api/pagos/autorizar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.estado").value("RECHAZADO"));
    }

    @Test
    void deberiaPermitirNuevaCargaLuegoDePagarDeuda() throws Exception {
        String body = """
                {
                  "idCliente": "cli-3",
                  "numeroTarjeta": "4000000000000002",
                  "monto": 80.00
                }
                """;

        mockMvc.perform(post("/api/pagos/autorizar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isPaymentRequired());

        mockMvc.perform(post("/api/pagos/deuda/pagar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "numeroTarjeta": "4000000000000002"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADO"));

        mockMvc.perform(post("/api/pagos/autorizar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.estado").value("RECHAZADO"));
    }
}
