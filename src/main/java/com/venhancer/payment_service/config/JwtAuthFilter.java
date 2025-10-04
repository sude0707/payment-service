package com.venhancer.payment_service.config;

import com.venhancer.payment_service.service.AppUserDetailsService;
import com.venhancer.payment_service.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwt;
    private final AppUserDetailsService uds;

    public JwtAuthFilter(JwtService jwt, AppUserDetailsService uds) {
        this.jwt = jwt;
        this.uds = uds;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        System.out.println("BURDAYIM AHBAB");

        String path = req.getServletPath();
        if (path.startsWith("/api/auth")) {
            System.out.println("BURDAYIM HEYO");
            chain.doFilter(req, res);
            return;
        }

        String h = req.getHeader("Authorization");
        if (!StringUtils.hasText(h) || !h.startsWith("Bearer ")) {
            System.out.println("yoksa burası mı");
            chain.doFilter(req, res);   // header yoksa da engelleme
            return;
        }

        String token = h.substring(7);
        String subject = jwt.extractSubject(token);
        if (subject != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            System.out.println("yok artık");
            var user = uds.loadUserByUsername(subject);
            var auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        chain.doFilter(req, res);
    }
}
