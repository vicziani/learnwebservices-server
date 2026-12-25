package com.learnwebservices.services;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class GetHandlerFilterTest {

    private final GetHandlerFilter filter = new GetHandlerFilter();

    @Test
    void getOnServiceUrlReturnsMethodNotAllowed() throws Exception {
        var request = new MockHttpServletRequest("GET", "/services/hello");
        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals(405, response.getStatus());
        assertEquals("text/plain", response.getContentType());
        assertEquals("Method Not Allowed, please use http POST method instead of GET", response.getContentAsString());
        assertNull(chain.getRequest());
    }

    @Test
    void postOnServiceUrlCallsFilterChain() throws Exception {
        var request = new MockHttpServletRequest("POST", "/services/hello");
        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals(request, chain.getRequest());
        assertEquals(response, chain.getResponse());
        assertEquals(200, response.getStatus());
    }

}
