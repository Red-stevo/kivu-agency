package com.guene.kivuagency.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guene.kivuagency.entity.DeliveryRequest;
import com.guene.kivuagency.entity.Payment;
import com.guene.kivuagency.enums.PaymentStatus;
import com.guene.kivuagency.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MpesaStkPushService {

    private final PaymentRepository paymentRepository;
    private final OkHttpClient httpClient = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${daraja.consumer-key}")
    private String consumerKey;

    @Value("${daraja.consumer-secret}")
    private String consumerSecret;

    @Value("${daraja.passkey}")
    private String passkey;

    @Value("${daraja.short-code}")
    private String shortCode;

    @Value("${daraja.callback-url}")
    private String callbackUrl;

    @Value("${daraja.oauth-url}")
    private String oauthUrl;

    @Value("${daraja.stk-push-url}")
    private String stkPushUrl;

    /**
     * Initiates an M‑Pesa STK Push and returns the Payment entity.
     */
    @Transactional
    public Payment initiateStkPush(DeliveryRequest deliveryRequest, String phoneNumber) {
        String cleanPhone = phoneNumber.replaceAll("[^0-9]", "");
        if (cleanPhone.startsWith("0")) {
            cleanPhone = "254" + cleanPhone.substring(1);
        } else if (cleanPhone.startsWith("+")) {
            cleanPhone = cleanPhone.substring(1);
        } else if (!cleanPhone.startsWith("254")) {
            cleanPhone = "254" + cleanPhone;
        }

        double amount = deliveryRequest.getCost();

        // Create a Payment record with PENDING status
        Payment payment = Payment.builder()
                .deliveryRequest(deliveryRequest)
                .amount(amount)
                .paymentMethod("MPESA")
                .status(PaymentStatus.PENDING)
                .build();
        payment = paymentRepository.save(payment);

        try {

            String token = getAccessToken();

            String timestamp = java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
                    .format(LocalDateTime.now());
            String password = Base64.getEncoder().encodeToString(
                    (shortCode + passkey + timestamp).getBytes());

            Map<String, Object> stkRequest = new HashMap<>();
            stkRequest.put("BusinessShortCode", shortCode);
            stkRequest.put("Password", password);
            stkRequest.put("Timestamp", timestamp);
            stkRequest.put("TransactionType", "CustomerPayBillOnline");
            stkRequest.put("Amount", (int) amount);
            stkRequest.put("PartyA", cleanPhone);
            stkRequest.put("PartyB", shortCode);
            stkRequest.put("PhoneNumber", cleanPhone);
            stkRequest.put("CallBackURL", callbackUrl);
            stkRequest.put("AccountReference", "Kivu-" + deliveryRequest.getId());
            stkRequest.put("TransactionDesc", "Delivery payment");

            String jsonBody = objectMapper.writeValueAsString(stkRequest);
            RequestBody body = RequestBody.create(jsonBody, MediaType.parse("application/json"));

            Request request = new Request.Builder()
                    .url(stkPushUrl)
                    .post(body)
                    .addHeader("Authorization", "Bearer " + token)
                    .addHeader("Content-Type", "application/json")
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                String responseBody = response.body() != null ? response.body().string() : "";
                log.info("STK Push response: {}", responseBody);

                Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);

                if (response.isSuccessful()) {
                    String checkoutRequestId = (String) responseMap.get("CheckoutRequestID");
                    if (checkoutRequestId != null) {
                        payment.setCheckoutRequestId(checkoutRequestId);
                        paymentRepository.save(payment);
                    } else {
                        log.error("No CheckoutRequestID in successful response");
                        throw new RuntimeException("STK Push failed: missing CheckoutRequestID");
                    }
                } else {

                    String errorMessage = responseMap.get("errorMessage") != null ?
                            responseMap.get("errorMessage").toString() : "Unknown error";
                    log.error("STK Push failed with code {}: {}", response.code(), errorMessage);
                    payment.setStatus(PaymentStatus.FAILED);
                    paymentRepository.save(payment);
                    throw new RuntimeException("STK Push failed: " + errorMessage);
                }
            }
        } catch (IOException e) {
            log.error("Network error during STK push", e);
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
            throw new RuntimeException("STK push network error", e);
        }
        return payment;
    }

    private String getAccessToken() throws IOException {
        String credentials = consumerKey + ":" + consumerSecret;
        String basicAuth = Base64.getEncoder().encodeToString(credentials.getBytes());

        Request request = new Request.Builder()
                .url(oauthUrl)
                .get()
                .addHeader("Authorization", "Basic " + basicAuth)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            String body = response.body() != null ? response.body().string() : "";
            Map<String, Object> result = objectMapper.readValue(body, Map.class);
            return (String) result.get("access_token");
        }
    }
}