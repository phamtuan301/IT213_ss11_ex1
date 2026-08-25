package com.rikkeipay.assistant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class RikkeiPayAssistantApplication {

    private static final Logger log = LoggerFactory.getLogger(RikkeiPayAssistantApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(RikkeiPayAssistantApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.info("=========================================================================================");
        log.info("🚀 [RikkeiPay Assistant] Microservice started successfully!");
        log.info("📊 OpenTelemetry Distributed Tracing & Langfuse Infrastructure configured.");
        log.info("🛡️ Non-Blocking Asynchronous Batch Span Processor active with Drop-on-Full strategy.");
        log.info("🔗 Langfuse OTLP Endpoint: http://localhost:3000/api/public/otel/v1/traces");
        log.info("=========================================================================================");
    }
}
