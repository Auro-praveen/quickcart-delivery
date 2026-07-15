package com.quickcart.gateway.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
  private final JwtAuthenticationFilter jwtAuthenticationFilter;

  public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
    this.jwtAuthenticationFilter = jwtAuthenticationFilter;
  }

  @Bean
  /*
   * STUDY NOTE - Spring Security boundary:
   * This is the main browser-facing authorization table. Keep public auth routes
   * explicit, then protect service routes by role before ProxyController forwards
   * anything to internal services.
   */
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
      .csrf(csrf -> csrf.disable())
      .cors(cors -> cors.configurationSource(corsConfigurationSource()))
      .formLogin(form -> form.disable())
      .httpBasic(basic -> basic.disable())
      .logout(logout -> logout.disable())
      .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
      .authorizeHttpRequests(auth -> auth
        .requestMatchers("/actuator/**", "/api/health", "/api/auth/health", "/api/auth/user", "/api/gateway/health", "/api/auth/login", "/api/auth/register", "/api/auth/refresh", "/api/crypto/**").permitAll()
        .requestMatchers("/api/users/customers/**").hasAnyRole("ADMIN", "CUSTOMER")
        .requestMatchers("/api/auth/users/**", "/api/gateway/audit/**", "/api/users/**", "/api/audit/**", "/api/events/**", "/api/redis/**").hasRole("ADMIN")
        .requestMatchers("/api/catalog/**").hasAnyRole("ADMIN", "STORE_MANAGER", "CUSTOMER")
        .requestMatchers("/api/inventory/**").hasAnyRole("ADMIN", "STORE_MANAGER")
        .requestMatchers("/api/orders/**").hasAnyRole("ADMIN", "STORE_MANAGER", "SUPPORT", "CUSTOMER")
        .requestMatchers("/api/payments/**", "/api/notifications/**").hasAnyRole("ADMIN", "SUPPORT")
        .requestMatchers("/api/delivery/**").hasAnyRole("ADMIN", "STORE_MANAGER", "SUPPORT", "DELIVERY_AGENT")
        .requestMatchers("/api/analytics/**").hasAnyRole("ADMIN", "STORE_MANAGER")
        .anyRequest().authenticated())
      .addFilterBefore(jwtAuthenticationFilter, org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class)
      .build();
  }

  @Bean
  /*
   * STUDY NOTE - CORS:
   * Demo mode allows any origin and does not send credentials. If refresh tokens
   * move to backend-set HttpOnly cookies, switch to explicit UI origins and
   * allowCredentials(true), because browsers only send cookies on credentialed
   * cross-origin requests.
   */
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOriginPatterns(List.of("*")); 
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    config.setAllowedHeaders(List.of("*"));
    config.setExposedHeaders(List.of("X-Encrypted"));
    config.setAllowCredentials(false);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
  }
}
