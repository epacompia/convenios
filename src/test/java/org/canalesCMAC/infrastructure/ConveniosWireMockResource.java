package org.canalesCMAC.infrastructure;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;

import java.util.HashMap;
import java.util.Map;

import org.canalesCMAC.adapter.out.unsaac.AesCifrado;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;

public class ConveniosWireMockResource implements QuarkusTestResourceLifecycleManager {

    private static final String XML_HEADER = "<?xml version=\"1.0\" encoding=\"utf-8\"?>";
    private static final String NAMESPACE = "http://tempuri.org/";

    private WireMockServer elseServer;
    private WireMockServer euServer;
    private WireMockServer sealServer;
    private WireMockServer claroServer;
    private WireMockServer ucuscoServer;
    private WireMockServer yaganasteServer;
    private WireMockServer muniCuscoServer;
    private WireMockServer payToPeruServer;
    private WireMockServer unsaacServer;
    private WireMockServer westernUnionServer;
    private WireMockServer univContinentalServer;

    @Override
    public Map<String, String> start() {
        elseServer = servidor();
        euServer = servidor();
        sealServer = servidor();
        claroServer = servidor();
        ucuscoServer = servidor();
        yaganasteServer = servidor();
        muniCuscoServer = servidor();
        payToPeruServer = servidor();
        unsaacServer = servidor();
        westernUnionServer = servidor();
        univContinentalServer = servidor();
        configurarElse();
        configurarEu();
        configurarSeal();
        configurarClaro();
        configurarUCusco();
        configurarYaGanaste();
        configurarMuniCusco();
        configurarPayToPeru();
        configurarUnsAac();
        configurarWesternUnion();
        configurarUnivContinental();

        Map<String, String> propiedades = new HashMap<>();
        propiedades.put("convenio.ELSE.url",
            "http://localhost:" + elseServer.port() + "/wApiCobranzaLinea/SCobranza.svc");
        propiedades.put("convenio.ELECTRO_UCAYALI.url", 
            "http://localhost:" + euServer.port());
        propiedades.put("convenio.SEAL.url", "http://localhost:" + sealServer.port() + "/seal");
        propiedades.put("convenio.CLARO.url", "http://localhost:" + claroServer.port() + "/mockServiciosClaro");
        propiedades.put("convenio.UNIVCUSCO.url", 
            "http://localhost:" + ucuscoServer.port() + "/mockRecaudosSoapBinding");
        propiedades.put("convenio.YAGANASTE.url", "http://localhost:" + yaganasteServer.port() + "/mockSigmaService");
        propiedades.put("convenio.MUNICIPALIDAD_CUSCO.url",
            "http://localhost:" + muniCuscoServer.port() + "/api/servicio");
        propiedades.put("convenio.PAYTOPERU.url", "http://localhost:" + payToPeruServer.port() + "/cmac");
        propiedades.put("convenio.UNSAAC.url",
            "http://localhost:" + unsaacServer.port() + "/demo-recaudacion");
        propiedades.put("convenio.UNSAAC.claveCifrado", "_aaaae00th@h%h1234");
        propiedades.put("convenio.WESTERN_UNION.url",
            "http://localhost:" + westernUnionServer.port() + "/mockGatewayService");
        propiedades.put("convenio.UNIVCONTINENTAL_UNIVERSIDAD.url",
            "http://localhost:" + univContinentalServer.port());
        propiedades.put("convenio.UNIVCONTINENTAL_CIDIOMAS.url",
            "http://localhost:" + univContinentalServer.port());
        return propiedades;
    }

    @Override
    public void stop() {
        for (WireMockServer servidor : new WireMockServer[] {
            elseServer, euServer, sealServer, claroServer, ucuscoServer, yaganasteServer,
            muniCuscoServer, payToPeruServer, unsaacServer, westernUnionServer,
            univContinentalServer }) {
            if (servidor != null) {
                servidor.stop();
            }
        }
    }

    private static WireMockServer servidor() {
        WireMockServer servidor = new WireMockServer(WireMockConfiguration.options().dynamicPort());
        servidor.start();
        return servidor;
    }

