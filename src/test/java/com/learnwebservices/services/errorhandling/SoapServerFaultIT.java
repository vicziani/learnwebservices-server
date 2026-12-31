package com.learnwebservices.services.errorhandling;

import com.learnwebservices.services.hello.HelloEndpoint;
import com.learnwebservices.services.hello.HelloRequest;
import com.learnwebservices.services.hello.HelloResponse;
import jakarta.jws.WebService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@ExtendWith(OutputCaptureExtension.class)
class SoapServerFaultIT {

    @Autowired
    RestTestClient restClient;

    @Test
    void serverFaultWithoutInternalDetails(CapturedOutput output) {
        restClient.post().uri("/services/hello")
                .contentType(MediaType.TEXT_XML)
                .body("""
                        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/">
                           <soapenv:Body>
                              <HelloRequest xmlns="http://learnwebservices.com/services/hello"><Name>John Doe</Name></HelloRequest>
                           </soapenv:Body>
                        </soapenv:Envelope>
                        """)
                .exchange()
                .expectStatus().isEqualTo(500)
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_XML)
                .expectBody(String.class)
                .value(body -> assertThat(body)
                        .contains("<faultcode>soap:Server</faultcode>", "https://www.learnwebservices.com/")
                        .doesNotContain("secret", "Exception", "<detail"));
        assertThat(output).contains(" DEBUG ", "secret").doesNotContain(" WARN ", " ERROR ");
    }

    @TestConfiguration
    static class FailingEndpointConfiguration {

        @Bean
        @Primary
        HelloEndpoint failingHelloEndpoint() {
            return new FailingHelloEndpoint();
        }
    }

    @WebService(targetNamespace = "http://learnwebservices.com/services/hello",
            endpointInterface = "com.learnwebservices.services.hello.HelloEndpoint")
    static class FailingHelloEndpoint implements HelloEndpoint {

        @Override
        public HelloResponse sayHello(HelloRequest request) {
            throw new IllegalStateException("secret");
        }
    }
}
