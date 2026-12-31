package com.learnwebservices.services.errorhandling;

import org.apache.cxf.binding.soap.SoapFault;
import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.message.FaultMode;
import org.apache.cxf.message.Message;
import org.apache.cxf.phase.AbstractPhaseInterceptor;
import org.apache.cxf.phase.Phase;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLStreamException;

/**
 * Replaces the fault created by CXF with one that has the fault code required by SOAP 1.1,
 * and an explanation that does not reveal any internal detail.
 */
public class SoapFaultInterceptor extends AbstractPhaseInterceptor<Message> {

    public SoapFaultInterceptor() {
        super(Phase.SETUP);
    }

    @Override
    public void handleMessage(Message message) {
        if (message.getContent(Exception.class) instanceof Fault fault) {
            message.setContent(Exception.class, convert(fault, message));
        }
    }

    private SoapFault convert(Fault fault, Message message) {
        if (thrownByService(message)) {
            return isClientFault(fault) ? clientFaultOfService(fault) : serverFault();
        }
        return switch (fault.getFaultCode().getLocalPart()) {
            case "VersionMismatch" -> soapFault(fault.getFaultCode(),
                    "The request is not a SOAP 1.1 message, the namespace of the Envelope must be http://schemas.xmlsoap.org/soap/envelope/.");
            case "MustUnderstand" -> soapFault(fault.getFaultCode(),
                    "The request has a SOAP header with mustUnderstand attribute that the service does not understand.");
            default -> requestFault(fault, message);
        };
    }

    private SoapFault requestFault(Fault fault, Message message) {
        if (causedByXml(fault)) {
            return clientFault("The request is not a well-formed XML document.");
        }
        if ("INVALID_ENVELOPE".equals(fault.getCode())) {
            return clientFault("The root element of the request must be a SOAP Envelope.");
        }
        if ("SOAP_ACTION_MISMATCH".equals(fault.getCode())) {
            return clientFault("The SOAPAction header does not match the operation, omit the header or set it to an empty string.");
        }
        if (message.getExchange().getBindingOperationInfo() == null) {
            return clientFault("The SOAP Body does not contain a known operation, check the name and the namespace of the element in the WSDL.");
        }
        if (isClientFault(fault)) {
            return clientFault("The content of the SOAP Body does not match the WSDL, check the names and the namespaces of the elements.");
        }
        return serverFault();
    }

    private boolean thrownByService(Message message) {
        var inMessage = message.getExchange().getInMessage();
        return inMessage != null && inMessage.get(FaultMode.class) != null;
    }

    private boolean isClientFault(Fault fault) {
        // CXF has its own client code, and the SOAP 1.1 one has the same local name
        return Fault.FAULT_CODE_CLIENT.getLocalPart().equals(fault.getFaultCode().getLocalPart());
    }

    private boolean causedByXml(Throwable throwable) {
        for (var t = throwable; t != null; t = t.getCause()) {
            if (t instanceof XMLStreamException) {
                return true;
            }
        }
        return false;
    }

    private SoapFault clientFaultOfService(Fault fault) {
        var result = clientFault(fault.getMessage());
        result.setDetail(fault.getDetail());
        return result;
    }

    private SoapFault clientFault(String message) {
        return soapFault(Fault.FAULT_CODE_CLIENT, message);
    }

    private SoapFault serverFault() {
        return soapFault(Fault.FAULT_CODE_SERVER, "Unexpected error on the server, the request could not be processed.");
    }

    private SoapFault soapFault(QName code, String message) {
        return new SoapFault(ErrorMessages.withHelp(message), code);
    }
}
