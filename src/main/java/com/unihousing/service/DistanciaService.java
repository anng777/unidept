package com.unihousing.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Distancia y tiempo caminando entre un alojamiento y una universidad.
 *  - Con GOOGLE_MAPS_API_KEY: Google Distance Matrix (ruta real a pie).
 *  - Sin clave (o si Google falla): línea recta (Haversine) x 1.3 (factor de calles) y 80 m/min (4,8 km/h).
 * Los resultados de Google se guardan en memoria por par de coordenadas, así cada ruta se pide una sola vez
 * (el buscador calcula muchas rutas por página y no queremos gastar cuota ni hacer lenta la página).
 */
@Service
public class DistanciaService {
    private static final Logger log = LoggerFactory.getLogger(DistanciaService.class);
    public static final double FACTOR_CALLES = 1.3;
    public static final double METROS_POR_MINUTO = 80.0;
    private static final int MAX_CACHE = 5000;

    public record ResultadoDistancia(double metros, int minutos, boolean rutaReal) {}

    private final String claveGoogle;
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final Map<String, ResultadoDistancia> cache = new ConcurrentHashMap<>();
    private volatile boolean avisoClaveRechazada = false;

    public DistanciaService(@Value("${google.maps.key:}") String claveGoogle) {
        this.claveGoogle = claveGoogle == null ? "" : claveGoogle.trim();
    }

    @PostConstruct
    void informar() {
        if (claveGoogle.isEmpty()) {
            log.warn("GOOGLE_MAPS_API_KEY no está definida: el tiempo a pie se estima (línea recta x 1,3 a 80 m/min). Ver README.");
        } else {
            log.info("GOOGLE_MAPS_API_KEY detectada (termina en ...{}): el tiempo a pie usará Google Distance Matrix.",
                    claveGoogle.length() > 4 ? claveGoogle.substring(claveGoogle.length() - 4) : "****");
        }
    }

    public boolean usaGoogle() {
        return !claveGoogle.isEmpty();
    }

    public ResultadoDistancia calcular(double lat1, double lng1, double lat2, double lng2) {
        if (!claveGoogle.isEmpty()) {
            String k = String.format(Locale.ROOT, "%.6f,%.6f>%.6f,%.6f", lat1, lng1, lat2, lng2);
            ResultadoDistancia g = cache.get(k);
            if (g == null) {
                g = viaGoogle(lat1, lng1, lat2, lng2);
                if (g != null) {
                    if (cache.size() >= MAX_CACHE) cache.clear();
                    cache.put(k, g);
                }
            }
            if (g != null) return g;
        }
        double metros = Math.round(haversine(lat1, lng1, lat2, lng2) * FACTOR_CALLES);
        int minutos = (int) Math.max(1, Math.round(metros / METROS_POR_MINUTO));
        return new ResultadoDistancia(metros, minutos, false);
    }

    /** Distancia en línea recta, en metros. */
    public static double haversine(double lat1, double lng1, double lat2, double lng2) {
        final double r = 6371000.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private ResultadoDistancia viaGoogle(double lat1, double lng1, double lat2, double lng2) {
        try {
            String url = "https://maps.googleapis.com/maps/api/distancematrix/json?mode=walking&units=metric&language=es&region=pe"
                    + "&origins=" + String.format(Locale.ROOT, "%.7f,%.7f", lat1, lng1)
                    + "&destinations=" + String.format(Locale.ROOT, "%.7f,%.7f", lat2, lng2)
                    + "&key=" + URLEncoder.encode(claveGoogle, StandardCharsets.UTF_8);
            HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(5)).GET().build();
            HttpResponse<String> resp = cliente.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() != 200) {
                log.warn("Google Distance Matrix respondió HTTP {}", resp.statusCode());
                return null;
            }
            JsonNode raiz = mapper.readTree(resp.body());
            String estado = raiz.path("status").asText();
            if (!"OK".equals(estado)) {
                // REQUEST_DENIED = clave inválida, API no habilitada o facturación sin activar; OVER_QUERY_LIMIT = cuota
                if (!avisoClaveRechazada) {
                    avisoClaveRechazada = true;
                    log.error("Google Distance Matrix devolvió {}: {}. Se usará la estimación hasta que se corrija "
                            + "(revisa que la clave sea válida, que 'Distance Matrix API' esté habilitada y que el proyecto tenga facturación).",
                            estado, raiz.path("error_message").asText("sin detalle"));
                }
                return null;
            }
            JsonNode el = raiz.path("rows").path(0).path("elements").path(0);
            if (!"OK".equals(el.path("status").asText())) return null;
            double metros = el.path("distance").path("value").asDouble();
            int minutos = (int) Math.max(1, Math.round(el.path("duration").path("value").asDouble() / 60.0));
            return new ResultadoDistancia(metros, minutos, true);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception e) {
            log.warn("No se pudo consultar Google Distance Matrix: {}", e.toString());
            return null;
        }
    }
}
