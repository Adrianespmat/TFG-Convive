package es.convive.backend;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PruebaLiquidacionesTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void losBalancesVuelvenACeroAlRegistrarLosPagos() throws Exception {
        String tokenAdmin = registrar("admin-pagos");
        String respuestaPiso = crearPiso(tokenAdmin);
        String codigo = JsonPath.read(respuestaPiso, "$.piso.codigoInvitacion");
        String idAdmin = JsonPath.read(respuestaPiso, "$.integrantes[0].usuarioId").toString();
        String tokenMiembro = registrar("miembro-pagos");
        String idMiembro = JsonPath.read(unirse(tokenMiembro, codigo), "$.integrantes[1].usuarioId").toString();
        crearGasto(tokenAdmin, idAdmin, idAdmin + "," + idMiembro, "40.00", "2026-10-01");

        registrarPago(tokenMiembro, idMiembro, idAdmin, "20.00")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.importe").value(20.00));

        mockMvc.perform(get("/api/balances").header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balances[0].balance").value(0.00))
                .andExpect(jsonPath("$.balances[1].balance").value(0.00));
        mockMvc.perform(get("/api/balances/liquidacion").header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagos.length()").value(0));
        mockMvc.perform(get("/api/liquidaciones").header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void rechazaPagosNoValidosODeTerceros() throws Exception {
        String tokenAdmin = registrar("admin-pagos-invalidos");
        String respuestaPiso = crearPiso(tokenAdmin);
        String codigo = JsonPath.read(respuestaPiso, "$.piso.codigoInvitacion");
        String idAdmin = JsonPath.read(respuestaPiso, "$.integrantes[0].usuarioId").toString();
        String idUno = JsonPath.read(unirse(registrar("pagos-uno"), codigo), "$.integrantes[1].usuarioId").toString();
        String tokenDos = registrar("pagos-dos");
        unirse(tokenDos, codigo);

        registrarPago(tokenAdmin, idAdmin, idAdmin, "5.00").andExpect(status().isBadRequest());
        registrarPago(tokenAdmin, idAdmin, idUno, "0.00").andExpect(status().isBadRequest());
        registrarPago(tokenDos, idUno, idAdmin, "5.00").andExpect(status().isForbidden());
    }

    private ResultActions registrarPago(String token, String pagador, String receptor, String importe) throws Exception {
        return mockMvc.perform(post("/api/liquidaciones")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pagadorUsuarioId\":" + pagador + ",\"receptorUsuarioId\":" + receptor
                        + ",\"importe\":\"" + importe + "\",\"fecha\":\"2026-10-20\"}"));
    }

    private String registrar(String prefijo) throws Exception {
        String correo = prefijo + "+" + UUID.randomUUID() + "@example.com";
        String respuesta = mockMvc.perform(post("/api/autenticacion/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"" + prefijo + "\",\"correo\":\"" + correo + "\",\"contrasena\":\"segura123\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }

    private String crearPiso(String token) throws Exception {
        return mockMvc.perform(post("/api/pisos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Piso balances\",\"direccion\":\"Calle balances 1\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
    }

    private String unirse(String token, String codigo) throws Exception {
        return mockMvc.perform(post("/api/pisos/unirse")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigoInvitacion\":\"" + codigo + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private void crearGasto(String token, String pagador, String participantes,
                            String importe, String fecha) throws Exception {
        mockMvc.perform(post("/api/gastos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"concepto\":\"Gasto balance\",\"importe\":\"" + importe
                                + "\",\"fecha\":\"" + fecha + "\",\"categoria\":\"OTROS\",\"pagadorUsuarioId\":"
                                + pagador + ",\"participantesUsuarioIds\":[" + participantes + "]}"))
                .andExpect(status().isCreated());
    }
}
