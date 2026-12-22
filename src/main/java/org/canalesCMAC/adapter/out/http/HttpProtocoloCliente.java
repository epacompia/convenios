package org.canalesCMAC.adapter.out.http;

import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.net.ssl.SSLContext;

import org.apache.camel.CamelContext;
import org.apache.camel.CamelExecutionException;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.component.http.HttpClientConfigurer;
import org.apache.camel.http.base.HttpOperationFailedException;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.impl.routing.DefaultProxyRoutePlanner;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactoryBuilder;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.ssl.SSLContexts;
import org.apache.hc.core5.ssl.TrustStrategy;
import org.canalesCMAC.application.CatalogoCodigosRespuesta;
import org.canalesCMAC.application.Convenio;
import org.canalesCMAC.application.ConvenioRegistro;
import org.canalesCMAC.application.port.PeticionSalida;
import org.canalesCMAC.application.port.ProtocoloCliente;
import org.canalesCMAC.application.port.RespuestaCruda;
import org.canalesCMAC.domain.exception.ProveedorException;
import org.canalesCMAC.infrastructure.logging.RegistroTransacciones;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import jakarta.annotation.PostConstruct;
import jakarta.inject.Inject;

public abstract class HttpProtocoloCliente implements ProtocoloCliente {

    private static final Logger LOG = Logger.getLogger(HttpProtocoloCliente.class);
    private static final String PROXY_CONFIGURER_BEAN = "proxyHttpClientConfigurer";

    @Inject
    CamelContext camelContext;

    @Inject
    ProducerTemplate producerTemplate;

    @Inject
    ConvenioRegistro registro;

    @Inject
    RegistroTransacciones registroTransacciones;

    @Inject
    CatalogoCodigosRespuesta catalogo;

    @ConfigProperty(name = "recaudacion.proxy.enabled", defaultValue = "false")
    boolean proxyEnabled;

    @ConfigProperty(name = "recaudacion.proxy.host", defaultValue = "10.0.0.132")
    String proxyHost;

    @ConfigProperty(name = "recaudacion.proxy.port", defaultValue = "8080")
    int proxyPort;

    @ConfigProperty(name = "recaudacion.ssl.trust-all", defaultValue = "false")
    boolean sslTrustAll;

    @PostConstruct
    void registrarProxyConfigurer() {
        if (camelContext.getRegistry().lookupByName(PROXY_CONFIGURER_BEAN) == null) {
            HttpClientConfigurer configurer = clientBuilder -> {
                if (proxyEnabled && proxyHost != null && !proxyHost.isBlank()) {
                    HttpHost proxy = new HttpHost("http", proxyHost.trim(), proxyPort);
                    clientBuilder.setRoutePlanner(new DefaultProxyRoutePlanner(proxy));
                }
                if (sslTrustAll) {
                    try {
                        TrustStrategy aceptarTodos = (chain, authType) -> true;
                        SSLContext sslContext = SSLContexts.custom()
                            .loadTrustMaterial(null, aceptarTodos)
                            .build();
                        var sslSocketFactory = SSLConnectionSocketFactoryBuilder.create()
                            .setSslContext(sslContext)
                            .setHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                            .build();
                        var connectionManager = PoolingHttpClientConnectionManagerBuilder.create()
                            .setSSLSocketFactory(sslSocketFactory)
                            .build();
                        clientBuilder.setConnectionManager(connectionManager);
                    } catch (Exception e) {
                        LOG.warn("No se pudo configurar SSLContext personalizado", e);
                    }
                }
            };
            camelContext.getRegistry().bind(PROXY_CONFIGURER_BEAN, HttpClientConfigurer.class, configurer);
        }
    }

    @Override
    public RespuestaCruda ejecutar(Convenio convenio, PeticionSalida peticion) {
        Map<String, Object> encabezados = new HashMap<>(registro.autenticacion(convenio.institucion()).encabezados());
        String apiKey = registro.apiKey(convenio.institucion());
        if (apiKey != null && !apiKey.isBlank()) {
            encabezados.put("ApiKey", apiKey);
        }
        String token = registro.token(convenio.institucion());
        if (token != null && !token.isBlank()) {
            encabezados.put("Authorization", "Bearer " + token);
        }
        encabezados.put(Exchange.CONTENT_TYPE, peticion.contentType());
        encabezados.putAll(encabezadosPropios(convenio, peticion));
        encabezados.putAll(peticion.encabezados());
        String url = endpoint(convenio, peticion);
        LOG.debugf("envio a proveedor institucion=%s protocolo=%s url=%s bytesSolicitud=%d",
            convenio.institucion(), protocolo(), url, longitud(peticion.contenido()));
        String cuerpo = enviar(convenio, url, peticion.contenido(), encabezados);
        return new RespuestaCruda(200, cuerpo);
    }

    protected Map<String, Object> encabezadosPropios(Convenio convenio, PeticionSalida peticion) {
        return Map.of();
    }

