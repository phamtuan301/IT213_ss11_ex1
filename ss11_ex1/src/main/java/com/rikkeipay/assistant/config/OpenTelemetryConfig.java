package com.rikkeipay.assistant.config;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
import io.opentelemetry.semconv.ResourceAttributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Cấu hình OpenTelemetry Batch Span Processor bất đồng bộ với cơ chế phòng thủ (Drop Spans khi đầy hàng đợi).
 * Đảm bảo luồng xử lý giao dịch tài chính cốt lõi (Banking Core Thread) luôn ở trạng thái Non-Blocking.
 */
@Configuration
public class OpenTelemetryConfig {

    private static final Logger log = LoggerFactory.getLogger(OpenTelemetryConfig.class);

    @Value("${opentelemetry.tracing.exporter.endpoint:http://localhost:3000/api/public/otel/v1/traces}")
    private String otelEndpoint;

    @Value("${opentelemetry.tracing.exporter.authorization-header:Basic cGstbGYtcmlra2VpcGF5LW1hc3Rlci0wMDE6c2stbGYtcmlra2VpcGF5LW1hc3Rlci1zZWNyZXQtOTk5}")
    private String authorizationHeader;

    @Value("${opentelemetry.tracing.batch-processor.max-queue-size:2048}")
    private int maxQueueSize;

    @Value("${opentelemetry.tracing.batch-processor.schedule-delay:5000ms}")
    private Duration scheduleDelay;

    @Value("${opentelemetry.tracing.batch-processor.max-export-batch-size:512}")
    private int maxExportBatchSize;

    @Value("${opentelemetry.tracing.batch-processor.export-timeout:30000ms}")
    private Duration exportTimeout;

    @Value("${spring.application.name:rikkeipay-assistant-service}")
    private String serviceName;

    @Bean
    public OtlpHttpSpanExporter otlpHttpSpanExporter() {
        log.info("🔧 [OTel Config] Initializing OtlpHttpSpanExporter...");
        log.info("📍 Ingestion Endpoint: {}", otelEndpoint);
        log.info("🔑 Authorization: Basic <base64(publicKey:secretKey)> configured");
        log.info("⏱️ Export Timeout: {} ms", exportTimeout.toMillis());

        return OtlpHttpSpanExporter.builder()
                .setEndpoint(otelEndpoint)
                .addHeader("Authorization", authorizationHeader)
                .setTimeout(exportTimeout)
                .build();
    }

    @Bean
    public BatchSpanProcessor batchSpanProcessor(OtlpHttpSpanExporter exporter) {
        log.info("🛡️ [OTel Config] Configuring Asynchronous Non-Blocking BatchSpanProcessor:");
        log.info("   ├─ max-queue-size: {} spans (Bounded Memory Buffer)", maxQueueSize);
        log.info("   ├─ schedule-delay: {} ms (Batch Interval)", scheduleDelay.toMillis());
        log.info("   ├─ max-export-batch-size: {} spans (HTTP Payload Size)", maxExportBatchSize);
        log.info("   ├─ export-timeout: {} ms (Network Timeout)", exportTimeout.toMillis());
        log.info("   └─ Overflow Strategy: DROP_OLDEST / DROP_NEW (Non-blocking queue.offer, Never block Worker Thread)");

        return BatchSpanProcessor.builder(exporter)
                .setMaxQueueSize(maxQueueSize)
                .setScheduleDelay(scheduleDelay)
                .setMaxExportBatchSize(maxExportBatchSize)
                .setExporterTimeout(exportTimeout)
                .build();
    }

    @Bean
    public SdkTracerProvider sdkTracerProvider(BatchSpanProcessor batchSpanProcessor) {
        Resource serviceResource = Resource.getDefault().toBuilder()
                .put(ResourceAttributes.SERVICE_NAME, serviceName)
                .put(ResourceAttributes.SERVICE_VERSION, "1.0.0")
                .put(ResourceAttributes.DEPLOYMENT_ENVIRONMENT, "production")
                .put("banking.system", "RikkeiPay Assistant")
                .put("cloud.region", "ap-southeast-1")
                .build();

        return SdkTracerProvider.builder()
                .addSpanProcessor(batchSpanProcessor)
                .setResource(serviceResource)
                .build();
    }

    @Bean
    @ConditionalOnMissingBean
    public OpenTelemetry openTelemetry(SdkTracerProvider sdkTracerProvider) {
        OpenTelemetrySdk sdk = OpenTelemetrySdk.builder()
                .setTracerProvider(sdkTracerProvider)
                .build();

        // Đăng ký shutdown hook để flush telemetry sạch sẽ khi service dừng
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("🛑 [OpenTelemetry] Flushing and shutting down SdkTracerProvider...");
            sdkTracerProvider.shutdown();
        }));

        return sdk;
    }

    @Bean
    public Tracer customTracer(OpenTelemetry openTelemetry) {
        return openTelemetry.getTracer("com.rikkeipay.assistant", "1.0.0");
    }
}
