import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;

import org.canalesCMAC.adapter.out.unsaac.AesCifrado;

/**
 * Servidor de mocks para todos los convenios en modo local (perfil dev,mock).
 *
 * Uso: java -cp "wiremock-jre8-standalone.jar;mocks/classes" MockConveniosServer [puerto]
 */
public final class MockConveniosServer {

    private static final String XML_HEADER = "<?xml version=\"1.0\" encoding=\"utf-8\"?>";

    public static void main(String[] args) throws Exception {
        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : 8099;
        WireMockServer servidor = new WireMockServer(
            WireMockConfiguration.options().port(puerto));
        servidor.start();

        configurarElse(servidor);
        configurarElectroUcayali(servidor);
        configurarSeal(servidor);
        configurarClaro(servidor);
        configurarUnivCusco(servidor);
        configurarYaGanaste(servidor);
        configurarMunicipalidadCusco(servidor);
        configurarWesternUnion(servidor);
        configurarUnsAac(servidor);
        configurarPayToPeru(servidor);
        configurarUnivContinental(servidor);

        System.out.println("Mocks de convenios escuchando en http://localhost:" + puerto);
        System.out.println("Convenios mockeados: ELSE, ELECTRO_UCAYALI, SEAL, CLARO, UNIVCUSCO, "
            + "YAGANASTE, MUNICIPALIDAD_CUSCO, WESTERN_UNION, UNSAAC, PAYTOPERU, "
            + "UNIVCONTINENTAL_UNIVERSIDAD, UNIVCONTINENTAL_CIDIOMAS");
        Runtime.getRuntime().addShutdownHook(new Thread(servidor::stop));
        Thread.currentThread().join();
    }

    private static void configurarElse(WireMockServer s) {
        s.stubFor(post(urlPathEqualTo("/else"))
            .withRequestBody(containing("<els:ConsultaDeuda>"))
            .willReturn(xml(soap("ConsultaDeudaResponse",
                "<CodigoMensajeRetornoConsulta>0</CodigoMensajeRetornoConsulta>"
                + "<MensajeRetornoConsulta>CORRECTO</MensajeRetornoConsulta>"
                + "<IdentificadorTransaccion>TX-100</IdentificadorTransaccion>"
                + "<CodigoComprobante>2018001000000294383</CodigoComprobante>"
                + "<CodigoSuministro>10010681504</CodigoSuministro>"
                + "<NombreCliente>JUAN PEREZ</NombreCliente>"
                + "<NumeroDocumento>20123456789</NumeroDocumento>"
                + "<MontoAPagarConsulta>23.10</MontoAPagarConsulta>"
                + "<FechaEmision>2026-09-10</FechaEmision>"
                + "<FechaVencimiento>2026-10-10</FechaVencimiento>"
                + "<FechaVencimientoRSP>2026-10-10</FechaVencimientoRSP>"))));

        s.stubFor(post(urlPathEqualTo("/else"))
            .withRequestBody(containing("<els:PagoDeuda>"))
            .willReturn(xml(soap("PagoDeudaResponse",
                "<CodigoMensajeRetornoPago>0</CodigoMensajeRetornoPago>"
                + "<MensajeRetornoPago>CORRECTO</MensajeRetornoPago>"
                + "<IdentificadorTransaccion>TX-100</IdentificadorTransaccion>"
                + "<CodigoIdentificadorPago>20180425001000003</CodigoIdentificadorPago>"
                + "<CodigoComprobante>2018001000000294383</CodigoComprobante>"
                + "<CodigoSuministro>10010681504</CodigoSuministro>"
                + "<MontoPago>23.10</MontoPago>"
                + "<FechaRegistroPago>2026-09-22 22:30:00</FechaRegistroPago>"))));

        s.stubFor(post(urlPathEqualTo("/else"))
            .withRequestBody(containing("<els:ConsultaPago>"))
            .willReturn(xml(soap("ConsultaPagoResponse",
                "<CodigoMensajeRetornoConsultaPago>0</CodigoMensajeRetornoConsultaPago>"
                + "<MensajeRetornoConsultaPago>CORRECTO</MensajeRetornoConsultaPago>"
                + "<IdentificadorTransaccion>TX-100</IdentificadorTransaccion>"
                + "<CodigoIdentificadorPago>20180425001000003</CodigoIdentificadorPago>"
                + "<CodigoComprobante>2018001000000294383</CodigoComprobante>"
                + "<CodigoSuministro>10010681504</CodigoSuministro>"
                + "<MontoPago>23.10</MontoPago>"
                + "<FechaRegistroPago>2026-09-22 22:30:00</FechaRegistroPago>"))));

        s.stubFor(post(urlPathEqualTo("/else"))
            .withRequestBody(containing("<els:ExtornoPago>"))
            .willReturn(xml(soap("ExtornoPagoResponse",
                "<CodigoMensajeRetornoExtorno>0</CodigoMensajeRetornoExtorno>"
                + "<MensajeRetornoExtorno>CORRECTO</MensajeRetornoExtorno>"
                + "<IdentificadorTransaccion>TX-100</IdentificadorTransaccion>"
                + "<CodigoIdentificadorExtorno>201804250010000037</CodigoIdentificadorExtorno>"
                + "<CodigoComprobante>2018001000000294383</CodigoComprobante>"
                + "<CodigoSuministro>10010681504</CodigoSuministro>"
                + "<MontoExtorno>23.10</MontoExtorno>"
                + "<FechaRegistroExtorno>2026-09-22 22:31:00</FechaRegistroExtorno>"))));
    }

