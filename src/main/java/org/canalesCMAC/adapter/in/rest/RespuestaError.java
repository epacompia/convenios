package org.canalesCMAC.adapter.in.rest;

import org.canalesCMAC.application.CatalogoCodigosRespuesta;
import org.canalesCMAC.domain.model.Cabecera;
import org.canalesCMAC.domain.model.RecaudacionResponse;

import jakarta.ws.rs.core.Response;

final class RespuestaError {

    private RespuestaError() {
    }

    static Response construir(SolicitudContexto contexto,
                              CatalogoCodigosRespuesta catalogo,
                              String codigo,
                              String mensaje) {
        return Response.status(status(catalogo, codigo))
            .entity(cuerpo(contexto, codigo, mensaje))
            .build();
    }

    static int status(CatalogoCodigosRespuesta catalogo, String codigo) {
        if (catalogo != null) {
            return catalogo.httpStatus(codigo);
        }
        return "30".equals(codigo) || "31".equals(codigo) ? 500 : 200;
    }

    static RecaudacionResponse cuerpo(SolicitudContexto contexto, String codigo, String mensaje) {
        if (contexto == null) {
            return RecaudacionResponse.error(null, null, Cabecera.generar(), codigo, mensaje);
        }
        return RecaudacionResponse.error(contexto.institucion(), contexto.operador(),
            contexto.cabecera(), codigo, mensaje);
    }
}
