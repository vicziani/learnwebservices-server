package com.learnwebservices.services.errorhandling;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collection;

/**
 * Rejects the requests that can not be SOAP 1.1 messages at HTTP level, before they reach the SOAP engine.
 */
@Slf4j
@RequiredArgsConstructor
public class SoapHttpRequestFilter implements Filter {

    static final int MAX_CONTENT_LENGTH = 4096;

    private final Collection<String> serviceUrls;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        var httpRequest = (HttpServletRequest) request;
        var httpResponse = (HttpServletResponse) response;

        if (!serviceUrls.contains(httpRequest.getRequestURI()) || isWsdlRequest(httpRequest)) {
            chain.doFilter(request, response);
        }
        else if (!"POST".equals(httpRequest.getMethod())) {
            httpResponse.setHeader(HttpHeaders.ALLOW, "POST");
            reject(httpResponse, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                    "Method Not Allowed, please use the HTTP POST method.");
        }
        else if (!isTextXml(httpRequest.getContentType())) {
            reject(httpResponse, HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE,
                    "Unsupported Media Type, please set the Content-Type header to text/xml, as SOAP 1.1 requires.");
        }
        else if (httpRequest.getContentLengthLong() > MAX_CONTENT_LENGTH) {
            reject(httpResponse, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                    "Content Too Large, the maximum size of the request is 4 KB.");
        }
        else {
            chain.doFilter(request, response);
        }
    }

    private boolean isWsdlRequest(HttpServletRequest request) {
        return "GET".equals(request.getMethod())
                && request.getQueryString() != null
                && request.getQueryString().toLowerCase().contains("wsdl");
    }

    private boolean isTextXml(String contentType) {
        if (contentType == null) {
            return false;
        }
        try {
            return MediaType.TEXT_XML.equalsTypeAndSubtype(MediaType.parseMediaType(contentType));
        }
        catch (IllegalArgumentException _) { // Malformed content type or unknown charset
            return false;
        }
    }

    private void reject(HttpServletResponse response, int status, String message) throws IOException {
        log.debug("Request rejected with status {}: {}", status, message);
        response.setStatus(status);
        response.setContentType(MediaType.TEXT_PLAIN_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(ErrorMessages.withHelp(message));
    }
}
