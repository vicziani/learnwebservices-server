package com.learnwebservices.services.hello;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class HelloRestTestClientIT {

    @Autowired
    RestTestClient restClient;

    @Test
    void hello() {
        // language=XML
        String request = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:hel="http://learnwebservices.com/services/hello">
                   <soapenv:Header/>
                   <soapenv:Body>
                      <hel:HelloRequest>
                         <hel:Name>John Doe</hel:Name>
                      </hel:HelloRequest>
                   </soapenv:Body>
                </soapenv:Envelope>
                """;

        // language=XML
        String response = """
                <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
                   <soap:Body>
                      <HelloResponse xmlns="http://learnwebservices.com/services/hello">
                         <Message>Hello John Doe!</Message>
                      </HelloResponse>
                   </soap:Body>
                </soap:Envelope>
                """;

        restClient
                .post()
                .uri("/services/hello")
                .contentType(MediaType.APPLICATION_XML)
                .header("SOAPAction", "")
                .body(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody().xml(response);
    }

    @Test
    void services() {
        restClient
                .get()
                .uri("/services")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(body -> assertThat(body).contains("HelloEndpoint"));
    }

    @Test
    void wsdl() {
        restClient
                .get()
                .uri("/services/hello?wsdl")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .xpath("definitions/service/@name").isEqualTo("HelloEndpointService");
    }
}
