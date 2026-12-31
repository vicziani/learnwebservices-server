package com.learnwebservices.services.hello;

import org.junit.jupiter.api.Test;

import org.apache.cxf.binding.soap.SoapFault;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HelloEndpointTest {

    @Test
    void sayHello() {
        var helloEndpoint = new SimpleHelloEndpoint();
        var response = helloEndpoint.sayHello(new HelloRequest("John Doe"));
        assertEquals("Hello John Doe!", response.getMessage());
    }

    @Test
    void sayHelloWithoutName() {
        var helloEndpoint = new SimpleHelloEndpoint();
        var request = new HelloRequest();
        assertThrows(SoapFault.class, () -> helloEndpoint.sayHello(request));
        assertThrows(SoapFault.class, () -> helloEndpoint.sayHello(null));
    }

}
