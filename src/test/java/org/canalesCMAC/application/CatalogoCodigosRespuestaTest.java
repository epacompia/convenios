package org.canalesCMAC.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

class CatalogoCodigosRespuestaTest {

    private final CatalogoCodigosRespuesta catalogo = new CatalogoCodigosRespuesta(Map.of(
        "00", new CodigoRespuesta("00", "EXITOSA", "ok", "EXITO",
            200, true, false, false),
        "30", new CodigoRespuesta("30", "ERROR_TECNICO_REINTENTAR", "temporal",
            "ERROR_TECNICO", 500, false, true, false),
        "32", new CodigoRespuesta("32", "CONCILIAR", "ambiguo",
            "ERROR_TECNICO", 200, false, false, true)));

    @Test
    void canonizaAliasHistoricos() {
        assertEquals("00", CatalogoCodigosRespuesta.canonizar("0000"));
        assertEquals("00", CatalogoCodigosRespuesta.canonizar("00000"));
        assertEquals("07", CatalogoCodigosRespuesta.canonizar(" 07 "));
    }

    @Test
    void normalizaCodigosConocidos() {
        assertEquals("00", catalogo.normalizar("0"));
        assertEquals("30", catalogo.normalizar("30"));
    }

    @Test
    void usaElCodigoPorDefectoParaDesconocidos() {
        assertEquals("20", catalogo.normalizar("07"));
        assertEquals("31", catalogo.normalizar(null));
        assertEquals("31", catalogo.normalizar(" "));
    }

    @Test
    void exponeLosMetadatosDelCatalogo() {
        assertEquals(200, catalogo.httpStatus("00"));
        assertTrue(catalogo.esExitoso("00"));
        assertTrue(catalogo.esTecnico("30"));
        assertTrue(catalogo.reintentable("30"));
        assertTrue(catalogo.requiereConciliacion("32"));
        assertEquals(200, catalogo.httpStatus("32"));
        assertFalse(catalogo.esExitoso("32"));
    }

    @Test
    void devuelveLosCodigosOrdenados() {
        assertEquals(3, catalogo.todos().size());
        assertEquals("00", catalogo.todos().get(0).codigo());
        assertEquals("30", catalogo.todos().get(1).codigo());
        assertEquals("32", catalogo.todos().get(2).codigo());
    }
}
