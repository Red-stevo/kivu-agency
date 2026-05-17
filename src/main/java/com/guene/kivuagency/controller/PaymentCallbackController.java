package com.guene.kivuagency.controller;

import com.guene.kivuagency.entity.DeliveryRequest;
import com.guene.kivuagency.entity.Payment;
import com.guene.kivuagency.enums.DeliveryRequestStatus;
import com.guene.kivuagency.enums.PaymentStatus;
import com.guene.kivuagency.repository.DeliveryRequestRepository;
import com.guene.kivuagency.repository.PaymentRepository;
import com.guene.kivuagency.service.TransporterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentCallbackController {

    private final PaymentRepository paymentRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final TransporterService transporterService;

    @PostMapping("/callback")
    public void handleMpesaCallback(@RequestBody Map<String, Object> payload) {
        log.info("M-Pesa callback received: {}", payload);

        Map<String, Object> stkCallback = (Map<String, Object>) payload.get("Body");
        if (stkCallback != null) {
            stkCallback = (Map<String, Object>) stkCallback.get("stkCallback");
        }
        if (stkCallback == null) {
            log.error("Invalid callback payload");
            return;
        }

        String checkoutRequestId = (String) stkCallback.get("CheckoutRequestID");
        String resultCode = stkCallback.get("ResultCode").toString();

        Payment payment = paymentRepository.findByCheckoutRequestId(checkoutRequestId).orElse(null);
        if (payment == null) {
            log.warn("Unknown payment for CheckoutRequestID: {}", checkoutRequestId);
            return;
        }

        if ("0".equals(resultCode)) {
            Map<String, Object> callbackMetadata = (Map<String, Object>) stkCallback.get("CallbackMetadata");
            if (callbackMetadata != null) {
                var items = (java.util.List<Map<String, Object>>) callbackMetadata.get("Item");
                for (Map<String, Object> item : items) {
                    if ("MpesaReceiptNumber".equals(item.get("Name"))) {
                        payment.setMpesaReceiptNumber((String) item.get("Value"));
                    }
                }
            }


            payment.setStatus(PaymentStatus.SUCCESS);

            DeliveryRequest delivery = payment.getDeliveryRequest();
            delivery.setStatus(DeliveryRequestStatus.PAID);
            deliveryRequestRepository.save(delivery);

            transporterService.assignDelivery(delivery);


            try {
                String phone = delivery.getUser().getPhoneNumber();
                String message = "Payment received. Your delivery request is being processed.\n" +
                        " Tracking: " + delivery.getTrackingCode();

                // notify user

            } catch (Exception e) {
                log.error("Failed to send SMS after payment", e);
            }

        } else {

            payment.setStatus(PaymentStatus.FAILED);
            String resultDesc = (String) stkCallback.get("ResultDesc");
            log.warn("STK Push failed: {}", resultDesc);

            // notify user
        }
        paymentRepository.save(payment);
    }
}