package com.example.uts.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component // Menandakan ini adalah komponen Spring yang dikelola
@RequiredArgsConstructor // Otomatis membuat constructor untuk final fields
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService; // Kita ambil dari ApplicationConfig

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. Dapatkan "Authorization" header
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;

        // 2. Cek apakah header ada dan dimulai dengan "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response); // Jika tidak, lanjutkan ke filter berikutnya
            return;
        }

        // 3. Ekstrak token (setelah "Bearer ")
        jwt = authHeader.substring(7);

        // 4. Ekstrak username dari token
        try {
            username = jwtService.extractUsername(jwt);
        } catch (Exception e) {
            // Token tidak valid (misal: kedaluwarsa, signature salah)
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Invalid Token: " + e.getMessage());
            return;
        }


        // 5. Cek jika username ada DAN belum terautentikasi
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // Ambil data user dari database
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

            // 6. Validasi token
            if (jwtService.isTokenValid(jwt, userDetails)) {
                // Jika token valid, buat objek autentikasi
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null, // Kita tidak perlu credentials (password) di sini
                        userDetails.getAuthorities()
                );
                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // 7. Simpan autentikasi di SecurityContext (menandakan user "login")
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // 8. Lanjutkan ke filter berikutnya
        filterChain.doFilter(request, response);
    }
}
