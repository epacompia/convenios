package org.canalesCMAC.application;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.canalesCMAC.infrastructure.persistence.CodigoRespuestaCatalogo;
import org.canalesCMAC.infrastructure.persistence.CodigoRespuestaCatalogoRepository;
import org.eclipse.microprofile.config.Config;
import org.jboss.logging.Logger;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

/**
 * Catálogo configurable de códigos normalizados de respuesta.
 *
 * <p>La fuente principal es la tabla {@code recaudacion_codigo_respuesta}. Cada fila
 * puede sobrescribirse desde {@code application.properties} con
 * {@code recaudacion.codigos.<codigo>.<campo>=<valor>}, por ejemplo:</p>
 *
 * <pre>
 * recaudacion.codigos.32.httpStatus=200
 * recaudacion.codigos.32.requiereConciliacion=true
 * recaudacion.codigos.30.reintentable=true
 * </pre>
 */
@ApplicationScoped
public class CatalogoCodigosRespuesta {

    private static final Logger LOG = Logger.getLogger(CatalogoCodigosRespuesta.class);

    private static final String PREFIJO = "recaudacion.codigos.";
    private static final String PROPIEDAD_POR_DEFECTO = "recaudacion.codigos.porDefecto";
    private static final String CODIGO_POR_DEFECTO = "20";
    private static final long ESPERA_RECARGA_MS = 5000L;

    @Inject
    CodigoRespuestaCatalogoRepository repositorio;

    @Inject
    Config config;

    private volatile Map<String, CodigoRespuesta> cache = Map.of();
    private volatile long ultimoIntento;

    public CatalogoCodigosRespuesta() {
    }

    CatalogoCodigosRespuesta(Map<String, CodigoRespuesta> definiciones) {
        this.cache = Map.copyOf(definiciones);
    }

    @Transactional
    public void onStart(@Observes StartupEvent event) {
        recargar();
    }

    public synchronized void recargar() {
        Map<String, CodigoRespuesta> cargados = new HashMap<>();
        if (repositorio != null) {
            try {
                for (CodigoRespuestaCatalogo fila : repositorio.activos()) {
                    cargados.put(fila.codigo, new CodigoRespuesta(
                        fila.codigo, fila.estado, fila.descripcion, fila.familia,
                        fila.httpStatus, fila.exitoso, fila.reintentable,
                        fila.requiereConciliacion));
                }
            } catch (RuntimeException e) {
                LOG.warnf("no se pudo cargar el catálogo de códigos de respuesta: %s", e.getMessage());
            }
        }
        aplicarOverrides(cargados);
        this.cache = Map.copyOf(cargados);
        if (!cargados.isEmpty()) {
            LOG.infof("catálogo de códigos de respuesta cargado códigos=%d", cargados.size());
        }
    }

    public Optional<CodigoRespuesta> porCodigo(String codigo) {
        String canonico = canonizar(codigo);
        if (canonico == null || canonico.isBlank()) {
            return Optional.empty();
        }
        Map<String, CodigoRespuesta> actuales = cache;
        if (actuales.isEmpty()) {
            actuales = cargarSiCorresponde();
        }
        return Optional.ofNullable(actuales.get(canonico));
    }

    public List<CodigoRespuesta> todos() {
        Map<String, CodigoRespuesta> actuales = cache;
        if (actuales.isEmpty()) {
            actuales = cargarSiCorresponde();
        }
        List<CodigoRespuesta> definiciones = new ArrayList<>(actuales.values());
        definiciones.sort(Comparator.comparing(CodigoRespuesta::codigo));
        return definiciones;
    }

    /**
     * Devuelve el código normalizado si existe en el catálogo; si es desconocido
     * o viene vacío, devuelve {@code recaudacion.codigos.porDefecto}.
     */
    public String normalizar(String codigo) {
        String canonico = canonizar(codigo);
        if (canonico == null || canonico.isBlank()) {
            return "31";
        }
        Map<String, CodigoRespuesta> actuales = cache;
        if (actuales.isEmpty()) {
            actuales = cargarSiCorresponde();
        }
        return actuales.containsKey(canonico) ? canonico : porDefecto();
    }

    /**
     * Convierte alias históricos ({@code 0}, {@code 0000}, {@code 00000}) a {@code 00}
     * sin forzar el código por defecto.
     */
    public static String canonizar(String codigo) {
        if (codigo == null) {
            return null;
        }
        String limpio = codigo.trim();
        return switch (limpio) {
            case "0", "0000", "00000" -> "00";
            default -> limpio;
        };
    }

    public int httpStatus(String codigo) {
        return porCodigo(codigo).map(CodigoRespuesta::httpStatus).orElse(500);
    }

