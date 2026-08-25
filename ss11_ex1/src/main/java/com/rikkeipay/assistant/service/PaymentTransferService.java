package com.rikkeipay.assistant.service;

import com.rikkeipay.assistant.dto.TransferRequest;
import com.rikkeipay.assistant.dto.TransferResponse;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class PaymentTransferService {

    private static final Logger log = LoggerFactory.getLogger(PaymentTransferService.class);

    private final Tracer tracer;

    public PaymentTransferService(Tracer tracer) {
        this.tracer = tracer;
    }

    /**
     * Xử lý giao dịch chuyển khoản tài chính cốt lõi với OpenTelemetry Distributed Tracing.
     */
    public TransferResponse processTransfer(TransferRequest request) {
        long startTime = System.currentTimeMillis();
        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // 1. Khởi tạo Root Span cho giao dịch thanh toán
        Span rootSpan = tracer.spanBuilder("RikkeiPay.ProcessTransfer")
                .setAttribute("banking.transaction.id", transactionId)
                .setAttribute("banking.sender.account", request.getSenderAccountId())
                .setAttribute("banking.receiver.account", request.getReceiverAccountId())
                .setAttribute("banking.amount", request.getAmount().doubleValue())
                .setAttribute("banking.currency", request.getCurrency())
                .startSpan();

        try (Scope scope = rootSpan.makeCurrent()) {
            log.info("💳 [Transfer] Processing txnId: {} | From: {} -> To: {} | Amount: {} {}",
                    transactionId, request.getSenderAccountId(), request.getReceiverAccountId(),
                    request.getAmount(), request.getCurrency());

            // 2. Child Span: Kiểm tra tính hợp lệ của tài khoản & số dư
            validateAccount(request);

            // 3. Child Span: Kiểm tra rủi ro gian lận (AI Fraud Detection Screening)
            screenFraudRisk(request, transactionId);

            // 4. Child Span: Thực thi bút toán kế toán Core Banking (Debit / Credit)
            executeLedgerPosting(request, transactionId);

            rootSpan.setStatus(StatusCode.OK, "Transaction completed successfully");

            long duration = System.currentTimeMillis() - startTime;
            String traceId = rootSpan.getSpanContext().getTraceId();
            String spanId = rootSpan.getSpanContext().getSpanId();

            log.info("✅ [Transfer Success] txnId: {} in {}ms | TraceId: {} | SpanId: {}",
                    transactionId, duration, traceId, spanId);

            return new TransferResponse(
                    transactionId,
                    "SUCCESS",
                    "Chuyển tiền thành công qua RikkeiPay Fast Transfer",
                    traceId,
                    spanId,
                    request.getAmount(),
                    Instant.now(),
                    duration
            );
        } catch (Exception ex) {
            rootSpan.recordException(ex);
            rootSpan.setStatus(StatusCode.ERROR, ex.getMessage());
            log.error("❌ [Transfer Failed] txnId: {} | Error: {}", transactionId, ex.getMessage());
            throw ex;
        } finally {
            // Kết thúc Span -> Span được chuyển bất đồng bộ vào BatchSpanProcessor queue
            rootSpan.end();
        }
    }

    private void validateAccount(TransferRequest request) {
        Span span = tracer.spanBuilder("Ledger.ValidateAccount").startSpan();
        try (Scope scope = span.makeCurrent()) {
            span.setAttribute("account.sender", request.getSenderAccountId());
            // Mô phỏng kiểm tra tài khoản (1-2ms)
            Thread.sleep(2);
            span.setStatus(StatusCode.OK);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        } finally {
            span.end();
        }
    }

    private void screenFraudRisk(TransferRequest request, String transactionId) {
        Span span = tracer.spanBuilder("AI.FraudScreening").startSpan();
        try (Scope scope = span.makeCurrent()) {
            span.setAttribute("fraud.model", "rikkeipay-risk-v2");
            span.setAttribute("fraud.score", 0.02);
            span.setAttribute("fraud.decision", "APPROVED");
            // Mô phỏng phân tích AI siêu tốc (3-5ms)
            Thread.sleep(4);
            span.setStatus(StatusCode.OK);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        } finally {
            span.end();
        }
    }

    private void executeLedgerPosting(TransferRequest request, String transactionId) {
        Span span = tracer.spanBuilder("CoreBanking.LedgerPosting").startSpan();
        try (Scope scope = span.makeCurrent()) {
            span.setAttribute("ledger.debit.account", request.getSenderAccountId());
            span.setAttribute("ledger.credit.account", request.getReceiverAccountId());
            span.setAttribute("ledger.journal.status", "POSTED");
            // Mô phỏng ghi sổ cái ngân hàng (2-3ms)
            Thread.sleep(3);
            span.setStatus(StatusCode.OK);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        } finally {
            span.end();
        }
    }
}
