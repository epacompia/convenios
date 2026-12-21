import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;

/**
 * Servidor de mocks para los 10 convenios sin servicio real.
 * UNSAAC y PAYTOPERU NO se mockean aqui (usan sus URLs reales).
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
        configurarUnivContinental(servidor);

        System.out.println("Mocks de convenios escuchando en http://localhost:" + puerto);
        System.out.println("Convenios mockeados: ELSE, ELECTRO_UCAYALI, SEAL, CLARO, UNIVCUSCO, "
            + "YAGANASTE, MUNICIPALIDAD_CUSCO, WESTERN_UNION, UNIVCONTINENTAL_UNIVERSIDAD, "
            + "UNIVCONTINENTAL_CIDIOMAS");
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
        s.stubFor(post(urlPathEqualTo("/muni/recuperar_orden_pago"))
            .willReturn(okJson("{\"status\":\"00\",\"message\":\"OK\",\"data\":[{\"ordenpago\":\"123\"}]}")));
    }

    private static void configurarWesternUnion(WireMockServer s) {
        String respuesta = XML_HEADER
            + "<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\"><soap:Body>"
            + "<ns2:buscarProductoResponse xmlns:ns2=\"http://gcr.sepsa.com.ar/wsdl/GatewayService/\">"
            + "<response><codigoRespuesta>00</codigoRespuesta>"
            + "<refOperador>REF-OP-1</refOperador><referenciaSigma>REF-PROV-1</referenciaSigma>"
            + "<descripcionCliente>CLIENTE WU</descripcionCliente>"
            + "<importe>10.00</importe><moneda>PEN</moneda><estado>OK</estado>"
            + "</response></ns2:buscarProductoResponse></soap:Body></soap:Envelope>";
        s.stubFor(post(urlPathEqualTo("/wu"))
            .willReturn(xml(respuesta)));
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
