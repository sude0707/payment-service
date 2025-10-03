package com.venhancer.payment_service.service;

import com.venhancer.payment_service.config.SipayProperties;
import com.venhancer.payment_service.dto.TokenRequest;
import com.venhancer.payment_service.dto.TokenResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@RequiredArgsConstructor
public class TokenService {

    private final SipayProperties sipayProperties;
    private final CacheManager cacheManager;
    private final RestClient restClient = RestClient.builder()
            .requestInterceptor((request, body, execution) -> {
                System.out.println(">>> URI: " + request.getURI());
                System.out.println(">>> Method: " + request.getMethod());
                System.out.println(">>> Headers: " + request.getHeaders());
                System.out.println(">>> Body: " + new String(body));
                return execution.execute(request, body);
            })
            .build();

    public String getToken(){
        TokenRequest tokenRequest = new TokenRequest(
                sipayProperties.appKey(),
                sipayProperties.appSecret()
        );

        TokenResponse tokenResponse = restClient.post()
                .uri(sipayProperties.tokenUrl())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(tokenRequest)
                .retrieve()
                .toEntity(TokenResponse.class)
                .getBody();

        assert tokenResponse != null;
        String token = tokenResponse.data().token();

        // cache’e dümdüz koy
        Cache cache = cacheManager.getCache("sipayToken");
        if (cache != null) {
            cache.put("SIPAY_TOKEN", token);
        }

        return token;
    }

    public String getCachedToken() {
        Cache cache = cacheManager.getCache("sipayToken");
        return cache != null ? cache.get("SIPAY_TOKEN", String.class) : null;
    }
}