    protected String endpoint(Convenio convenio, PeticionSalida peticion) {
        String base = convenio.url() + peticion.ruta();
        List<String> params = new ArrayList<>();

        long timeout = convenio.timeout();
        if (timeout > 0) {
            params.add("connectTimeout=" + timeout);
            params.add("soTimeout=" + timeout);
        }

        if (!esHostLocal(base) && ((proxyEnabled && proxyHost != null && !proxyHost.isBlank()) || sslTrustAll)) {
            params.add("httpClientConfigurer=#" + PROXY_CONFIGURER_BEAN);
        }

        if (params.isEmpty()) {
            return base;
        }
        return base + (base.contains("?") ? "&" : "?") + String.join("&", params);
    }

    private String enviar(Convenio convenio, String url, String contenido, Map<String, Object> encabezados) {
        int totalIntentos = convenio.reintentos() + 1;
        long delay = convenio.reintentosDelay();
        for (int intento = 1; ; intento++) {
            long inicio = System.nanoTime();
            try {
                String respuesta = producerTemplate.requestBodyAndHeaders(url, contenido, encabezados, String.class);
                LOG.debugf("respuesta de proveedor institucion=%s intento=%d duracionMs=%d bytesRespuesta=%d",
                    convenio.institucion(), intento, milisegundos(inicio), longitud(respuesta));
                return respuesta;
            } catch (CamelExecutionException excepcion) {
                ProveedorException falla = traducir(convenio, excepcion);
                boolean reintentable = reintentable(falla);
                if (intento >= totalIntentos || !reintentable) {
                    LOG.errorf("fallo de proveedor institucion=%s status=%d codigo=%s intento=%d duracionMs=%d motivo=%s",
                        convenio.institucion(), falla.status(), falla.codigo(), intento,
                        milisegundos(inicio), falla.getMessage());
                    throw falla;
                }
                LOG.warnf("reintentando proveedor institucion=%s codigo=%s intento=%d/%d duracionMs=%d motivo=%s",
                    convenio.institucion(), falla.codigo(), intento, totalIntentos,
                    milisegundos(inicio), falla.getMessage());
                esperar(delay);
            }
        }
    }

    private boolean reintentable(ProveedorException falla) {
        if (catalogo != null && falla.codigo() != null) {
            return catalogo.reintentable(falla.codigo());
        }
        return falla.reintentable();
    }

    private ProveedorException traducir(Convenio convenio, CamelExecutionException excepcion) {
        Throwable causa = excepcion.getCause() == null ? excepcion : excepcion.getCause();
        if (esTimeout(causa)) {
            return new ProveedorException(
                "Tiempo de espera agotado con " + convenio.institucion()
                    + "; no se puede determinar si la operación fue aplicada",
                ProveedorException.GATEWAY_TIMEOUT, false, causa, "32");
        }
        if (causa instanceof HttpOperationFailedException http) {
            registroTransacciones.proveedorErrorHttp(convenio.institucion().name(),
                http.getStatusCode(), http.getResponseBody(), excepcion);
            String codigo = codigoPorStatus(http.getStatusCode());
            return new ProveedorException(
                "El proveedor " + convenio.institucion() + " respondió con estado " + http.getStatusCode(),
                ProveedorException.BAD_GATEWAY, reintentable(codigo), causa, codigo);
        }
        if (esSinConexion(causa)) {
            return new ProveedorException(
                "No fue posible conectar con " + convenio.institucion() + ": " + causa.getMessage(),
                ProveedorException.SERVICE_UNAVAILABLE, true, causa, "30");
        }
        return new ProveedorException(
            "Error de comunicación con " + convenio.institucion() + ": " + causa.getMessage(),
            ProveedorException.BAD_GATEWAY, false, causa, "31");
    }

    private static String codigoPorStatus(int status) {
        if (status == 401 || status == 403) {
            return "22";
        }
        if (status == 408) {
            return "32";
        }
        if (status >= 500) {
            return "30";
        }
        if (status >= 400) {
            return "20";
        }
        return "31";
    }

    private static boolean reintentable(String codigo) {
        return "30".equals(codigo);
    }

    private static boolean esSinConexion(Throwable causa) {
        Throwable actual = causa;
        while (actual != null) {
        if (actual instanceof ConnectException
        || actual instanceof UnknownHostException
        || actual instanceof NoRouteToHostException) {
        return true;
        }
        actual = actual.getCause();
        }
        return false;
        }
        private boolean esTimeout(Throwable causa) {
        Throwable actual = causa;
        while (actual != null) {
        if (actual instanceof java.net.SocketTimeoutException
        || actual instanceof java.util.concurrent.TimeoutException
        || actual.getClass().getSimpleName().contains("Timeout")) {
        return true;
        }
        actual = actual.getCause();
        }
        return false;
        }
        private void esperar(long delay) {
        try {
        Thread.sleep(delay);
        } catch (InterruptedException interrupcion) {
        Thread.currentThread().interrupt();
        throw new ProveedorException(
        "Reintento interrumpido", ProveedorException.BAD_GATEWAY, false, interrupcion, "31");
        }
        }
        private static long milisegundos(long inicioNanos) {
        return (System.nanoTime() - inicioNanos) / 1_000_000L;
        }
        private static int longitud(String valor) {
        return valor == null ? 0 : valor.length();
        }
        private boolean esHostLocal(String url) {
        String lower = url.toLowerCase();
        return lower.contains("://localhost")
        || lower.contains("://127.0.0.1")
        || lower.contains("://10.")
        || lower.contains("://192.168.");
        }
        }