package com.learnwebservices.services.hello;

import lombok.extern.slf4j.Slf4j;
import org.apache.cxf.binding.soap.SoapFault;
import org.apache.cxf.interceptor.Fault;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import jakarta.jws.WebService;
import jakarta.xml.ws.WebServiceContext;
import jakarta.xml.ws.handler.MessageContext;
import java.util.List;
import java.util.Map;

@Service
@WebService(targetNamespace = "http://learnwebservices.com/services/hello",
        serviceName = "HelloEndpointService", portName = "HelloEndpointPort")
@Slf4j
public class SimpleHelloEndpoint implements HelloEndpoint {

    @Resource
    private WebServiceContext context;

    public HelloResponse sayHello(HelloRequest request) {
        if (request == null || request.getName() == null) {
            throw new SoapFault("The Name element is missing from the HelloRequest, check its name and namespace in the WSDL.",
                    Fault.FAULT_CODE_CLIENT);
        }
        log.debug("HelloRequest from '{}' with name '{}'", getUserAgent(), shorten(request.getName()));
        return new HelloResponse(String.format("Hello %s!", request.getName()));
    }

    private String getUserAgent() {
        if ((context != null) && (context.getMessageContext() != null) &&
                (context.getMessageContext().get(MessageContext.HTTP_REQUEST_HEADERS) != null)) {
            return ((Map<String, List<String>>)context.getMessageContext().get(MessageContext.HTTP_REQUEST_HEADERS))
                    .entrySet().stream().filter(e -> e.getKey().equalsIgnoreCase("user-agent"))
                    .flatMap(e -> e.getValue().stream()).findFirst().orElse(null);
        }
        else {
            return null;
        }
    }

    public static String shorten(String input) {
        if (input == null) {
            return "null";
        }
        int length = input.length();
        if (length <= 20) {
            return input;
        }
        return input.substring(0, 20) + "...(" + length + ")";
    }

}
