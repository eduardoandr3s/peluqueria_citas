package com.segovia.peluqueria.integracion;

import com.segovia.peluqueria.auth.dto.AuthResponseDTO;
import com.segovia.peluqueria.auth.dto.LoginRequestDTO;
import com.segovia.peluqueria.auth.dto.RefreshRequestDTO;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AuthIntegrationTest extends AbstractIntegrationTest {

    private static final String BASE = "/api/auth";

    @Test
    void cicloCompletoAuth() {
        String email = "auth_test@test.com";
        String password = "Password123!";

        // Registrar usuario
        Map<String, Object> registroBody = Map.of(
                "nombre", "Auth Test",
                "email", email,
                "password", password,
                "telefono", "600000001"
        );
        ResponseEntity<Map> registroResp = rest.postForEntity(
                url(BASE + "/registro"), registroBody, Map.class);
        assertEquals(HttpStatus.OK, registroResp.getStatusCode());
        assertEquals(email, registroResp.getBody().get("email"));
        assertFalse(registroResp.getBody().containsKey("password"));

        // Login
        LoginRequestDTO loginRequest = new LoginRequestDTO();
        loginRequest.setEmail(email);
        loginRequest.setPassword(password);
        ResponseEntity<AuthResponseDTO> loginResp = rest.postForEntity(
                url(BASE + "/login"), loginRequest, AuthResponseDTO.class);
        assertEquals(HttpStatus.OK, loginResp.getStatusCode());
        String accessToken = loginResp.getBody().getToken();
        String refreshToken = loginResp.getBody().getRefreshToken();
        assertNotNull(accessToken);
        assertNotNull(refreshToken);

        // Llamada autenticada
        var headers = new org.springframework.http.HttpHeaders();
        headers.setBearerAuth(accessToken);
        var citasResp = rest.exchange(
                url("/api/citas"),
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class);
        assertEquals(HttpStatus.OK, citasResp.getStatusCode());

        // Refresh: rotar token
        RefreshRequestDTO refreshRequest = new RefreshRequestDTO();
        refreshRequest.setRefreshToken(refreshToken);
        ResponseEntity<AuthResponseDTO> refreshResp = rest.postForEntity(
                url(BASE + "/refresh"), refreshRequest, AuthResponseDTO.class);
        assertEquals(HttpStatus.OK, refreshResp.getStatusCode());
        String nuevoAccess = refreshResp.getBody().getToken();
        String nuevoRefresh = refreshResp.getBody().getRefreshToken();
        assertNotNull(nuevoAccess);
        assertNotNull(nuevoRefresh);
        assertNotEquals(refreshToken, nuevoRefresh);

        // El access token anterior sigue siendo válido (no ha expirado)
        var headersViejo = new org.springframework.http.HttpHeaders();
        headersViejo.setBearerAuth(accessToken);
        var citasConAccessViejo = rest.exchange(
                url("/api/citas"),
                HttpMethod.GET,
                new HttpEntity<>(headersViejo),
                String.class);
        assertEquals(HttpStatus.OK, citasConAccessViejo.getStatusCode());

        // El nuevo refresh token funciona
        ResponseEntity<AuthResponseDTO> refreshNuevoResp = refrescar(nuevoRefresh, AuthResponseDTO.class);
        assertEquals(HttpStatus.OK, refreshNuevoResp.getStatusCode());
        String vigente = refreshNuevoResp.getBody().getRefreshToken();

        // El refresh token anterior NO debe funcionar (ya fue rotado)
        assertEquals(HttpStatus.UNAUTHORIZED, refrescar(refreshToken, Map.class).getStatusCode());

        // Y ese reuso cierra la sesion entera: alguien tiene una copia, y no se sabe si es el dueno
        // o quien se la robo. Solo se ve contra la base de datos: con mocks, la revocacion parece
        // hecha aunque la transaccion se deshaga.
        assertEquals(HttpStatus.UNAUTHORIZED, refrescar(vigente, Map.class).getStatusCode());
    }

    // El frontend renueva la sesion con un 401 y ensena el error con un 403. Si los dos casos
    // volvieran a responder lo mismo, o no renovaria nunca o echaria a quien solo le falta permiso.
    @Test
    void sinSesionValidaEs401YSinPermisoEs403() {
        String email = "estados_test@test.com";
        String password = "Password123!";
        rest.postForEntity(url(BASE + "/registro"), Map.of(
                "nombre", "Estados Test",
                "email", email,
                "password", password,
                "telefono", "600000003"
        ), Map.class);
        LoginRequestDTO login = new LoginRequestDTO();
        login.setEmail(email);
        login.setPassword(password);
        String token = rest.postForEntity(url(BASE + "/login"), login, AuthResponseDTO.class)
                .getBody().getToken();

        assertEquals(HttpStatus.UNAUTHORIZED,
                rest.getForEntity(url("/api/citas"), String.class).getStatusCode(), "sin token");
        assertEquals(HttpStatus.UNAUTHORIZED,
                pedirCon("no-es-un-jwt", "/api/citas").getStatusCode(), "token no valido");
        assertEquals(HttpStatus.OK, pedirCon(token, "/api/citas").getStatusCode());

        // El rechazo de la ruta lleva el mismo cuerpo que el de un service: el frontend lo ensena.
        ResponseEntity<String> sinPermiso = pedirCon(token, "/api/usuarios");
        assertEquals(HttpStatus.FORBIDDEN, sinPermiso.getStatusCode(), "con sesion, sin permiso");
        assertEquals("{\"error\":\"No tienes permiso para acceder a este recurso.\"}", sinPermiso.getBody());
    }

    private ResponseEntity<String> pedirCon(String accessToken, String path) {
        var headers = new org.springframework.http.HttpHeaders();
        headers.setBearerAuth(accessToken);
        return rest.exchange(url(path), HttpMethod.GET, new HttpEntity<>(headers), String.class);
    }

    // Cerrar sesion con una renovacion en vuelo: el cliente manda el token que tiene, que el
    // servidor ya ha rotado. El que acaba de nacer no puede sobrevivir al cierre.
    @Test
    void logout_conUnTokenYaRotado_cierraEsaSesionYNoLasDeOtrosDispositivos() {
        String email = "logout_test@test.com";
        String password = "Password123!";
        rest.postForEntity(url(BASE + "/registro"), Map.of(
                "nombre", "Logout Test",
                "email", email,
                "password", password,
                "telefono", "600000002"
        ), Map.class);
        String enElPortatil = iniciarSesion(email, password);
        String enElMovil = iniciarSesion(email, password);

        ResponseEntity<AuthResponseDTO> rotacion = refrescar(enElPortatil, AuthResponseDTO.class);
        assertEquals(HttpStatus.OK, rotacion.getStatusCode());
        String recienEmitido = rotacion.getBody().getRefreshToken();

        RefreshRequestDTO logout = new RefreshRequestDTO();
        logout.setRefreshToken(enElPortatil);
        assertEquals(HttpStatus.OK,
                rest.postForEntity(url(BASE + "/logout"), logout, Map.class).getStatusCode());

        assertEquals(HttpStatus.UNAUTHORIZED, refrescar(recienEmitido, Map.class).getStatusCode());
        assertEquals(HttpStatus.OK, refrescar(enElMovil, Map.class).getStatusCode());
    }

    private String iniciarSesion(String email, String password) {
        LoginRequestDTO login = new LoginRequestDTO();
        login.setEmail(email);
        login.setPassword(password);
        return rest.postForEntity(url(BASE + "/login"), login, AuthResponseDTO.class)
                .getBody().getRefreshToken();
    }

    private <T> ResponseEntity<T> refrescar(String refreshToken, Class<T> tipo) {
        RefreshRequestDTO request = new RefreshRequestDTO();
        request.setRefreshToken(refreshToken);
        return rest.postForEntity(url(BASE + "/refresh"), request, tipo);
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
