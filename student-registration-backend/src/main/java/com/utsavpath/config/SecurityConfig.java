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
        configuration.setAllowedOrigins(List.of("https://utsavpath.org", "https://www.utsavpath.org", "http://localhost:8000", "http://127.0.0.1:8000"));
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
                    "/api/students/health",
                    "/api/mentors/register",
                    "/api/mentors/verify",
                    "/api/mentors/verify-otp",
                    "/api/mentors/resend-otp",
                    "/api/auth/student/set-password"
                ).permitAll()
                // Public GET endpoints
                .requestMatchers(HttpMethod.GET, "/api/mentors/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/admission-updates/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/slots/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/toppers/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/stories/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/quotes/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/seminars/**").permitAll()
                // Public static resources and tools (h2-console left open during dev)
                .requestMatchers(
                    "/uploads/**",
                    "/favicon.ico",
                    "/error",
                    "/api/students/health"
                ).permitAll()
                // Public POST endpoints
                .requestMatchers(HttpMethod.POST, "/api/stories/submit").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/toppers").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/seminar-registrations").permitAll()
                // Allow CORS OPTIONS
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // Super Admin & Master Admin endpoints (Admin Management)
                .requestMatchers("/api/superadmin/**").hasAnyRole("SUPER_ADMIN", "MASTER_ADMIN")
                // General Admin endpoints (accessible by multiple roles)
                .requestMatchers("/api/admin/**").hasAnyRole("ADMIN", "SUPER_ADMIN", "MASTER_ADMIN", "MENTOR_ADMIN", "STUDENT_ADMIN", "BOOKING_ADMIN", "SEMINAR_ADMIN")
                .requestMatchers("/api/admission-updates/**").hasAnyRole("ADMIN", "SUPER_ADMIN", "MASTER_ADMIN", "ADMISSION_ADMIN")
                .requestMatchers("/api/toppers/**").hasAnyRole("ADMIN", "SUPER_ADMIN", "MASTER_ADMIN", "TOPPER_ADMIN")
                .requestMatchers("/api/stories/**").hasAnyRole("ADMIN", "SUPER_ADMIN", "MASTER_ADMIN", "STORY_ADMIN")
                .requestMatchers("/api/quotes/**").hasAnyRole("ADMIN", "SUPER_ADMIN", "MASTER_ADMIN", "QUOTE_ADMIN")
                .requestMatchers("/api/seminars", "/api/seminars/**").hasAnyRole("ADMIN", "SUPER_ADMIN", "MASTER_ADMIN", "SEMINAR_ADMIN")
                .requestMatchers("/api/seminar-registrations", "/api/seminar-registrations/**").hasAnyRole("ADMIN", "SUPER_ADMIN", "MASTER_ADMIN", "SEMINAR_ADMIN")
                // All other endpoints require authentication
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
            
        return http.build();
    }
}
