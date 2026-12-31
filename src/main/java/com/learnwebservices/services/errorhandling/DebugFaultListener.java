package com.learnwebservices.services.errorhandling;

import lombok.extern.slf4j.Slf4j;
import org.apache.cxf.logging.FaultListener;
import org.apache.cxf.message.Message;

/**
 * Logs the faults at debug level, instead of the default logging of CXF, which uses warn level.
 */
@Slf4j
public class DebugFaultListener implements FaultListener {

    @Override
    public boolean faultOccurred(Exception exception, String description, Message message) {
        log.debug("Fault in service {}", description, exception);
        return false;
    }
}
