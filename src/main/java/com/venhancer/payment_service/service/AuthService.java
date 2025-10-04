package com.venhancer.payment_service.service;

import com.venhancer.payment_service.dto.*;
import com.venhancer.payment_service.entity.AppUser;
import com.venhancer.payment_service.entity.Role;
import com.venhancer.payment_service.repository.AppUserRepository;
import com.venhancer.payment_service.utils.PhoneUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    private final AppUserRepository repo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwt;

    public AuthService(AppUserRepository repo, PasswordEncoder encoder,
                       AuthenticationManager authManager, JwtService jwt) {
        this.repo = repo;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwt = jwt;
    }

    public void register(RegisterRequest req) {
        String phone = PhoneUtil.normalize(req.getPhone());
        if (repo.existsByPhoneNumber(phone)) {
            throw new IllegalStateException("Phone already registered");
        }
        AppUser u = AppUser.builder()
                .phoneNumber(phone)
                .password(encoder.encode(req.getPassword())) // bcrypt
                .enabled(true)
                .role(Role.valueOf("USER"))
                .build();
        repo.save(u);
    }

    public AuthResponse login(AuthRequest req) {
        String phone = PhoneUtil.normalize(req.getPhone());
        System.out.println(phone);

        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(phone, req.getPassword())
        );

        AppUser user = repo.findByPhoneNumber(phone)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        System.out.println(user);

        String access = jwt.generateAccessToken(user.getPhoneNumber(),
                Map.of("role", "ROLE_" + user.getRole().name()));
        String refresh = jwt.generateRefreshToken(user.getPhoneNumber());

        return new AuthResponse(access, refresh);
    }

    public AuthResponse refresh(String refreshToken) {
        String phone = jwt.extractSubject(refreshToken);

        AppUser user = repo.findByPhoneNumber(phone)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        String access = jwt.generateAccessToken(user.getPhoneNumber(),
                Map.of("role", "ROLE_" + user.getRole().name()));
        String newRefresh = jwt.generateRefreshToken(user.getPhoneNumber());

        return new AuthResponse(access, newRefresh);
    }
}
