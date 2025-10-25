package com.example.uts.config;

import com.example.uts.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableMethodSecurity // Untuk mengaktifkan anotasi @PreAuthorize (jika nanti perlu)
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    // Daftar endpoint yang tidak perlu autentikasi
    private static final String[] WHITE_LIST_URL = {
            "/api/auth/**", // Endpoint login dan register

            // Endpoint untuk Swagger UI
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/api-docs",         // Path dasar dari properties
            "/api-docs/**",
            "/v3/api-docs/**"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Matikan CSRF (karena kita pakai stateless JWT)
                .csrf(csrf -> csrf.disable())

                // 2. Atur izin request
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(WHITE_LIST_URL).permitAll() // Izinkan semua di WHITE_LIST
                        .anyRequest().authenticated() // Wajibkan autentikasi untuk sisanya
                )

                // 3. Atur session management ke STATELESS
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 4. Beri tahu Spring provider otentikasi kita
                .authenticationProvider(authenticationProvider)

                // 5. Tambahkan filter JWT kita SEBELUM filter standar Spring
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
