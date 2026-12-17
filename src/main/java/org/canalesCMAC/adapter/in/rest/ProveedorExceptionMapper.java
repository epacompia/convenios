package org.canalesCMAC.adapter.in.rest;

import org.canalesCMAC.application.CatalogoCodigosRespuesta;
import org.canalesCMAC.domain.exception.ProveedorException;
import org.jboss.logging.Logger;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ProveedorExceptionMapper implements ExceptionMapper<ProveedorException> {

    private static final Logger LOG = Logger.getLogger(ProveedorExceptionMapper.class);

    @Inject
    SolicitudContexto contexto;

    @Inject
    CatalogoCodigosRespuesta catalogo;

    @Override
    public Response toResponse(ProveedorException excepcion) {
        String codigo = excepcion.codigo() != null
            ? excepcion.codigo()
            : (excepcion.reintentable() ? "30" : "31");
        LOG.errorf("fallo de proveedor status=%d codigo=%s mensaje=%s",
            excepcion.status(), codigo, excepcion.getMessage());
        return RespuestaError.construir(contexto, catalogo, codigo, excepcion.getMessage());
    }
}
