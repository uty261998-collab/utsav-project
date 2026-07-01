package com.utsavpath.config;

import com.utsavpath.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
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
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .authorizeHttpRequests(auth -> auth
                // Public authentication and registration endpoints
                .requestMatchers(
                    "/api/auth/**",
                    "/api/students/register",
                    "/api/students/verify",
                    "/api/students/resend-otp",
                    "/api/mentors/register",
                    "/api/mentors/verify",
                    "/api/mentors/resend-otp"
                ).permitAll()
                // Public GET endpoints
                .requestMatchers(HttpMethod.GET, "/api/mentors/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/admission-updates/**").permitAll()
                // Public static resources and tools (h2-console left open during dev)
                .requestMatchers(
                    "/uploads/**",
                    "/favicon.ico",
                    "/error",
                    "/api/students/health"
                ).permitAll()
                // Admin-only endpoints (temporarily permitted for testing the dashboard)
                .requestMatchers("/api/admin/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/admission-updates/**").permitAll()
                .requestMatchers(HttpMethod.PUT, "/api/admission-updates/**").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/api/admission-updates/**").permitAll()
                .requestMatchers("/api/toppers/**").permitAll()
                .requestMatchers("/api/stories/**").permitAll()
                .requestMatchers("/api/quotes/**").permitAll()
                // All other endpoints require authentication
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
            
        return http.build();
    }
}