    private void configurarElse() {
        stubElseConsultaDeuda();
        stubElsePagoDeuda();
        stubElseExtornoPago();
    }

    private void stubElseConsultaDeuda() {
        String respuesta = soap("ConsultaDeudaResponse",
            "<CodigoMensajeRetornoConsulta>0</CodigoMensajeRetornoConsulta>" +
            "<MensajeRetornoConsulta>CORRECTO</MensajeRetornoConsulta>" +
            "<IdentificadorTransaccion>TX-100</IdentificadorTransaccion>" +
            "<CodigoComprobante>2018001000000294383</CodigoComprobante>" +
            "<CodigoSuministro>10010681504</CodigoSuministro>" +
            "<NombreCliente>JUAN PEREZ</NombreCliente>" +
            "<NumeroDocumento>20123456789</NumeroDocumento>" +
            "<MontoAPagarConsulta>23.10</MontoAPagarConsulta>" +
            "<FechaEmision>2026-09-10</FechaEmision>" +
            "<FechaVencimiento>2026-10-10</FechaVencimiento>" +
            "<FechaVencimientoRSP>2026-10-10</FechaVencimientoRSP>");
        elseServer.stubFor(post(urlPathEqualTo("/wApiCobranzaLinea/SCobranza.svc"))
            .withHeader("SOAPAction", equalTo("\"http://tempuri.org/ISCobranza/ConsultaDeuda\""))
            .withRequestBody(containing("<els:ConsultaDeuda>"))
            .withRequestBody(containing("<els:consultaDeudaPeticion>"))
            .withRequestBody(containing("<wsc:DatoConsulta>"))
            .willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "text/xml; charset=utf-8")
                .withBody(respuesta)));
    }

    private void stubElsePagoDeuda() {
        String respuesta = soap("PagoDeudaResponse",
            "<CodigoMensajeRetornoPago>0</CodigoMensajeRetornoPago>" +
            "<MensajeRetornoPago>CORRECTO</MensajeRetornoPago>" +
            "<IdentificadorTransaccion>TX-100</IdentificadorTransaccion>" +
            "<CodigoIdentificadorPago>20180425001000003</CodigoIdentificadorPago>" +
            "<CodigoComprobante>2018001000000294383</CodigoComprobante>" +
            "<CodigoSuministro>10010681504</CodigoSuministro>" +
            "<MontoPago>23.10</MontoPago>" +
            "<FechaRegistroPago>2026-09-22 22:30:00</FechaRegistroPago>");
        elseServer.stubFor(post(urlPathEqualTo("/wApiCobranzaLinea/SCobranza.svc"))
            .withHeader("SOAPAction", equalTo("\"http://tempuri.org/ISCobranza/PagoDeuda\""))
            .withRequestBody(containing("<els:PagoDeuda>"))
            .withRequestBody(containing("<els:pagoDeudaPeticion>"))
            .withRequestBody(containing("<wsc:CodigoComprobante>"))
            .willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "text/xml; charset=utf-8")
                .withBody(respuesta)));
        elseServer.stubFor(post(urlPathEqualTo("/wApiCobranzaLinea/SCobranza.svc"))
            .withHeader("SOAPAction", equalTo("\"http://tempuri.org/ISCobranza/ConsultaPago\""))
            .withRequestBody(containing("<els:ConsultaPago>"))
            .withRequestBody(containing("<els:consultaPagoPeticion>"))
            .withRequestBody(containing("<wsc:CodigoComprobante>"))
            .willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "text/xml; charset=utf-8")
                .withBody(soap("ConsultaPagoResponse",
                    "<CodigoMensajeRetornoConsultaPago>0</CodigoMensajeRetornoConsultaPago>"
                    + "<MensajeRetornoConsultaPago>CORRECTO</MensajeRetornoConsultaPago>"
                    + "<IdentificadorTransaccion>TX-100</IdentificadorTransaccion>"
                    + "<CodigoIdentificadorPago>20180425001000003</CodigoIdentificadorPago>"
                    + "<CodigoComprobante>2018001000000294383</CodigoComprobante>"
                    + "<CodigoSuministro>10010681504</CodigoSuministro>"
                    + "<MontoPago>23.10</MontoPago>"
                    + "<FechaRegistroPago>2026-09-22 22:30:00</FechaRegistroPago>"))));
    }

    private void stubElseExtornoPago() {
        String respuesta = soap("ExtornoPagoResponse",
            "<CodigoMensajeRetornoExtorno>0</CodigoMensajeRetornoExtorno>" +
            "<MensajeRetornoExtorno>CORRECTO</MensajeRetornoExtorno>" +
            "<IdentificadorTransaccion>TX-100</IdentificadorTransaccion>" +
            "<CodigoIdentificadorExtorno>201804250010000037</CodigoIdentificadorExtorno>" +
            "<CodigoComprobante>2018001000000294383</CodigoComprobante>" +
            "<CodigoSuministro>10010681504</CodigoSuministro>" +
            "<MontoExtorno>23.10</MontoExtorno>" +
            "<FechaRegistroExtorno>2026-09-22 22:31:00</FechaRegistroExtorno>");
        elseServer.stubFor(post(urlPathEqualTo("/wApiCobranzaLinea/SCobranza.svc"))
            .withHeader("SOAPAction", equalTo("\"http://tempuri.org/ISCobranza/ExtornoPago\""))
            .withRequestBody(containing("<els:ExtornoPago>"))
            .withRequestBody(containing("<els:extornoPagoPeticion>"))
            .withRequestBody(containing("<wsc:CodigoComprobante>"))
            .willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "text/xml; charset=utf-8")
                .withBody(respuesta)));
    }

    private void configurarEu() {
        euServer.stubFor(post(urlPathEqualTo("/api/v1/electro/auth"))
            .willReturn(okJson("{\"token\":\"tkn-e2e-123\",\"Expires_in\":\"86400\"}")));
        euServer.stubFor(post(urlPathEqualTo("/api/v2/electro/consulta"))
            .willReturn(okJson("{\"codigo\":\"00\",\"mensaje\":\"CORRECTO\",\"nroSumin\":\"800006812\","
                + "\"nombreCliente\":\"JUAN PEREZ\",\"lstdebt\":[{\"numFactura\":\"201800100000\","
                + "\"montoDeuda\":19423.00,\"fechaEmision\":\"2026-09-10\","
                + "\"fechaVencimiento\":\"2026-10-10\",\"glosa\":\"RECIBO LUZ\"}]}")));
        euServer.stubFor(post(urlPathEqualTo("/api/v1/electro/pago"))
            .willReturn(okJson("{\"codigo\":\"00\",\"mensaje\":\"CORRECTO\",\"nroSumin\":\"800006812\","
                + "\"numFactura\":\"201800100000\",\"numOperacionEmpresa\":\"654321\"}")));
        euServer.stubFor(post(urlPathEqualTo("/api/v1/electro/extorno"))
            .willReturn(aResponse().withStatus(500).withBody("falla simulada")));
        euServer.stubFor(post(urlPathEqualTo("/api/v1/electro/extorno_automatico_pago"))
            .willReturn(okJson("{\"codigo\":\"00\",\"mensaje\":\"CORRECTO\"}")));
        euServer.stubFor(post(urlPathEqualTo("/api/v1/electro/extorno_automatico"))
            .willReturn(okJson("{\"codigo\":\"00\",\"mensaje\":\"CORRECTO\"}")));
    }

    private void configurarSeal() {
        sealServer.stubFor(post(urlPathEqualTo("/seal"))
            .willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "text/plain; charset=ISO-8859-1")
                .withBody(sealConsultaResponse())));
    }

    private void configurarClaro() {
        String respuesta = XML_HEADER + "<Envelope><Body><pagoResponse><return>"
            + "<codigoRespuesta>00</codigoRespuesta>"
            + "<codigoAutorizacion>AUTH-123</codigoAutorizacion>"
            + "</return></pagoResponse></Body></Envelope>";
        claroServer.stubFor(post(urlPathEqualTo("/mockServiciosClaro"))
            .withRequestBody(containing("<ser:pago>"))
            .willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "text/xml; charset=utf-8")
                .withBody(respuesta)));
    }

    private void configurarUCusco() {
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
        ucuscoServer.stubFor(post(urlPathEqualTo("/mockRecaudosSoapBinding"))
            .withRequestBody(containing("<uac:ConsultarDeuda>"))
            .willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "text/xml; charset=utf-8")
                .withBody(respuesta)));
    }

    private void configurarYaGanaste() {
        String respuesta = XML_HEADER + "<Envelope><Body><consultaResponse>"
            + "<response><responseCode>00</responseCode>"
            + "<refOperador>REF-OP-1</refOperador><referenciaSigma>REF-PROV-1</referenciaSigma>"
            + "<importe>10.00</importe><estadoVenta>OK</estadoVenta>"
            + "<parametros><indice>1</indice><valor>CONSUH2H</valor></parametros>"
            + "</response></consultaResponse></Body></Envelope>";
        yaganasteServer.stubFor(post(urlPathEqualTo("/mockSigmaService"))
            .withRequestBody(containing("<net:consulta>"))
            .willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "text/xml; charset=utf-8")
                .withBody(respuesta)));
    }

    private void configurarMuniCusco() {
        muniCuscoServer.stubFor(post(urlPathEqualTo("/api/servicio/recuperar_orden_pago"))
            .willReturn(okJson("{\"status\":\"00\",\"message\":\"OK\",\"data\":[{\"ordenpago\":\"123\"}]}")));
    }

    private void configurarPayToPeru() {
        String respuesta = "{\"berror\":false,\"cmensaje\":\"OK\",\"ncodigo_pago\":123,"
            + "\"cnro_documento\":\"12345678\",\"cnombres\":\"JUAN\",\"capellidos\":\"PEREZ\","
            + "\"cemail\":\"juan@example.com\",\"nimporte\":10.5,\"nmoneda\":1,\"cconcepto\":\"RECIBO\"}";
        payToPeruServer.stubFor(post(urlPathEqualTo("/cmac/consulta_pago"))
            .willReturn(okJson(respuesta)));
        payToPeruServer.stubFor(post(urlPathEqualTo("/cmac/notificacion_pago"))
            .willReturn(okJson(respuesta)));
        payToPeruServer.stubFor(post(urlPathEqualTo("/cmac/confirmacion_pago"))
            .willReturn(okJson(respuesta)));
    }

    private void configurarUnsAac() {
        String clave = "_aaaae00th@h%h1234";
        String consulta = "{\"codigo_transaccion\":\"O-000000001760986\","
            + "\"keymerchant\":\"20172474501\",\"importe\":\"300.50\",\"items\":1,"
            + "\"moneda\":\"1\",\"email\":\"171879@unsaac.edu.pe\","
            + "\"codigo_cliente\":\"435623\",\"nombres\":\"CASTRO-REYNA-DAVID\","
            + "\"descripción\":\"Matricula pregrado 2022-2\",\"ccp\":\"10012\","
            + "\"conceptos\":[{\"nro\":1,\"codigo\":\"116\","
            + "\"descripcion\":\"Certificacion\",\"valor\":\"20.00\"}]}";
        unsaacServer.stubFor(post(urlPathEqualTo("/demo-recaudacion/SRVPPConsultaDetallePagoCC"))
            .willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody(envelope(true, null, "M02", AesCifrado.cifrar(consulta, clave)))));

        String pago = "{\"codigo_transaccion\":\"O-000000001760986\","
            + "\"codigo_pago\":\"V-000000000208456\",\"clave\":\"23300\","
            + "\"estado\":\"correcto\",\"mensaje\":\"\"}";
        unsaacServer.stubFor(post(urlPathEqualTo("/demo-recaudacion/SRVPPGuardarPagoCC"))
            .willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody(envelope(true, null, "M02", AesCifrado.cifrar(pago, clave)))));

        unsaacServer.stubFor(post(urlPathEqualTo("/demo-recaudacion/SRVPPVerificarPagoCC"))
            .willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody(envelope(true, null, "M02", null))));

        unsaacServer.stubFor(post(urlPathEqualTo("/demo-recaudacion/SRVPPConfirmarPagoCC"))
            .willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody(envelope(true, null, "M02", null))));
    }

    private void configurarWesternUnion() {
        String respuesta = XML_HEADER
            + "<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\"><soap:Body>"
            + "<ns2:buscarProductoResponse xmlns:ns2=\"http://gcr.sepsa.com.ar/wsdl/GatewayService/\">"
            + "<response><codigoRespuesta>00</codigoRespuesta>"
            + "<refOperador>REF-OP-1</refOperador><referenciaSigma>REF-PROV-1</referenciaSigma>"
            + "<descripcionCliente>CLIENTE WU</descripcionCliente>"
            + "<importe>10.00</importe><moneda>PEN</moneda><estado>OK</estado>"
            + "</response></ns2:buscarProductoResponse></soap:Body></soap:Envelope>";
        westernUnionServer.stubFor(post(urlPathEqualTo("/mockGatewayService"))
            .willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "text/xml; charset=utf-8")
                .withBody(respuesta)));
    }

    private void configurarUnivContinental() {
        String respuesta = "{\"Codigo\":\"00000\",\"Mensaje\":\"OK\",\"CodigoContrato\":\"12345678\","
            + "\"Cliente\":\"ALUMNO CONTINENTAL\",\"NumeroOperacion\":\"OP-1\",\"Datos\":["
            + "{\"FechaCreacion\":\"2026-09-01\",\"FechaVencimiento\":\"2026-10-01\","
            + "\"Moneda\":\"PEN\",\"Monto\":250.00,\"NumeroDocumento\":\"DOC-1\","
            + "\"Periodo\":\"2026-10\"}]}";
        univContinentalServer.stubFor(post(urlPathEqualTo("/api/pagouniversidad/consulta"))
            .willReturn(okJson(respuesta)));
        univContinentalServer.stubFor(post(urlPathEqualTo("/api/pagoidiomas/consulta"))
            .willReturn(okJson(respuesta)));
    }

    private String envelope(boolean exito, String mensaje, String codresp, String objeto) {
        return "{\"exito\":" + exito + ",\"mensaje\":"
            + (mensaje == null ? "null" : "\"" + mensaje + "\"")
            + ",\"codresp\":\"" + codresp + "\",\"objeto\":"
            + (objeto == null ? "null" : "\"" + objeto + "\"") + "}";
    }

    private String sealConsultaResponse() {
        String contenido = padRight("INTERBA", 7) + padRight("98787", 6) + padLeft("9999", 4)
            + padRight("DELGADO DE VIZCARRA NORA", 50) + padRight("CALLE NICOLAS DE PIEROLA NRO 117-2", 50);
        String campo121 = padLeft(String.valueOf(contenido.length() + 4), 4) + contenido;
        return "0210" + "F03804818E808000" + "0000000000000080"
            + padLeft("", 19) + "310000" + "000000150000" + "369571" + "123846" + "20100416"
            + "010" + "10" + "40001000" + "20013005" + "123456789012" + "000001" + "00"
            + "00000000" + "604" + campo121;
    }

    private String padLeft(String valor, int longitud) {
        return "0".repeat(Math.max(0, longitud - valor.length())) + valor;
    }

    private String padRight(String valor, int longitud) {
        return valor + " ".repeat(Math.max(0, longitud - valor.length()));
    }

    private String soap(String operacionRespuesta, String contenido) {
        return XML_HEADER + "<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">"
            + "<soap:Body><" + operacionRespuesta + " xmlns=\"" + NAMESPACE + "\">" + contenido
            + "</" + operacionRespuesta + "></soap:Body></soap:Envelope>";
    }
}
