package com.utp.jeyson.proyecto_universidad.Security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.lang.NonNull;

import com.utp.jeyson.proyecto_universidad.Service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        // 1️⃣ Intentar obtener el token del header Authorization
        String authHeader = request.getHeader("Authorization");
        String jwt = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
            System.out.println("[JWT FILTER] Token obtenido del header Authorization");
        } else if (request.getSession(false) != null) {
            // 2️⃣ Si no hay header válido, intentar obtener el token de la sesión
            jwt = (String) request.getSession().getAttribute("jwtToken");
            if (jwt != null) {
                System.out.println("[JWT FILTER] Token obtenido de la sesión");
            }
        }

        if (jwt == null) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3️⃣ Extraer email del token
        String userEmail = jwtService.extractUsername(jwt);

        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);

            if (jwtService.isTokenValid(jwt, userDetails)) {
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities() // ✅ Asignar roles correctos
                );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authToken);
                System.out.println("[JWT FILTER] Usuario autenticado: " + userEmail);
            } else {
                System.out.println("[JWT FILTER] Token inválido o usuario no encontrado: " + userEmail);
            }
        }

        filterChain.doFilter(request, response);
    }
}


