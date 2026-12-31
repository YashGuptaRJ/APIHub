package com.apihub.core.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.apihub.core.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        System.out.println("\n===== JWT FILTER START =====");
        System.out.println("REQUEST: " + request.getRequestURI());

        String authHeader = request.getHeader("Authorization");

        System.out.println("HEADER PRESENT: " + (authHeader != null));

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("NO BEARER TOKEN FOUND");
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        String email;

        try {
            email = jwtService.extractEmail(token);
        } catch (io.jsonwebtoken.JwtException | IllegalArgumentException e) {
            System.out.println("INVALID OR EXPIRED JWT: " + e.getMessage());
            filterChain.doFilter(request, response);
            return;
        }

        System.out.println("EXTRACTED EMAIL: " + email);

        if (email != null &&
                SecurityContextHolder.getContext().getAuthentication() == null) {

            UserDetails userDetails =
                    userDetailsService.loadUserByUsername(email);

            System.out.println("USER LOADED: " + userDetails.getUsername());
            System.out.println("USER AUTHORITIES: " + userDetails.getAuthorities());

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

            authentication.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request)
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            System.out.println("AUTHENTICATION SET SUCCESSFULLY");
        }

        System.out.println("CURRENT AUTHENTICATION: " +
                SecurityContextHolder.getContext().getAuthentication());
        
        System.out.println("BEFORE CHAIN - DISPATCHER: "
                + request.getDispatcherType());

        System.out.println("BEFORE CHAIN - METHOD: "
                + request.getMethod());

        System.out.println("BEFORE CHAIN - AUTH: "
                + SecurityContextHolder.getContext().getAuthentication());
        
        
        

        filterChain.doFilter(request, response);

        System.out.println("AFTER CHAIN - AUTH: "
                + SecurityContextHolder.getContext().getAuthentication());

        System.out.println("AFTER CHAIN - STATUS: "
                + response.getStatus());
        
        
        
        
        System.out.println("===== JWT FILTER END =====\n");
    }
}