    private static void configurarElectroUcayali(WireMockServer s) {
        s.stubFor(post(urlPathEqualTo("/eu/api/v1/electro/auth"))
            .willReturn(okJson("{\"token\":\"tkn-mock-123\",\"Expires_in\":\"86400\"}")));
        s.stubFor(post(urlPathEqualTo("/eu/api/v2/electro/consulta"))
            .willReturn(okJson("{\"codigo\":\"00\",\"mensaje\":\"CORRECTO\",\"nroSumin\":\"800006812\","
                + "\"nombreCliente\":\"JUAN PEREZ\",\"lstdebt\":[{\"numFactura\":\"201800100000\","
                + "\"montoDeuda\":19423.00,\"fechaEmision\":\"2026-09-10\","
                + "\"fechaVencimiento\":\"2026-10-10\",\"glosa\":\"RECIBO LUZ\"}]}")));
        s.stubFor(post(urlPathEqualTo("/eu/api/v1/electro/pago"))
            .willReturn(okJson("{\"codigo\":\"00\",\"mensaje\":\"CORRECTO\",\"nroSumin\":\"800006812\","
                + "\"numFactura\":\"201800100000\",\"numOperacionEmpresa\":\"654321\"}")));
        s.stubFor(post(urlPathEqualTo("/eu/api/v1/electro/extorno"))
            .willReturn(aResponse().withStatus(500).withBody("falla simulada")));
        s.stubFor(post(urlPathEqualTo("/eu/api/v1/electro/extorno_automatico_pago"))
            .willReturn(okJson("{\"codigo\":\"00\",\"mensaje\":\"CORRECTO\"}")));
        s.stubFor(post(urlPathEqualTo("/eu/api/v1/electro/extorno_automatico"))
            .willReturn(okJson("{\"codigo\":\"00\",\"mensaje\":\"CORRECTO\"}")));
    }

