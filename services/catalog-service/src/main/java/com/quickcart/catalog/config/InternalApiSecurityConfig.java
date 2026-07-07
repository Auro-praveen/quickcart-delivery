package com.quickcart.catalog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class InternalApiSecurityConfig {
  /*
   * STUDY NOTE - internal service security:
   * The gateway is the browser-facing security boundary. This service disables
   * Spring's default HTML login page so proxied API calls return JSON/status
   * responses instead of "Please sign in" HTML.
   */
  @Bean
  SecurityFilterChain internalApiSecurityFilterChain(HttpSecurity http) throws Exception {
    return http
      .csrf(csrf -> csrf.disable())
      .formLogin(form -> form.disable())
      .httpBasic(basic -> basic.disable())
      .logout(logout -> logout.disable())
      .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
      .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
      .build();
  }
}
