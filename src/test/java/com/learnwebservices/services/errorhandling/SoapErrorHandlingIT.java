package com.learnwebservices.services.errorhandling;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@ExtendWith(OutputCaptureExtension.class)
class SoapErrorHandlingIT {

    static final String URL = "/services/hello";

    static final String SOAP_11 = "http://schemas.xmlsoap.org/soap/envelope/";

    static final String HELP_URL = "https://www.learnwebservices.com/";

    static final String VALID_BODY = "<h:HelloRequest><h:Name>John Doe</h:Name></h:HelloRequest>";

    @Autowired
    RestTestClient restClient;

    int logStart;

    @BeforeEach
    void skipStartupLog(CapturedOutput output) {
        logStart = output.length();
    }

    @ParameterizedTest
    @ValueSource(strings = {"GET", "PUT", "DELETE", "OPTIONS", "PATCH"})
    void methodNotAllowed(String method, CapturedOutput output) {
        restClient.method(HttpMethod.valueOf(method)).uri(URL)
                .exchange()
                .expectStatus().isEqualTo(405)
                .expectHeader().valueEquals("Allow", "POST")
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_PLAIN)
                .expectBody(String.class)
                .value(body -> assertThat(body).contains("POST", HELP_URL));
        assertLoggedOnlyAtDebugLevel(output);
    }

    @ParameterizedTest
    @ValueSource(strings = {"application/json", "application/xml", "application/soap+xml", "text/plain"})
    void unsupportedMediaType(String contentType, CapturedOutput output) {
        restClient.post().uri(URL)
                .contentType(MediaType.parseMediaType(contentType))
                .body(envelope(SOAP_11, "", VALID_BODY).getBytes())
                .exchange()
                .expectStatus().isEqualTo(415)
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_PLAIN)
                .expectBody(String.class)
                .value(body -> assertThat(body).contains("text/xml", HELP_URL));
        assertLoggedOnlyAtDebugLevel(output);
    }

    @Test
    void missingContentType() {
        restClient.post().uri(URL)
                .exchange()
                .expectStatus().isEqualTo(415);
    }

    @Test
    void contentTooLarge(CapturedOutput output) {
        restClient.post().uri(URL)
                .contentType(MediaType.TEXT_XML)
                .body(envelope(SOAP_11, "", "<h:HelloRequest><h:Name>" + "a".repeat(4096) + "</h:Name></h:HelloRequest>"))
                .exchange()
                .expectStatus().isEqualTo(413)
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_PLAIN)
                .expectBody(String.class)
                .value(body -> assertThat(body).contains("4 KB", HELP_URL));
        assertLoggedOnlyAtDebugLevel(output);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "not xml", "{\"name\": \"John Doe\"}", "<soapenv:Envelope",
            "<s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\"><s:Body>"
                    + "<HelloRequest xmlns=\"http://learnwebservices.com/services/hello\"><Name>John</Nam></HelloRequest>",
            "<!DOCTYPE a [<!ENTITY e \"x\">]><a>&e;</a>"})
    void notWellFormedXml(String request, CapturedOutput output) {
        assertFault(request, "Client", "well-formed XML");
        assertLoggedOnlyAtDebugLevel(output);
    }

    @Test
    void rootIsNotEnvelope(CapturedOutput output) {
        assertFault("<s:Message xmlns:s=\"%s\"/>".formatted(SOAP_11), "Client", "Envelope");
        assertLoggedOnlyAtDebugLevel(output);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "<h:Unknown/>"})
    void unknownOperation(String body, CapturedOutput output) {
        assertFault(envelope(SOAP_11, "", body), "Client", "known operation");
        assertLoggedOnlyAtDebugLevel(output);
    }

    @Test
    void soapActionMismatch(CapturedOutput output) {
        assertFault(envelope(SOAP_11, "", VALID_BODY), "\"unknown\"", "Client", "omit the header or set it to an empty string");
        assertLoggedOnlyAtDebugLevel(output);
    }

    @ParameterizedTest
    @ValueSource(strings = {"<HelloRequest><Name>John Doe</Name></HelloRequest>",
            "<h:HelloRequest><Name>John Doe</Name></h:HelloRequest>"})
    void wrongNamespace(String body, CapturedOutput output) {
        assertFault(envelope(SOAP_11, "", body), "Client", "namespaces of the elements");
        assertLoggedOnlyAtDebugLevel(output);
    }

    @Test
    void missingName(CapturedOutput output) {
        assertFault(envelope(SOAP_11, "", "<h:HelloRequest/>"), "Client", "Name element is missing");
        assertLoggedOnlyAtDebugLevel(output);
    }

    @ParameterizedTest
    @CsvSource({"http://www.w3.org/2003/05/soap-envelope", "http://example.com/unknown"})
    void versionMismatch(String namespace, CapturedOutput output) {
        assertFault(envelope(namespace, "", VALID_BODY), "VersionMismatch", "SOAP 1.1");
        assertLoggedOnlyAtDebugLevel(output);
    }

    @Test
    void mustUnderstand(CapturedOutput output) {
        var header = "<x:Unknown xmlns:x=\"http://example.com/\" soapenv:mustUnderstand=\"1\"/>";
        assertFault(envelope(SOAP_11, header, VALID_BODY), "MustUnderstand", "mustUnderstand");
        assertLoggedOnlyAtDebugLevel(output);
    }

    @Test
    void emptyNameIsAccepted() {
        restClient.post().uri(URL)
                .contentType(MediaType.TEXT_XML)
                .body(envelope(SOAP_11, "", "<h:HelloRequest><h:Name/></h:HelloRequest>"))
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(body -> assertThat(body).contains("Hello !"));
    }

    @Test
    void corsPreflight() {
        restClient.options().uri(URL)
                .header("Origin", "http://localhost:4000")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "content-type,soapaction")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals("Access-Control-Allow-Origin", "http://localhost:4000");
    }

    @Test
    void otherUrlIsNotAffected() {
        restClient.get().uri("/actuator/health").exchange().expectStatus().isOk();
    }

    private void assertFault(String request, String code, String message) {
        assertFault(request, "\"\"", code, message);
    }

    private void assertFault(String request, String soapAction, String code, String message) {
        restClient.post().uri(URL)
                .contentType(MediaType.TEXT_XML)
                .header("SOAPAction", soapAction)
                .body(request)
                .exchange()
                .expectStatus().isEqualTo(500)
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_XML)
                .expectBody(String.class)
                .value(body -> assertThat(body)
                        .contains("<soap:Envelope xmlns:soap=\"" + SOAP_11 + "\"")
                        .contains("<faultcode>soap:" + code + "</faultcode>")
                        .contains(message, HELP_URL)
                        .doesNotContain("Exception", "org.apache", "<detail"));
    }

    private void assertLoggedOnlyAtDebugLevel(CapturedOutput output) {
        assertThat(output.toString().substring(logStart)).contains(" DEBUG ").doesNotContain(" INFO ", " WARN ", " ERROR ");
    }

    private String envelope(String namespace, String header, String body) {
        return """
                <soapenv:Envelope xmlns:soapenv="%s" xmlns:h="http://learnwebservices.com/services/hello">
                   <soapenv:Header>%s</soapenv:Header>
                   <soapenv:Body>%s</soapenv:Body>
                </soapenv:Envelope>
                """.formatted(namespace, header, body);
    }
}
