package org.canalesCMAC.adapter.out.electroucayali;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.canalesCMAC.application.ConvenioRegistro;
import org.canalesCMAC.domain.model.Institucion;
import org.jboss.logging.Logger;

import io.quarkus.redis.client.RedisClient;
import io.vertx.redis.client.Response;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class ElectroUcayaliToken {

    private static final Logger LOG = Logger.getLogger(ElectroUcayaliToken.class);
    private static final Duration TIEMPO_MAXIMO = Duration.ofHours(24);

    @Inject
    ProducerTemplate producerTemplate;

    @Inject
    ObjectMapper objectMapper;

    @Inject
    ConvenioRegistro registro;

    @ConfigProperty(name = "recaudacion.electroucayali.usuario")
    String usuario;

    @ConfigProperty(name = "recaudacion.electroucayali.clave")
    String clave;

    @Inject
    Instance<RedisClient> redisInstance;

    @ConfigProperty(name = "recaudacion.redis.enabled", defaultValue = "false")
    boolean redisHabilitado;

    @ConfigProperty(name = "recaudacion.proxy.enabled")
    boolean proxyEnabled;

    @ConfigProperty(name = "recaudacion.proxy.host")
    String proxyHost;

    @ConfigProperty(name = "recaudacion.proxy.port")
    int proxyPort;

    @ConfigProperty(name = "recaudacion.proxy.usuario")
    String proxyUsuario;

    @ConfigProperty(name = "recaudacion.proxy.clave")
    String proxyClave;

    @ConfigProperty(name = "recaudacion.ssl.trust-all")
    boolean sslTrustAll;

    private static final String CLAVE_REDIS = "token:ELECTRO_UCAYALI";

    private volatile String token;
    private volatile Instant vence;

    public String obtener() {
        String actual = token;
        if (actual != null && Instant.now().isBefore(vence)) {
            return actual;
        }
        synchronized (this) {
            if (token != null && Instant.now().isBefore(vence)) {
                return token;
            }
            if (desdeRedis()) {
                return token;
            }
            autenticar();
            return token;
        }
    }

    private boolean desdeRedis() {
        RedisClient redis = redis();
        if (redis == null) {
            return false;
        }
        try {
            Response respuesta = redis.get(CLAVE_REDIS);
            if (respuesta == null) {
                return false;
            }
            token = respuesta.toString();
            vence = Instant.now().plusSeconds(300);
            return token != null && !token.isBlank();
        } catch (RuntimeException e) {
            LOG.debugf("no se pudo leer token de Redis: %s", e.getMessage());
            return false;
        }
    }

    private RedisClient redis() {
        if (!redisHabilitado || redisInstance == null || redisInstance.isUnsatisfied()) {
            return null;
        }
        try {
            return redisInstance.get();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private void autenticar() {
        LOG.debug("renovando token de Electro Ucayali");
        try {
            String cuerpo = objectMapper.writeValueAsString(Map.of("Usuario", usuario, "Clave", clave));
            String urlAuth = registro.url(Institucion.ELECTRO_UCAYALI) + "/api/v1/electro/auth";

            java.net.http.HttpClient.Builder builder = java.net.http.HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10));

            if (sslTrustAll) {
                javax.net.ssl.TrustManager[] trustAllCerts = new javax.net.ssl.TrustManager[] {
                    new javax.net.ssl.X509TrustManager() {
                        public java.security.cert.X509Certificate[] getAcceptedIssuers() { return null; }
                        public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) { }
                        public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) { }
                    }
                };
                javax.net.ssl.SSLContext sslContext = javax.net.ssl.SSLContext.getInstance("TLS");
                sslContext.init(null, trustAllCerts, new java.security.SecureRandom());
                builder.sslContext(sslContext);
            }

            if (proxyEnabled && proxyHost != null && !proxyHost.isBlank() && !esHostLocal(urlAuth)) {
                builder.proxy(java.net.ProxySelector.of(
                    new java.net.InetSocketAddress(proxyHost.trim(), proxyPort)));
                if (proxyUsuario != null && !proxyUsuario.isBlank()) {
                    builder.authenticator(new java.net.Authenticator() {
                        @Override
                        protected java.net.PasswordAuthentication getPasswordAuthentication() {
                            return new java.net.PasswordAuthentication(
                                proxyUsuario, proxyClave == null ? new char[0] : proxyClave.toCharArray());
                        }
                    });
                }
            }

            java.net.http.HttpClient client = builder.build();
            java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder()
                .uri(java.net.URI.create(urlAuth))
                .header("Content-Type", "application/json")
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString(cuerpo))
                .build();

            java.net.http.HttpResponse<String> response = client.send(
                request, java.net.http.HttpResponse.BodyHandlers.ofString());
            String respuesta = response.body();

            if (response.statusCode() >= 400) {
                throw new IllegalStateException("Error HTTP " + response.statusCode() + ": " + respuesta);
            }

            JsonNode nodo = objectMapper.readTree(respuesta);
            String nuevoToken = nodo.path("token").asText();
            if (nuevoToken.isBlank()) {
                throw new IllegalStateException("Electro Ucayali no otorgó token: " + respuesta);
            }
            token = nuevoToken;
            long expira = nodo.hasNonNull("Expires_in")
                ? Long.parseLong(nodo.get("Expires_in").asText()) : TIEMPO_MAXIMO.toSeconds();
            vence = Instant.now().plus(Duration.ofSeconds(expira));
            guardarEnRedis(expira);
            LOG.debugf("token de Electro Ucayali renovado venceEn=%s", vence);
        } catch (Exception e) {
            LOG.errorf("no se pudo autenticar en Electro Ucayali: %s", e.getMessage(), e);
            throw new IllegalStateException("No se pudo autenticar en Electro Ucayali: " + e.getMessage(), e);
        }
    }

    private static boolean esHostLocal(String url) {
        String lower = url.toLowerCase();
        return lower.contains("://localhost")
            || lower.contains("://127.0.0.1")
            || lower.contains("://10.")
            || lower.contains("://192.168.");
    }

    private void guardarEnRedis(long expira) {
        RedisClient redis = redis();
        if (redis == null) {
            return;
        }
        try {
            redis.setex(CLAVE_REDIS, String.valueOf(expira), token);
        } catch (RuntimeException e) {
            LOG.debugf("no se pudo guardar token en Redis: %s", e.getMessage());
        }
    }
}