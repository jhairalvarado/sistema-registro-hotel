package servicio.api;

import util.AppLogger;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;

public class DniApiClient {

    private static final String DEFAULT_URL = "https://api.apis.net.pe/v2/reniec/dni";
    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final HttpClient httpClient;
    private final String baseUrl;
    private final String token;

    public DniApiClient() {
        this.baseUrl = leerConfig("dni.api.url", "DNI_API_URL", DEFAULT_URL);
        this.token = leerConfig("dni.api.token", "DNI_API_TOKEN", "");
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(TIMEOUT)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public Optional<String> consultarNombrePorDni(String dni) {
        if (dni == null || !dni.matches("\\d{8}")) {
            return Optional.empty();
        }

        try {
            String separador = baseUrl.contains("?") ? "&" : "?";
            String url = baseUrl + separador + "numero=" + URLEncoder.encode(dni, StandardCharsets.UTF_8);

            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(TIMEOUT)
                    .header("Accept", "application/json")
                    .GET();

            if (token != null && !token.isBlank()) {
                builder.header("Authorization", "Bearer " + token.trim());
            }

            HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            String body = response.body();

            if (status != 200) {
                AppLogger.warn("DniApiClient", "API DNI respondió HTTP " + status + " para dni=" + dni);
                return Optional.empty();
            }

            Optional<String> nombre = extraerNombreCompleto(body);
            if (nombre.isPresent()) {
                AppLogger.info("DniApiClient", "SYSTEM", "DNI_API_LOOKUP", "clientes", "SUCCESS",
                        "Nombre obtenido por API REST para dni=" + dni);
            } else {
                AppLogger.warn("DniApiClient", "API DNI sin nombre utilizable para dni=" + dni);
            }
            return nombre;
        } catch (Exception e) {
            AppLogger.warn("DniApiClient", "No se pudo consultar API DNI para dni=" + dni + ": " + e.getMessage());
            return Optional.empty();
        }
    }

    static Optional<String> extraerNombreCompleto(String json) {
        if (json == null || json.isBlank()) {
            return Optional.empty();
        }

        String nombres = extraerCampoJson(json, "nombres");
        if (nombres == null) {
            nombres = extraerCampoJson(json, "nombre");
        }
        if (nombres == null) {
            nombres = extraerCampoJson(json, "name");
        }

        String apePaterno = extraerCampoJson(json, "apellidoPaterno");
        if (apePaterno == null) {
            apePaterno = extraerCampoJson(json, "apellido_paterno");
        }
        String apeMaterno = extraerCampoJson(json, "apellidoMaterno");
        if (apeMaterno == null) {
            apeMaterno = extraerCampoJson(json, "apellido_materno");
        }

        String nombreCompleto;
        if (nombres != null && apePaterno != null) {

            StringBuilder sb = new StringBuilder();
            sb.append(nombres.trim());
            sb.append(' ').append(apePaterno.trim());
            if (apeMaterno != null && !apeMaterno.isBlank()) {
                sb.append(' ').append(apeMaterno.trim());
            }
            nombreCompleto = sb.toString();
        } else if (nombres != null) {
            nombreCompleto = nombres.trim();
        } else {
            return Optional.empty();
        }

        nombreCompleto = nombreCompleto.replaceAll("\\s+", " ").trim();
        if (nombreCompleto.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(nombreCompleto);
    }

    static String extraerCampoJson(String json, String campo) {

        String patron = "\"" + campo + "\"";
        int idx = json.indexOf(patron);
        if (idx < 0) {
            return null;
        }
        int colon = json.indexOf(':', idx + patron.length());
        if (colon < 0) {
            return null;
        }
        int i = colon + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) {
            i++;
        }
        if (i >= json.length()) {
            return null;
        }
        if (json.charAt(i) == 'n') { // null
            return null;
        }
        if (json.charAt(i) != '"') {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        i++;
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                char next = json.charAt(i + 1);
                if (next == '"' || next == '\\' || next == '/') {
                    sb.append(next);
                    i += 2;
                    continue;
                }
                sb.append(next);
                i += 2;
                continue;
            }
            if (c == '"') {
                break;
            }
            sb.append(c);
            i++;
        }
        String value = sb.toString().trim();
        return value.isEmpty() ? null : value;
    }

    private static String leerConfig(String prop, String env, String defecto) {
        String v = System.getProperty(prop);
        if (v != null && !v.isBlank()) {
            return v.trim();
        }
        v = System.getenv(env);
        if (v != null && !v.isBlank()) {
            return v.trim();
        }
        return defecto;
    }
}
