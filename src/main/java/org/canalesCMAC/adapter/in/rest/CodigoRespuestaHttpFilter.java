package org.canalesCMAC.adapter.in.rest;

import org.canalesCMAC.application.CatalogoCodigosRespuesta;
import org.canalesCMAC.domain.model.RecaudacionResponse;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

/**
 * Ajusta el HTTP de salida según el código normalizado del catálogo.
 * Códigos funcionales (00, 10, 20, 32...) responden 200; los técnicos
 * (30, 31) responden 500.
 */
@Provider
@Priority(Priorities.HEADER_DECORATOR)
public class CodigoRespuestaHttpFilter implements ContainerResponseFilter {

    @Inject
    CatalogoCodigosRespuesta catalogo;

    @Override
    public void filter(ContainerRequestContext peticion,
                       ContainerResponseContext respuesta) {
        if (catalogo == null || !(respuesta.getEntity() instanceof RecaudacionResponse cuerpo)) {
            return;
        }
        respuesta.setStatus(catalogo.httpStatus(cuerpo.codigo()));
    }
}
