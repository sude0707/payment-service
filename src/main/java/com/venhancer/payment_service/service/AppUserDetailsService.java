package com.venhancer.payment_service.service;

import com.venhancer.payment_service.repository.AppUserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class AppUserDetailsService implements UserDetailsService {
    private final AppUserRepository repo;
    public AppUserDetailsService(AppUserRepository repo) { this.repo = repo; }

    @Override
    public UserDetails loadUserByUsername(String phone) throws UsernameNotFoundException {
        return repo.findByPhoneNumber(phone)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}
