package com.rikkeipay.assistant;

import com.rikkeipay.assistant.dto.TransferRequest;
import com.rikkeipay.assistant.dto.TransferResponse;
import com.rikkeipay.assistant.service.PaymentTransferService;
import io.opentelemetry.api.trace.Tracer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

@SpringBootTest
class RikkeiPayAssistantApplicationTests {

    @Autowired
    private PaymentTransferService paymentTransferService;

    @Autowired
    private Tracer tracer;

    @Test
    @DisplayName("Kiểm tra khởi tạo Spring Context và Tracer Bean thành công")
    void contextLoads() {
        Assertions.assertNotNull(tracer, "Tracer Bean không được null");
        Assertions.assertNotNull(paymentTransferService, "PaymentTransferService Bean không được null");
    }

    @Test
    @DisplayName("Kiểm tra xử lý giao dịch chuyển tiền RikkeiPay có sinh TraceId và SpanId")
    void testProcessTransferTracing() {
        TransferRequest request = new TransferRequest(
                "ACC-1001",
                "ACC-2002",
                BigDecimal.valueOf(250000),
                "VND",
                "Test RikkeiPay Non-blocking Tracing",
                "IDEMP-TEST-001"
        );

        TransferResponse response = paymentTransferService.processTransfer(request);

        Assertions.assertNotNull(response);
        Assertions.assertEquals("SUCCESS", response.getStatus());
        Assertions.assertNotNull(response.getTraceId(), "TraceId phải được khởi tạo");
        Assertions.assertNotNull(response.getSpanId(), "SpanId phải được khởi tạo");
        Assertions.assertTrue(response.getExecutionTimeMs() < 500, "Thời gian thực thi phải cực nhanh (non-blocking)");
    }
}
