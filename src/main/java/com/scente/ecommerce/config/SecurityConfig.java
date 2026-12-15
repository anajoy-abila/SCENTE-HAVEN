// src/main/java/com/scente/ecommerce/config/SecurityConfig.java

package com.scente.ecommerce.config;

import com.scente.ecommerce.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.*;
import org.springframework.security.config.annotation.authentication.configuration.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth

                // ── Page routes (Thymeleaf) ──
                .requestMatchers("/login", "/sign-up","/reset-password", "/", "/home", "/page1", "/home/**", "/home/settings/**", "/admin/**").permitAll()
                
                // ── Static files ──
                .requestMatchers("/image/**", "/css/**", "/js/**").permitAll()

                // ── Cart API — must be logged in ──
                .requestMatchers("/api/v1/cart/**").authenticated()

                // ── Public API endpoints ──
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers(
                    org.springframework.http.HttpMethod.GET,
                    "/api/v1/products/**",
                    "/api/v1/categories/**"
                ).permitAll()

                // ── Admin pages and API ──
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")

                // ── Everything else requires login ──
                .anyRequest().authenticated()
            )

            .formLogin(form -> form
                .loginPage("/login")
                .permitAll()
            )

            .sessionManagement(s ->
                s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(jwtAuthFilter,
                UsernamePasswordAuthenticationFilter.class)
            .userDetailsService(userDetailsService);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}