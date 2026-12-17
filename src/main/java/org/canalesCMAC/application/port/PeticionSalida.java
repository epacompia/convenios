package org.canalesCMAC.application.port;

import java.util.Map;

public record PeticionSalida(String contenido, String ruta, String contentType,
                             Map<String, String> encabezados) {

    public PeticionSalida {
        encabezados = encabezados == null ? Map.of() : Map.copyOf(encabezados);
    }

    public PeticionSalida(String contenido, String ruta, String contentType) {
        this(contenido, ruta, contentType, Map.of());
    }

    public PeticionSalida(String contenido, String contentType) {
        this(contenido, "", contentType, Map.of());
    }
}
