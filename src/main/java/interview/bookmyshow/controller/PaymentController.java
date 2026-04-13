package interview.bookmyshow.controller;

import interview.bookmyshow.models.payment.PaymentRequest;
import interview.bookmyshow.models.payment.PaymentResponse;
import interview.bookmyshow.service.payment.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping("/{bookingId}")
    public ResponseEntity<PaymentResponse> processPayment(@PathVariable Long bookingId, 
                                                          @Valid @RequestBody PaymentRequest request) {
        interview.bookmyshow.entity.Payment payment = service.processPayment(bookingId, request);
        PaymentResponse response = toResponse(payment);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<PaymentResponse> getPaymentByBookingId(@PathVariable Long bookingId) {
        var payment = service.getPaymentByBookingId(bookingId);
        if (payment.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        PaymentResponse response = toResponse(payment.get());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<PaymentResponse> refundPayment(@PathVariable Long paymentId) {
        interview.bookmyshow.entity.Payment payment = service.refundPayment(paymentId);
        PaymentResponse response = toResponse(payment);
        return ResponseEntity.ok(response);
    }

    private PaymentResponse toResponse(interview.bookmyshow.entity.Payment payment) {
        return new PaymentResponse(
            payment.getId(),
            payment.getBookingId(),
            payment.getAmount(),
            payment.getMethod(),
            payment.getStatus(),
            payment.getTransactionId()
        );
    }
}
