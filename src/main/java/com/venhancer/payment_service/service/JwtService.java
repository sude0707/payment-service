package com.venhancer.payment_service.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {

    private final Algorithm algorithm;
    private final long accessExpMin;
    private final long refreshExpDays;

    public JwtService(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.access-exp-min:30}") long accessExpMin,
            @Value("${security.jwt.refresh-exp-days:7}") long refreshExpDays) {
        this.algorithm = Algorithm.HMAC256(secret);
        this.accessExpMin = accessExpMin;
        this.refreshExpDays = refreshExpDays;
    }

    public String generateAccessToken(String subject, Map<String,Object> claims) {
        Instant now = Instant.now();
        return JWT.create()
                .withSubject(subject)
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plusSeconds(accessExpMin * 60)))
                .withPayload(claims)
                .sign(algorithm);
    }

    public String generateRefreshToken(String subject) {
        Instant now = Instant.now();
        return JWT.create()
                .withSubject(subject)
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plusSeconds(refreshExpDays * 24 * 3600)))
                .sign(algorithm);
    }

    public String extractSubject(String token) {
        return JWT.require(algorithm).build().verify(token).getSubject();
    }
}
