package com.flightreservation.security;

import com.flightreservation.entity.AdminUser;
import com.flightreservation.repository.AdminUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final AdminUserRepository repo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AdminUser admin = repo.findByEmail(username).orElseThrow(
                () -> new UsernameNotFoundException("Admin not found")
        );
        return User.builder()
                .username(admin.getEmail())
                .password(admin.getPasswordHash())
                .authorities("ROLE_ADMIN")
                .disabled(!admin.isEnabled())
                .build();
    }

}
