package com.venhancer.payment_service.service;

import com.venhancer.payment_service.config.SipayProperties;
import com.venhancer.payment_service.dto.PaymentRequest;
import com.venhancer.payment_service.entity.AppUser;
import com.venhancer.payment_service.entity.Transaction;
import com.venhancer.payment_service.entity.TxStatus;
import com.venhancer.payment_service.repository.AppUserRepository;
import com.venhancer.payment_service.repository.TransactionRepository;
import com.venhancer.payment_service.utils.HashGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final SipayProperties sipayProperties;
    private final TokenService tokenService;
    private final TransactionRepository transactionRepository;
    private final AppUserRepository appUserRepository;

    private final RestClient restClient = RestClient.builder()
            .requestInterceptor((request, body, execution) -> {
                System.out.println(">>> URI: " + request.getURI());
                System.out.println(">>> Method: " + request.getMethod());
                System.out.println(">>> Headers: " + request.getHeaders());
                System.out.println(">>> Body: " + new String(body));
                return execution.execute(request, body);
            })
            .build();

    /**
     * Mevcut akış: invoiceId’yi içeride üretir, kullanıcıyı SecurityContext’ten alır.
     * (Sende zaten vardı — hiç dokunmadım)
     */
    public String makePayment(PaymentRequest request) {

        String token = Objects.requireNonNullElseGet(
                tokenService.getCachedToken(), tokenService::getToken);

        String invoiceId = UUID.randomUUID().toString();

        // Authenticated user al
        AppUser user = getAuthenticatedUser();

        String currency = "TRY";
        String totalStr = "1.00";
        BigDecimal total = new BigDecimal(totalStr);

        Transaction tx = Transaction.builder()
                .user(user)
                .invoiceId(invoiceId)
                .total(total)
                .currencyCode(currency)
                .status(TxStatus.PENDING)
                .build();
        transactionRepository.save(tx);

        System.out.println(">>> Transaction created for user_id=" + user.getId() +
                " invoice_id=" + invoiceId);

        String installment = "1";
        String itemsJson = """
                [{"name":"Test Product","price":1.00,"quantity":1,"description":"Some Description"}]
                """.trim();

        String hashKey = HashGenerator.generateHashKey(
                totalStr, installment, currency,
                sipayProperties.merchantKey(),
                invoiceId, sipayProperties.appSecret()
        );

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("merchant_key", sipayProperties.merchantKey());
        form.add("cc_holder_name", request.ccHolderName());
        // Test ortamında kart bilgilerini properties'ten yolluyoruz (PCI sebebiyle)
        form.add("cc_no", sipayProperties.testCcNumber());
        form.add("expiry_month", sipayProperties.testExpiryMonth());
        form.add("expiry_year", sipayProperties.testExpiryYear());
        form.add("cvv", sipayProperties.testCvv());
        form.add("name", request.name());
        form.add("surname", request.surname());
        form.add("currency_code", currency);
        form.add("installments_number", installment);
        form.add("invoice_description", "POSTMAN - INVOICE TEST DESCRIPTION");
        form.add("invoice_id", invoiceId);
        form.add("total", totalStr);
        form.add("items", itemsJson);
        form.add("return_url", "https://unemulsified-uncollapsible-talon.ngrok-free.dev/api/payment/success");
        form.add("cancel_url", "https://unemulsified-uncollapsible-talon.ngrok-free.dev/api/payment/reject");
        form.add("hash_key", hashKey);

        String html = restClient.post()
                .uri(sipayProperties.paymentUrl())
                .headers(h -> h.setBearerAuth(token))
                .contentType(org.springframework.http.MediaType.APPLICATION_FORM_URLENCODED)
                .accept(org.springframework.http.MediaType.TEXT_HTML)
                .body(form)
                .retrieve()
                .body(String.class);

        return html;
    }

    /**
     * YENİ overload: Controller’dan gelen AppUser ve invoiceId’i kullanır.
     * Sipay’e çağrı ve Transaction kaydı aynı; sadece invoiceId dışarıdan gelir
     * ve kullanıcıyı parametreden alır (SecurityContext fallback’li).
     */
    public String makePayment(AppUser me, String invoiceId, PaymentRequest request) {

        String token = Objects.requireNonNullElseGet(
                tokenService.getCachedToken(), tokenService::getToken);

        // kullanıcı: parametre varsa onu kullan, yoksa SecurityContext’ten bul
        AppUser user = (me != null) ? me : getAuthenticatedUser();

        // invoiceId: parametre boşsa üret
        if (invoiceId == null || invoiceId.isBlank()) {
            invoiceId = UUID.randomUUID().toString();
        }

        String currency = "TRY";
        String totalStr = "1.00";
        BigDecimal total = new BigDecimal(totalStr);

        Transaction tx = Transaction.builder()
                .user(user)
                .invoiceId(invoiceId)
                .total(total)
                .currencyCode(currency)
                .status(TxStatus.PENDING)
                .build();
        transactionRepository.save(tx);

        System.out.println(">>> Transaction created for user_id=" + user.getId() +
                " invoice_id=" + invoiceId + " (controller overload)");

        String installment = "1";
        String itemsJson = """
                [{"name":"Test Product","price":1.00,"quantity":1,"description":"Some Description"}]
                """.trim();

        String hashKey = HashGenerator.generateHashKey(
                totalStr, installment, currency,
                sipayProperties.merchantKey(),
                invoiceId, sipayProperties.appSecret()
        );

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("merchant_key", sipayProperties.merchantKey());
        form.add("cc_holder_name", request.ccHolderName());
        // Test kartları yine properties’ten
        form.add("cc_no", sipayProperties.testCcNumber());
        form.add("expiry_month", sipayProperties.testExpiryMonth());
        form.add("expiry_year", sipayProperties.testExpiryYear());
        form.add("cvv", sipayProperties.testCvv());
        form.add("name", request.name());
        form.add("surname", request.surname());
        form.add("currency_code", currency);
        form.add("installments_number", "1");
        form.add("invoice_description", "POSTMAN - INVOICE TEST DESCRIPTION");
        form.add("invoice_id", invoiceId);
        form.add("total", totalStr);
        form.add("items", itemsJson);
        form.add("return_url", "https://unemulsified-uncollapsible-talon.ngrok-free.dev/api/payment/success");
        form.add("cancel_url", "https://unemulsified-uncollapsible-talon.ngrok-free.dev/api/payment/reject");
        form.add("hash_key", hashKey);

        String html = restClient.post()
                .uri(sipayProperties.paymentUrl())
                .headers(h -> h.setBearerAuth(token))
                .contentType(org.springframework.http.MediaType.APPLICATION_FORM_URLENCODED)
                .accept(org.springframework.http.MediaType.TEXT_HTML)
                .body(form)
                .retrieve()
                .body(String.class);

        return html;
    }

    // --- helper ---
    private AppUser getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new IllegalStateException("User not authenticated");
        }
        String phone = auth.getName();
        return appUserRepository.findByPhoneNumber(phone)
                .orElseThrow(() -> new IllegalStateException("User not found for phone: " + phone));
    }
}
