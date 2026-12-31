package com.learnwebservices.services.errorhandling;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SoapHttpRequestFilterTest {

    private final SoapHttpRequestFilter filter = new SoapHttpRequestFilter(List.of("/services/first", "/services/second"));

    private final MockHttpServletResponse response = new MockHttpServletResponse();

    private final MockFilterChain chain = new MockFilterChain();

    @ParameterizedTest
    @ValueSource(strings = {"GET", "HEAD", "PUT", "DELETE", "OPTIONS", "PATCH"})
    void otherMethodThanPostIsNotAllowed(String method) throws Exception {
        filter.doFilter(new MockHttpServletRequest(method, "/services/first"), response, chain);

        assertRejected(405, "Method Not Allowed");
        assertThat(response.getHeader("Allow")).isEqualTo("POST");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"application/json", "application/xml", "application/soap+xml", "text/plain", "text/xmlx",
            "invalid", "text/xml; charset=unknown"})
    void otherContentTypeThanTextXmlIsNotSupported(String contentType) throws Exception {
        filter.doFilter(post("/services/first", contentType, 10), response, chain);

        assertRejected(415, "Unsupported Media Type");
    }

    @Test
    void tooLargeContent() throws Exception {
        filter.doFilter(post("/services/first", "text/xml", 4097), response, chain);

        assertRejected(413, "Content Too Large");
    }

    @ParameterizedTest
    @ValueSource(strings = {"text/xml", "text/xml;charset=UTF-8", "TEXT/XML; charset=\"utf-8\""})
    void textXmlPostCallsFilterChain(String contentType) throws Exception {
        assertPassed(post("/services/second", contentType, 4096));
    }

    @ParameterizedTest
    @ValueSource(strings = {"wsdl", "WSDL"})
    void wsdlCallsFilterChain(String query) throws Exception {
        var request = new MockHttpServletRequest("GET", "/services/first");
        request.setQueryString(query);

        assertPassed(request);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/", "/services", "/services/other", "/actuator/health"})
    void otherUrlCallsFilterChain(String url) throws Exception {
        assertPassed(new MockHttpServletRequest("GET", url));
    }

    private MockHttpServletRequest post(String url, String contentType, int length) {
        var request = new MockHttpServletRequest("POST", url);
        request.setContent(new byte[length]);
        if (contentType != null) {
            request.addHeader("Content-Type", contentType);
        }
        return request;
    }

    private void assertRejected(int status, String message) throws Exception {
        assertThat(chain.getRequest()).isNull();
        assertThat(response.getStatus()).isEqualTo(status);
        assertThat(response.getContentType()).startsWith("text/plain");
        assertThat(response.getContentAsString()).startsWith(message).contains("https://www.learnwebservices.com/");
    }

    private void assertPassed(MockHttpServletRequest request) throws Exception {
        filter.doFilter(request, response, chain);

        assertThat(chain.getRequest()).isSameAs(request);
        assertThat(response.getStatus()).isEqualTo(200);
    }
}