    private static void configurarSeal(WireMockServer s) {
        s.stubFor(post(urlPathEqualTo("/seal"))
            .willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "text/plain; charset=ISO-8859-1")
                .withBody(sealConsultaResponse())));
    }

    private static void configurarClaro(WireMockServer s) {
        String respuesta = XML_HEADER + "<Envelope><Body><pagoResponse><return>"
            + "<codigoRespuesta>00</codigoRespuesta>"
            + "<codigoAutorizacion>AUTH-123</codigoAutorizacion>"
            + "</return></pagoResponse></Body></Envelope>";
        s.stubFor(post(urlPathEqualTo("/claro"))
            .withRequestBody(containing("<ser:pago>"))
            .willReturn(xml(respuesta)));
    }

    private static void configurarUnivCusco(WireMockServer s) {
        String respuesta = XML_HEADER + "<Envelope><Body><ConsultarDeudaResponse>"
            + "<recaudosRs><detalle><respuesta><codigo>0001</codigo>"
            + "<descripcion>TRANSACCION REALIZADA CON EXITO</descripcion></respuesta>"
            + "<transaccion><numeroReferenciaDeuda>123456</numeroReferenciaDeuda>"
            + "<nombreCliente>ALUMNO UAC</nombreCliente><numeroOperacionEmpresa>220009</numeroOperacionEmpresa>"
            + "<indMasDeuda>0</indMasDeuda><cantidadDocsDeuda>1</cantidadDocsDeuda>"
            + "<listaDocumentos><documento><numero>T-012-145230</numero>"
            + "<descripcion>Pago unico</descripcion><fechaEmision>20250928</fechaEmision>"
            + "<fechaVencimiento>20250928</fechaVencimiento><importeDeuda>150.50</importeDeuda>"
            + "<importeDeudaMinima>50.00</importeDeudaMinima>"
            + "<indicadorRestriccPago>0</indicadorRestriccPago>"
            + "<cantidadSubconceptos>1</cantidadSubconceptos></documento></listaDocumentos>"
            + "</transaccion></detalle></recaudosRs></ConsultarDeudaResponse></Body></Envelope>";
        s.stubFor(post(urlPathEqualTo("/ucusco"))
            .withRequestBody(containing("<uac:ConsultarDeuda>"))
            .willReturn(xml(respuesta)));
    }

    private static void configurarYaGanaste(WireMockServer s) {
        String respuesta = XML_HEADER + "<Envelope><Body><consultaResponse>"
            + "<response><responseCode>00</responseCode>"
            + "<refOperador>REF-OP-1</refOperador><referenciaSigma>REF-PROV-1</referenciaSigma>"
            + "<importe>10.00</importe><estadoVenta>OK</estadoVenta>"
            + "<parametros><indice>1</indice><valor>CONSUH2H</valor></parametros>"
            + "</response></consultaResponse></Body></Envelope>";
        s.stubFor(post(urlPathEqualTo("/yaganaste"))
            .withRequestBody(containing("<net:consulta>"))
            .willReturn(xml(respuesta)));
    }

    private static void configurarMunicipalidadCusco(WireMockServer s) {

        // 1. RECUPERAR ORDEN DE PAGO
        String recuperarOrdenPago = """
            {
            "status": "00",
            "message": "Operación Realizada Correctamente",
            "data": [
                {
                "ordenpago": 13,
                "codcontribuyente": "0013473",
                "contribuyente": "CRISTIAN GUSTAVO CAVERO ARZUBIALDE",
                "monto": 320.9,
                "descripcion": "IMPUESTO VEHICULAR"
                }
            ]
            }
            """;

        s.stubFor(post(urlPathEqualTo("/api/servicio/recuperar_orden_pago"))
            .willReturn(okJson(recuperarOrdenPago)));


        // 2. VALIDAR ORDEN DE PAGO
        String validarOrdenPago = """
            {
            "status": "00",
            "message": "Operación Realizada Correctamente",
            "data": [
                {
                "ordenpago": 13,
                "codcontribuyente": "0013473",
                "contribuyente": "CRISTIAN GUSTAVO CAVERO ARZUBIALDE",
                "monto": 320.9,
                "descripcion": "IMPUESTO VEHICULAR",
                "validacion": "A45D"
                }
            ]
            }
            """;

        s.stubFor(post(urlPathEqualTo("/api/servicio/validar_orden_pago"))
            .willReturn(okJson(validarOrdenPago)));


        // 3. ACTUALIZAR ORDEN DE PAGO
        String actualizarOrdenPago = """
            {
            "status": "ok",
            "message": "Actualizado correctamente",
            "data": "Actualizado"
            }
            """;

        s.stubFor(post(urlPathEqualTo("/api/servicio/actualizar_orden_pago"))
            .willReturn(okJson(actualizarOrdenPago)));
    }

    private static void configurarWesternUnion(WireMockServer s) {

    final String NS = "http://gcr.sepsa.com.ar/wsdl/GatewayService/";

    // 1. Buscar producto
    String buscarProducto = XML_HEADER
        + "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" "
        + "xmlns:gat=\"" + NS + "\">"
        + "<soapenv:Header/><soapenv:Body>"
        + "<gat:buscarProductoResponse><response>"
        + "<idAgente>77519999</idAgente>"
        + "<idLocacion>91234</idLocacion>"
        + "<caja>C1234</caja>"
        + "<operador>test</operador>"
        + "<estado>ACEPTADO</estado>"
        + "<listaProducto><producto>"
        + "<idProducto>77520070</idProducto>"
        + "<descripcion>PRODUCTO DE PRUEBA</descripcion>"
        + "</producto></listaProducto>"
        + "</response></gat:buscarProductoResponse>"
        + "</soapenv:Body></soapenv:Envelope>";

    s.stubFor(post(urlPathEqualTo("/wu"))
        .withRequestBody(containing("<ns2:buscarProducto>"))
        .willReturn(xml(buscarProducto)));

    // 2. Consultar transacción
    String consultarTransaccion = XML_HEADER
        + "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" "
        + "xmlns:gat=\"" + NS + "\">"
        + "<soapenv:Header/><soapenv:Body>"
        + "<gat:consultarTransaccionResponse><response>"
        + "<idAgente>77519999</idAgente>"
        + "<idLocacion>91234</idLocacion>"
        + "<caja>C1234</caja>"
        + "<operador>test</operador>"
        + "<estado>ACEPTADO</estado>"
        + "<idProducto>77520070</idProducto>"
        + "<fecha>2016-09-26T19:26:27.990-03:00</fecha>"
        + "<descripcionCliente>CONSUELO LIBERTAD BECERRA DE R</descripcionCliente>"
        + "<listaOpcion><opcion>"
        + "<idProducto>77520070</idProducto>"
        + "<idTransaccion>1474928789158</idTransaccion>"
        + "<requiereDatosAdicionales>false</requiereDatosAdicionales>"
        + "<moneda>PEN</moneda>"
        + "<importe>971.25</importe>"
        + "<importeMinimo>0.00</importeMinimo>"
        + "<importeMaximo>1000.00</importeMaximo>"
        + "<descripcion>201606 CONSUELO LIBERTAD BECERRA DER</descripcion>"
        + "<importeVariable>false</importeVariable>"
        + "</opcion></listaOpcion>"
        + "</response></gat:consultarTransaccionResponse>"
        + "</soapenv:Body></soapenv:Envelope>";

    s.stubFor(post(urlPathEqualTo("/wu"))
        .withRequestBody(containing("<ns2:consultarTransaccion>"))
        .willReturn(xml(consultarTransaccion)));

    // 3. Consultar datos adicionales
    String consultarDatosAdicionales = XML_HEADER
        + "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" "
        + "xmlns:gat=\"" + NS + "\">"
        + "<soapenv:Header/><soapenv:Body>"
        + "<gat:consultarDatosAdicionalesResponse><response>"
        + "<idAgente>77519999</idAgente>"
        + "<idLocacion>91234</idLocacion>"
        + "<caja>C1234</caja>"
        + "<operador>test</operador>"
        + "<estado>ACEPTADO</estado>"
        + "<idProducto>77520070</idProducto>"
        + "<idTransaccion>1459388074447</idTransaccion>"
        + "<datosAdicionales><datoAdicional>"
        + "<descripcion>Nro de documento</descripcion>"
        + "<tipo>E</tipo>"
        + "<obligatorio>S</obligatorio>"
        + "<requiereValidacion>S</requiereValidacion>"
        + "<longitud>8</longitud>"
        + "</datoAdicional></datosAdicionales>"
        + "</response></gat:consultarDatosAdicionalesResponse>"
        + "</soapenv:Body></soapenv:Envelope>";

    s.stubFor(post(urlPathEqualTo("/wu"))
        .withRequestBody(containing("<ns2:consultarDatosAdicionales>"))
        .willReturn(xml(consultarDatosAdicionales)));

    // 4. Agregar datos adicionales
    String agregarDatosAdicionales = XML_HEADER
        + "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" "
        + "xmlns:gat=\"" + NS + "\">"
        + "<soapenv:Header/><soapenv:Body>"
        + "<gat:agregarDatosAdicionalesResponse><response>"
        + "<idAgente>77519999</idAgente>"
        + "<idLocacion>91234</idLocacion>"
        + "<caja>C1234</caja>"
        + "<operador>test</operador>"
        + "<estado>ACEPTADO</estado>"
        + "<idProducto>77520070</idProducto>"
        + "<idTransaccion>1459388074447</idTransaccion>"
        + "<datosAdicionales><datoAdicional>"
        + "<descripcion>Nro de documento</descripcion>"
        + "<tipo>E</tipo>"
        + "<obligatorio>S</obligatorio>"
        + "<requiereValidacion>S</requiereValidacion>"
        + "<valor>35647480</valor>"
        + "<longitud>8</longitud>"
        + "</datoAdicional></datosAdicionales>"
        + "<importe>603.10</importe>"
        + "</response></gat:agregarDatosAdicionalesResponse>"
        + "</soapenv:Body></soapenv:Envelope>";

    s.stubFor(post(urlPathEqualTo("/wu"))
        .withRequestBody(containing("<ns2:agregarDatosAdicionales>"))
        .willReturn(xml(agregarDatosAdicionales)));

    // 5. Confirmar lote
    String confirmarLote = XML_HEADER
        + "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" "
        + "xmlns:gat=\"" + NS + "\">"
        + "<soapenv:Header/><soapenv:Body>"
        + "<gat:confirmarLoteResponse><response>"
        + "<idAgente>77519999</idAgente>"
        + "<idLocacion>91234</idLocacion>"
        + "<caja>C1234</caja>"
        + "<operador>test</operador>"
        + "<estado>ACEPTADO</estado>"
        + "<idLote>LOT-TEST-0001</idLote>"
        + "<listaTransaccion><transaccion>"
        + "<idTransaccion>1474928789158</idTransaccion>"
        + "<estado>CONFIRMADO</estado>"
        + "<importe>971.25</importe>"
        + "</transaccion></listaTransaccion>"
        + "</response></gat:confirmarLoteResponse>"
        + "</soapenv:Body></soapenv:Envelope>";

    s.stubFor(post(urlPathEqualTo("/wu"))
        .withRequestBody(containing("<ns2:confirmarLote>"))
        .willReturn(xml(confirmarLote)));

    // 6. Confirmar directo
    String confirmarDirecto = XML_HEADER
        + "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" "
        + "xmlns:gat=\"" + NS + "\">"
        + "<soapenv:Header/><soapenv:Body>"
        + "<gat:confirmarDirectoResponse><response>"
        + "<idAgente>77519999</idAgente>"
        + "<idLocacion>91234</idLocacion>"
        + "<caja>C1234</caja>"
        + "<operador>test</operador>"
        + "<estado>ACEPTADO</estado>"
        + "<idTransaccion>1474928789158</idTransaccion>"
        + "<estado>CONFIRMADO</estado>"
        + "<importe>20.00</importe>"
        + "</response></gat:confirmarDirectoResponse>"
        + "</soapenv:Body></soapenv:Envelope>";

    s.stubFor(post(urlPathEqualTo("/wu"))
        .withRequestBody(containing("<ns2:confirmarDirecto>"))
        .willReturn(xml(confirmarDirecto)));

    // 7. Consultar lote
    String consultarLote = XML_HEADER
        + "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" "
        + "xmlns:gat=\"" + NS + "\">"
        + "<soapenv:Header/><soapenv:Body>"
        + "<gat:consultarLoteResponse><response>"
        + "<idAgente>77519999</idAgente>"
        + "<idLocacion>91234</idLocacion>"
        + "<caja>C1234</caja>"
        + "<operador>test</operador>"
        + "<estado>ACEPTADO</estado>"
        + "<idLote>LOT-TEST-0001</idLote>"
        + "<listaTransaccion><transaccion>"
        + "<idTransaccion>1474928789158</idTransaccion>"
        + "<estado>CONFIRMADO</estado>"
        + "<importe>971.25</importe>"
        + "</transaccion></listaTransaccion>"
        + "</response></gat:consultarLoteResponse>"
        + "</soapenv:Body></soapenv:Envelope>";

    s.stubFor(post(urlPathEqualTo("/wu"))
        .withRequestBody(containing("<ns2:consultarLote>"))
        .willReturn(xml(consultarLote)));

    // 8. Reimprimir transacción
    String reimprimirTransaccion = XML_HEADER
        + "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" "
        + "xmlns:gat=\"" + NS + "\">"
        + "<soapenv:Header/><soapenv:Body>"
        + "<gat:reimprimirTransaccionResponse><response>"
        + "<idAgente>77519999</idAgente>"
        + "<idLocacion>91234</idLocacion>"
        + "<caja>C1234</caja>"
        + "<operador>test</operador>"
        + "<estado>ACEPTADO</estado>"
        + "<idTransaccion>1474928789158</idTransaccion>"
        + "<comprobante>COMPROBANTE-DE-PRUEBA</comprobante>"
        + "</response></gat:reimprimirTransaccionResponse>"
        + "</soapenv:Body></soapenv:Envelope>";

    s.stubFor(post(urlPathEqualTo("/wu"))
        .withRequestBody(containing("<ns2:reimprimirTransaccion>"))
        .willReturn(xml(reimprimirTransaccion)));

    // 9. Anular transacción
    String anularTransaccion = XML_HEADER
        + "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" "
        + "xmlns:gat=\"" + NS + "\">"
        + "<soapenv:Header/><soapenv:Body>"
        + "<gat:anularTransaccionResponse><response>"
        + "<idAgente>77519999</idAgente>"
        + "<idLocacion>91234</idLocacion>"
        + "<caja>C1234</caja>"
        + "<operador>test</operador>"
        + "<estado>ACEPTADO</estado>"
        + "<idTransaccion>1474928789158</idTransaccion>"
        + "<idLote>LOT-ANUL-0001</idLote>"
        + "<estado>ANULADO</estado>"
        + "</response></gat:anularTransaccionResponse>"
        + "</soapenv:Body></soapenv:Envelope>";

    s.stubFor(post(urlPathEqualTo("/wu"))
        .withRequestBody(containing("<ns2:anularTransaccion>"))
        .willReturn(xml(anularTransaccion)));
    }


    private static void configurarUnsAac(WireMockServer s) {
        String clave = System.getenv("UNSAAC_CLAVE_CIFRADO");
        if (clave == null || clave.isBlank()) {
            clave = "_aaaae00th@h%h1234";
        }
        String consulta = "{\"codigo_transaccion\":\"O-000000001760986\","
            + "\"keymerchant\":\"20172474501\",\"importe\":\"300.50\",\"items\":1,"
            + "\"moneda\":\"1\",\"email\":\"171879@unsaac.edu.pe\","
            + "\"codigo_cliente\":\"435623\",\"nombres\":\"CASTRO-REYNA-DAVID\","
            + "\"descripcion\":\"Matricula pregrado 2022-2\",\"ccp\":\"10012\","
            + "\"conceptos\":[{\"nro\":1,\"codigo\":\"116\","
            + "\"descripcion\":\"Certificacion\",\"valor\":\"20.00\"}]}";
        s.stubFor(post(urlPathEqualTo("/demo-recaudacion/SRVPPConsultaDetallePagoCC"))
            .willReturn(json(envelope(true, null, "M02", AesCifrado.cifrar(consulta, clave)))));

        String pago = "{\"codigo_transaccion\":\"O-000000001760986\","
            + "\"codigo_pago\":\"V-000000000208456\",\"clave\":\"23300\","
            + "\"estado\":\"correcto\",\"mensaje\":\"\"}";
        s.stubFor(post(urlPathEqualTo("/demo-recaudacion/SRVPPGuardarPagoCC"))
            .willReturn(json(envelope(true, null, "M02", AesCifrado.cifrar(pago, clave)))));

        s.stubFor(post(urlPathEqualTo("/demo-recaudacion/SRVPPVerificarPagoCC"))
            .willReturn(json(envelope(true, null, "M02", null))));

        s.stubFor(post(urlPathEqualTo("/demo-recaudacion/SRVPPConfirmarPagoCC"))
            .willReturn(json(envelope(true, null, "M02", null))));
    }

    private static void configurarPayToPeru(WireMockServer s) {
        String respuesta = "{\"berror\":false,\"cmensaje\":\"OK\",\"ncodigo_pago\":123,"
            + "\"cnro_documento\":\"12345678\",\"cnombres\":\"JUAN\",\"capellidos\":\"PEREZ\","
            + "\"cemail\":\"juan@example.com\",\"nimporte\":10.5,\"nmoneda\":1,\"cconcepto\":\"RECIBO\"}";
        s.stubFor(post(urlPathEqualTo("/cmac/consulta_pago"))
            .willReturn(okJson(respuesta)));
        s.stubFor(post(urlPathEqualTo("/cmac/notificacion_pago"))
            .willReturn(okJson(respuesta)));
        s.stubFor(post(urlPathEqualTo("/cmac/confirmacion_pago"))
            .willReturn(okJson(respuesta)));
    }

    private static String envelope(boolean exito, String mensaje, String codresp, String objeto) {
        return "{\"exito\":" + exito + ",\"mensaje\":"
            + (mensaje == null ? "null" : "\"" + mensaje + "\"")
            + ",\"codresp\":\"" + codresp + "\",\"objeto\":"
            + (objeto == null ? "null" : "\"" + objeto + "\"") + "}";
    }

    private static com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder json(String cuerpo) {
        return aResponse().withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody(cuerpo);
    }

    private static void configurarUnivContinental(WireMockServer s) {

    // =========================================================
    // UNIVERSIDAD CONTINENTAL
    // =========================================================

    // 1. Consulta de deuda
    String consultaUniversidad = "{"
        + "\"Mensaje\":\"Operación exitosa\","
        + "\"Codigo\":\"00000\","
        + "\"CodigoContrato\":\"12345678\","
        + "\"Cliente\":\"JUAN PEREZ\","
        + "\"Datos\":[]"
        + "}";

    s.stubFor(post(urlPathEqualTo(
            "/univcontinental/api/pagouniversidad/consulta"))
        .willReturn(okJson(consultaUniversidad)));

    // 2. Pago de deuda
    String pagoUniversidad = "{"
        + "\"Mensaje\":\"Operación exitosa\","
        + "\"Codigo\":\"00000\","
        + "\"CodigoContrato\":\"12345678\","
        + "\"NumeroOperacion\":\"OP-20230420-000001\""
        + "}";

    s.stubFor(post(urlPathEqualTo(
            "/univcontinental/api/pagouniversidad/pago"))
        .willReturn(okJson(pagoUniversidad)));

    // 3. Extorno de deuda
    String extornoUniversidad = "{"
        + "\"Mensaje\":\"Operación exitosa\","
        + "\"Codigo\":\"00000\","
        + "\"CodigoContrato\":\"12345678\","
        + "\"NumeroOperacion\":\"OP-20230420-000001\""
        + "}";

    s.stubFor(post(urlPathEqualTo(
            "/univcontinental/api/pagouniversidad/extorno"))
        .willReturn(okJson(extornoUniversidad)));


    // =========================================================
    // CENTRO DE IDIOMAS
    // =========================================================

    // 4. Consulta de deuda
    String consultaIdiomas = "{"
        + "\"Mensaje\":\"Operación exitosa\","
        + "\"Codigo\":\"00000\","
        + "\"CodigoContrato\":\"12345678\","
        + "\"Cliente\":\"JUAN PEREZ\","
        + "\"Datos\":[]"
        + "}";

    s.stubFor(post(urlPathEqualTo(
            "/univcontinental/api/pagoidiomas/consulta"))
        .willReturn(okJson(consultaIdiomas)));

    // 5. Pago de deuda
    String pagoIdiomas = "{"
        + "\"Mensaje\":\"Operación exitosa\","
        + "\"Codigo\":\"00000\","
        + "\"CodigoContrato\":\"12345678\","
        + "\"NumeroOperacion\":\"OP-20230420-000001\""
        + "}";

    s.stubFor(post(urlPathEqualTo(
            "/univcontinental/api/pagoidiomas/pago"))
        .willReturn(okJson(pagoIdiomas)));

    // 6. Extorno de deuda
    String extornoIdiomas = "{"
        + "\"Mensaje\":\"Operación exitosa\","
        + "\"Codigo\":\"00000\","
        + "\"CodigoContrato\":\"12345678\","
        + "\"NumeroOperacion\":\"OP-20230420-000001\""
        + "}";

    s.stubFor(post(urlPathEqualTo(
            "/univcontinental/api/pagoidiomas/extorno"))
        .willReturn(okJson(extornoIdiomas)));
    }


    private static com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder xml(String cuerpo) {
        return aResponse().withStatus(200)
            .withHeader("Content-Type", "text/xml; charset=utf-8")
            .withBody(cuerpo);
    }

    private static String soap(String operacionRespuesta, String contenido) {
        return XML_HEADER + "<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">"
            + "<soap:Body><" + operacionRespuesta + " xmlns=\"http://tempuri.org/\">" + contenido
            + "</" + operacionRespuesta + "></soap:Body></soap:Envelope>";
    }

    private static String sealConsultaResponse() {
        String contenido = padRight("INTERBA", 7) + padRight("98787", 6) + padLeft("9999", 4)
            + padRight("DELGADO DE VIZCARRA NORA", 50)
            + padRight("CALLE NICOLAS DE PIEROLA NRO 117-2", 50);
        String campo121 = padLeft(String.valueOf(contenido.length() + 4), 4) + contenido;
        return "0210" + "F03804818E808000" + "0000000000000080"
            + padLeft("", 19) + "310000" + "000000150000" + "369571" + "123846" + "20100416"
            + "010" + "10" + "40001000" + "20013005" + "123456789012" + "000001" + "00"
            + "00000000" + "604" + campo121;
    }

    private static String padLeft(String valor, int longitud) {
        return "0".repeat(Math.max(0, longitud - valor.length())) + valor;
    }

    private static String padRight(String valor, int longitud) {
        return valor + " ".repeat(Math.max(0, longitud - valor.length()));
    }
}
