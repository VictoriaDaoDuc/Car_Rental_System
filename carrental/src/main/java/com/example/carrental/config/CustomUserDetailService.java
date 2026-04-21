package com.example.carrental.config;

import com.example.carrental.repository.CustomerRepository;
import com.example.carrental.repository.OwnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailService implements UserDetailsService {
    private final CustomerRepository customerRepository;
    private final OwnerRepository ownerRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String email = username == null ? "" : username.trim().toLowerCase();
        return customerRepository.findByEmail(email)
                .map(c -> new CustomUserDetails(
                        c.getEmail(), 
                        c.getPassword(), 
                        List.of(new SimpleGrantedAuthority(c.getRole() == null ? "ROLE_CUSTOMER" : c.getRole()))))
                .or(()->
                        ownerRepository.findByEmail(email)
                        .map(c -> new CustomUserDetails(
                                c.getEmail(),
                                c.getPassword(),
                                List.of(new SimpleGrantedAuthority(c.getRole() == null ? "ROLE_OWNER" : c.getRole())))))
                .orElseThrow(()->new UsernameNotFoundException("User not found with email: "+email));
    }
}