    public boolean esExitoso(String codigo) {
        return porCodigo(codigo).map(CodigoRespuesta::exitoso).orElse(false);
    }

    public boolean esTecnico(String codigo) {
        return porCodigo(codigo).map(CodigoRespuesta::esTecnico).orElse(false);
    }

    public boolean reintentable(String codigo) {
        return porCodigo(codigo).map(CodigoRespuesta::reintentable).orElse(false);
    }

    public boolean requiereConciliacion(String codigo) {
        return porCodigo(codigo).map(CodigoRespuesta::requiereConciliacion).orElse(false);
    }

    public String porDefecto() {
        if (config == null) {
            return CODIGO_POR_DEFECTO;
        }
        String valor = config.getOptionalValue(PROPIEDAD_POR_DEFECTO, String.class)
            .orElse(CODIGO_POR_DEFECTO);
        String canonico = canonizar(valor);
        return canonico == null || canonico.isBlank() ? CODIGO_POR_DEFECTO : canonico;
    }

    private synchronized Map<String, CodigoRespuesta> cargarSiCorresponde() {
        long ahora = System.currentTimeMillis();
        if (!cache.isEmpty() || ahora - ultimoIntento < ESPERA_RECARGA_MS) {
            return cache;
        }
        ultimoIntento = ahora;
        recargar();
        return cache;
    }

    private void aplicarOverrides(Map<String, CodigoRespuesta> definiciones) {
        if (config == null) {
            return;
        }
        for (String propiedad : config.getPropertyNames()) {
            if (!propiedad.startsWith(PREFIJO)) {
                continue;
            }
            String[] partes = propiedad.split("\\.");
            if (partes.length != 4) {
                continue;
            }
            String codigo = canonizar(partes[2]);
            if (codigo == null || codigo.isBlank()) {
                continue;
            }
            String campo = partes[3];
            String valor = config.getOptionalValue(propiedad, String.class).orElse(null);
            if (valor == null) {
                continue;
            }
            CodigoRespuesta actual = definiciones.getOrDefault(codigo, vacio(codigo));
            CodigoRespuesta actualizado = aplicar(actual, campo, valor);
            if (actualizado == null) {
                definiciones.remove(codigo);
            } else {
                definiciones.put(codigo, actualizado);
            }
        }
    }

    private static CodigoRespuesta aplicar(CodigoRespuesta actual, String campo, String valor) {
        try {
            return switch (campo) {
                case "estado" -> new CodigoRespuesta(actual.codigo(), valor,
                    actual.descripcion(), actual.familia(), actual.httpStatus(),
                    actual.exitoso(), actual.reintentable(), actual.requiereConciliacion());
                case "descripcion" -> new CodigoRespuesta(actual.codigo(), actual.estado(),
                    valor, actual.familia(), actual.httpStatus(), actual.exitoso(),
                    actual.reintentable(), actual.requiereConciliacion());
                case "familia" -> new CodigoRespuesta(actual.codigo(), actual.estado(),
                    actual.descripcion(), valor, actual.httpStatus(), actual.exitoso(),
                    actual.reintentable(), actual.requiereConciliacion());
                case "httpStatus" -> new CodigoRespuesta(actual.codigo(), actual.estado(),
                    actual.descripcion(), actual.familia(), Integer.parseInt(valor),
                    actual.exitoso(), actual.reintentable(), actual.requiereConciliacion());
                case "exitoso" -> new CodigoRespuesta(actual.codigo(), actual.estado(),
                    actual.descripcion(), actual.familia(), actual.httpStatus(),
                    Boolean.parseBoolean(valor), actual.reintentable(),
                    actual.requiereConciliacion());
                case "reintentable" -> new CodigoRespuesta(actual.codigo(), actual.estado(),
                    actual.descripcion(), actual.familia(), actual.httpStatus(),
                    actual.exitoso(), Boolean.parseBoolean(valor),
                    actual.requiereConciliacion());
                case "requiereConciliacion" -> new CodigoRespuesta(actual.codigo(),
                    actual.estado(), actual.descripcion(), actual.familia(),
                    actual.httpStatus(), actual.exitoso(), actual.reintentable(),
                    Boolean.parseBoolean(valor));
                case "activo" -> Boolean.parseBoolean(valor) ? actual : null;
                default -> actual;
            };
        } catch (RuntimeException e) {
            LOG.warnf("valor inválido para %s: %s", campo, valor);
            return actual;
        }
    }

    private static CodigoRespuesta vacio(String codigo) {
        return new CodigoRespuesta(codigo, codigo, "", "", 500, false, false, false);
    }
}
