package com.learnwebservices.services.errorhandling;

import org.apache.cxf.binding.soap.SoapFault;
import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.message.Message;
import org.apache.cxf.phase.AbstractPhaseInterceptor;
import org.apache.cxf.phase.Phase;

/**
 * Rejects the requests without an operation, such as the ones with an empty SOAP Body, before the invocation of
 * the service, where CXF would log them at error level.
 */
public class MissingOperationInterceptor extends AbstractPhaseInterceptor<Message> {

    public MissingOperationInterceptor() {
        super(Phase.PRE_INVOKE);
    }

    @Override
    public void handleMessage(Message message) {
        if (message.getExchange().getBindingOperationInfo() == null) {
            throw new SoapFault("Missing operation", Fault.FAULT_CODE_CLIENT);
        }
    }
}
