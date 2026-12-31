package com.learnwebservices;

import com.learnwebservices.services.CorsProperties;
import com.learnwebservices.services.errorhandling.DebugFaultListener;
import com.learnwebservices.services.errorhandling.MissingOperationInterceptor;
import com.learnwebservices.services.errorhandling.SoapFaultInterceptor;
import com.learnwebservices.services.errorhandling.SoapHttpRequestFilter;
import com.learnwebservices.services.hello.HelloEndpoint;
import lombok.RequiredArgsConstructor;
import org.apache.cxf.Bus;
import org.apache.cxf.ext.logging.LoggingFeature;
import org.apache.cxf.jaxws.EndpointImpl;
import org.apache.cxf.logging.FaultListener;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import jakarta.servlet.Filter;
import jakarta.xml.ws.Endpoint;
import org.springframework.web.filter.ForwardedHeaderFilter;

import java.util.List;

@SpringBootApplication
@EnableConfigurationProperties(CorsProperties.class)
@RequiredArgsConstructor
public class LearnWebservicesApp {

    private static final String CXF_PATH = "/services";

    private static final String HELLO_PATH = "/hello";

    /** Paths of all published services, the HTTP level error handling is applied to these. */
    private static final List<String> SERVICE_PATHS = List.of(HELLO_PATH);

    public static void main(String[] args) {
        SpringApplication.run(LearnWebservicesApp.class, args);
    }

    private final Bus bus;

    @Bean
    public ApplicationListener<ApplicationStartedEvent> initBus() {
        return this::setupBus;
    }

    public void setupBus(ApplicationStartedEvent event) {
        LoggingFeature loggingFeature = new LoggingFeature();
        loggingFeature.setPrettyLogging(true);
        bus.setFeatures(List.of(loggingFeature));
    }

    @Bean
    public Endpoint endpoint(HelloEndpoint helloEndpoint) {
        return publish(HELLO_PATH, helloEndpoint);
    }

    private Endpoint publish(String path, Object implementor) {
        EndpointImpl endpoint = new EndpointImpl(bus, implementor);
        endpoint.getInInterceptors().add(new MissingOperationInterceptor());
        endpoint.getOutFaultInterceptors().add(new SoapFaultInterceptor());
        endpoint.getProperties().put(FaultListener.class.getName(), new DebugFaultListener());
        endpoint.publish(path);
        return endpoint;
    }

    // Must run after the CorsFilter, because that answers the preflight requests
    @Bean
    public FilterRegistrationBean<SoapHttpRequestFilter> soapHttpRequestFilter() {
        return filter(new SoapHttpRequestFilter(SERVICE_PATHS.stream().map(path -> CXF_PATH + path).toList()), 2);
    }

    @Bean
    public FilterRegistrationBean<ForwardedHeaderFilter> forwardedHeaderFilter() {
        return filter(new ForwardedHeaderFilter(), 0);
    }

    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilter(CorsProperties corsProperties) {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(corsProperties.getAllowedOrigins());
        config.setAllowedMethods(List.of("GET", "POST"));
        config.setAllowedHeaders(List.of("Content-Type", "SOAPAction"));
        source.registerCorsConfiguration("/hello/**", config);
        return filter(new CorsFilter(source), 1);
    }

    private <T extends Filter> FilterRegistrationBean<T> filter(T filter, int order) {
        FilterRegistrationBean<T> registration = new FilterRegistrationBean<>(filter);
        registration.setOrder(order);
        return registration;
    }

}
