package com.company.payment.payment_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@org.springframework.context.annotation.Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(httpSecurityCsrfConfigurer -> httpSecurityCsrfConfigurer.disable().authorizeHttpRequests(authorizeRequests-> authorizeRequests.requestMatchers("/api/payment/**", "/api/subscription/**", "/api/webhook/**").authenticated().anyRequest().permitAll()))
           .httpBasic(Customizer.withDefaults());
        return http.build();
    }
}
