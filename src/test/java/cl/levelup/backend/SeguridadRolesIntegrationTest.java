package cl.levelup.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verifica la matriz de permisos por rol, la renovación de tokens y las validaciones, usando la BD H2 del perfil "dev". */
@SpringBootTest(properties = "app.pago.tasa-exito=1") // pago siempre aprobado, sin importar lo que diga application-dev.properties
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class SeguridadRolesIntegrationTest {

    static final String ADMIN = "admin.levelup@gmail.com";
    static final String VENDEDOR = "vendedor.levelup@gmail.com";
    static final String CLIENTE = "cliente.levelup@gmail.com";

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    private JsonNode login(String correo, String password) throws Exception {
        String body = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"" + correo + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return mapper.readTree(body);
    }

    private String token(String correo, String password) throws Exception {
        return "Bearer " + login(correo, password).get("token").asText();
    }

    private String registro(String run, String correo, String clave) {
        return "{\"run\":\"" + run + "\",\"nombre\":\"Ana\",\"apellidos\":\"Pérez Soto\",\"correo\":\"" + correo + "\","
                + "\"password\":\"" + clave + "\",\"direccion\":\"Calle 1\",\"region\":\"Región Metropolitana de Santiago\",\"comuna\":\"Santiago\"}";
    }

    @Test
    void loginIncorrectoDevuelve401() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"" + ADMIN + "\",\"password\":\"mala\"}")).andExpect(status().isUnauthorized());
    }

    @Test
    void catalogoEsPublico() throws Exception {
        mvc.perform(get("/api/v1/productos")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/productos/JM001")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/productos/NOEXISTE")).andExpect(status().isNotFound());
    }

    @Test
    void sinTokenNoSePuedeVerOrdenesNiUsuarios() throws Exception {
        mvc.perform(get("/api/v1/boletas")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/usuarios")).andExpect(status().isUnauthorized());
    }

    @Test
    void clienteSoloTienda() throws Exception {
        String t = token(CLIENTE, "cliente");
        mvc.perform(get("/api/v1/boletas").header("Authorization", t)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/usuarios").header("Authorization", t)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/productos/criticos").header("Authorization", t)).andExpect(status().isForbidden());
    }

    @Test
    void vendedorVeProductosYOrdenesPeroNoModifica() throws Exception {
        String t = token(VENDEDOR, "vendedor");
        mvc.perform(get("/api/v1/productos").header("Authorization", t)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/boletas").header("Authorization", t)).andExpect(status().isOk());
        mvc.perform(delete("/api/v1/productos/JM001").header("Authorization", t)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/usuarios").header("Authorization", t)).andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/categorias").header("Authorization", t).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"X\"}")).andExpect(status().isForbidden());
    }

    @Test
    void adminTieneAccesoTotal() throws Exception {
        String t = token(ADMIN, "admin");
        mvc.perform(get("/api/v1/usuarios").header("Authorization", t)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/boletas").header("Authorization", t)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/productos/criticos").header("Authorization", t)).andExpect(status().isOk());
    }

    // ---------- renovación de tokens ----------

    @Test
    void loginEntregaTokenDeAccesoYDeRenovacion() throws Exception {
        JsonNode r = login(ADMIN, "admin");
        assertTrue(r.get("token").asText().length() > 20);
        assertTrue(r.get("refreshToken").asText().length() > 20);
        assertNotEquals(r.get("token").asText(), r.get("refreshToken").asText());
    }

    @Test
    void refreshEntregaNuevosTokensValidos() throws Exception {
        String refresh = login(ADMIN, "admin").get("refreshToken").asText();
        String body = mvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.usuario.rol").value("ADMIN"))
                .andReturn().getResponse().getContentAsString();
        String nuevoAcceso = mapper.readTree(body).get("token").asText();
        mvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer " + nuevoAcceso)).andExpect(status().isOk());
    }

    @Test
    void elTokenDeRenovacionNoSirveComoTokenDeAcceso() throws Exception {
        String refresh = login(ADMIN, "admin").get("refreshToken").asText();
        mvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer " + refresh)).andExpect(status().isUnauthorized());
    }

    @Test
    void elTokenDeAccesoNoSirveParaRenovar() throws Exception {
        String acceso = login(ADMIN, "admin").get("token").asText();
        mvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + acceso + "\"}")).andExpect(status().isUnauthorized());
    }

    @Test
    void refreshConTokenBasuraDevuelve401() throws Exception {
        mvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"no-es-un-jwt\"}")).andExpect(status().isUnauthorized());
    }

    // ---------- validaciones del registro ----------

    @Test
    void registroValidoCreaClienteConDescuentoDuocSegunCorreo() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("152345674", "nueva.alumna@duoc.cl", "abcd")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario.rol").value("CLIENTE"))
                .andExpect(jsonPath("$.usuario.duoc").value(true));
    }

    @Test
    void registroRechazaDominioDeCorreoNoPermitido() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("152345674", "alguien@hotmail.com", "abcd")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errores.correo").exists());
    }

    @Test
    void registroRechazaContrasenaFueraDeLargoPermitido() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("152345674", "corta@gmail.com", "123")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errores.password").exists());
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("152345674", "larga@gmail.com", "12345678901")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errores.password").exists());
    }

    @Test
    void registroRechazaRunConDigitoVerificadorIncorrecto() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("152345675", "run.malo@gmail.com", "abcd")))
                .andExpect(status().isBadRequest());
    }

    // ---------- checkout ----------

    @Test
    void checkoutCalculaIvaYDescuentaStock() throws Exception {
        String t = token(CLIENTE, "cliente");
        String body = "{\"cliente\":{\"nombre\":\"Ana\",\"apellidos\":\"Pérez\",\"correo\":\"ana@mail.com\"},"
                + "\"direccion\":{\"calle\":\"Calle 1\",\"region\":\"Metropolitana\",\"comuna\":\"Santiago\"},"
                + "\"items\":[{\"codigo\":\"MP001\",\"cantidad\":1}]}";
        // app.pago.tasa-exito=1 en perfil dev => pago aprobado. MP001 = 29.990 neto => IVA 5.698 => total 35.688
        mvc.perform(post("/api/v1/boletas/checkout").header("Authorization", t).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("EXITOSA"))
                .andExpect(jsonPath("$.impuesto").value(5698))
                .andExpect(jsonPath("$.total").value(35688));
    }

    @Test
    void productoPermiteDescripcionOpcionalPrecioCeroYStockCritico() throws Exception {
        String t = token(ADMIN, "admin");
        String body = "{\"codigo\":\"FRE001\",\"nombre\":\"Juego gratis\",\"precio\":0,\"stock\":3,\"stockCritico\":10,\"categoria\":\"Accesorios\"}";
        mvc.perform(post("/api/v1/productos").header("Authorization", t).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.stockCritico").value(10));
        // stock 3 <= stockCritico 10 => aparece como crítico
        mvc.perform(get("/api/v1/productos/criticos").header("Authorization", t))
                .andExpect(status().isOk()).andExpect(jsonPath("$[?(@.codigo=='FRE001')]").exists());
    }

    @Test
    void productoRechazaCodigoCortoYPrecioNegativo() throws Exception {
        String t = token(ADMIN, "admin");
        String body = "{\"codigo\":\"AB\",\"nombre\":\"X\",\"precio\":-5,\"stock\":1,\"categoria\":\"Accesorios\"}";
        mvc.perform(post("/api/v1/productos").header("Authorization", t).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.codigo").exists())
                .andExpect(jsonPath("$.errores.precio").exists());
    }
}
