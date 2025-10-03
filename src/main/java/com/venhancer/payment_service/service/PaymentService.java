package com.venhancer.payment_service.service;

import com.venhancer.payment_service.config.SipayProperties;
import com.venhancer.payment_service.dto.PaymentRequest;
import com.venhancer.payment_service.utils.HashGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final SipayProperties sipayProperties;
    private final TokenService tokenService;
    private final RestClient restClient = RestClient.builder()
            .requestInterceptor((request, body, execution) -> {
                System.out.println(">>> URI: " + request.getURI());
                System.out.println(">>> Method: " + request.getMethod());
                System.out.println(">>> Headers: " + request.getHeaders());
                System.out.println(">>> Body: " + new String(body));
                return execution.execute(request, body);
            })
            .build();

    public String makePayment(PaymentRequest request){
        String token = java.util.Objects.requireNonNullElseGet(tokenService.getCachedToken(), tokenService::getToken);

        String invoiceId = UUID.randomUUID().toString();
        String currency = "TRY";
        String total = "1.00";
        String installment = "1";

        String itemsJson = """
                [{"name":"Test Product","price":1.00,"quantity":1,"description":"Some Description"}]
                """.trim();

        String hashKey = HashGenerator.generateHashKey(
                total,
                installment,
                currency,
                sipayProperties.merchantKey(),
                invoiceId,
                sipayProperties.appSecret()
        );

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("merchant_key", sipayProperties.merchantKey());

        form.add("cc_holder_name", request.ccHolderName());
        form.add("cc_no", sipayProperties.testCcNumber());
        form.add("expiry_month",   sipayProperties.testExpiryMonth());
        form.add("expiry_year",    sipayProperties.testExpiryYear());
        form.add("cvv",            sipayProperties.testCvv());

        form.add("name",    request.name());
        form.add("surname", request.surname());

        form.add("currency_code",        currency);
        form.add("installments_number",  installment);
        form.add("invoice_description",  "POSTMAN - INVOICE TEST DESCRIPTION");
        form.add("invoice_id",           invoiceId);
        form.add("total",                total);
        form.add("items",                itemsJson);
        form.add("return_url",           "https://unemulsified-uncollapsible-talon.ngrok-free.dev/api/payment/success");
        form.add("cancel_url",           "https://unemulsified-uncollapsible-talon.ngrok-free.dev/api/payment/reject");
        form.add("hash_key",             hashKey);

        return restClient.post()
                .uri(sipayProperties.paymentUrl())
                .headers(h -> h.setBearerAuth(token))
                .contentType(org.springframework.http.MediaType.APPLICATION_FORM_URLENCODED)
                .accept(org.springframework.http.MediaType.TEXT_HTML)
                .body(form)
                .retrieve()
                .body(String.class);
    }
}
