package com.aarah.backend.config;

import com.aarah.backend.security.CustomAccessDeniedHandler;
import com.aarah.backend.security.JwtAuthenticationEntryPoint;
import com.aarah.backend.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * JWT security: storefront public; admin and customer APIs isolated by role.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;

    /**
     * @param jwtAuthenticationFilter JWT filter
     * @param authenticationEntryPoint 401 handler
     * @param accessDeniedHandler      403 handler
     */
    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          JwtAuthenticationEntryPoint authenticationEntryPoint,
                          CustomAccessDeniedHandler accessDeniedHandler) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/health", "/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/uploads/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/assets/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/images/**").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/api/auth/login",
                                "/api/auth/admin/login",
                                "/api/auth/register",
                                "/api/auth/register/resend-otp",
                                "/api/auth/register/verify-otp",
                                "/api/auth/whatsapp/send-otp",
                                "/api/auth/whatsapp/verify-otp",
                                "/api/auth/password/forgot/send-otp",
                                "/api/auth/password/forgot/verify-otp",
                                "/api/auth/password/forgot/reset",
                                "/api/auth/admin/password/forgot/send-otp",
                                "/api/auth/admin/password/forgot/verify-otp",
                                "/api/auth/admin/password/forgot/reset"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/password/change").hasRole("USER")
                        .requestMatchers(HttpMethod.POST, "/api/auth/admin/password/change").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/contact").permitAll()
                        .requestMatchers("/api/payment/verify").hasRole("USER")
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/api/storefront/products/**").permitAll()
                        .requestMatchers("/api/storefront/categories/**").permitAll()
                        .requestMatchers("/api/storefront/banners/**").permitAll()
                        .requestMatchers("/api/storefront/discounts/**").permitAll()
                        .requestMatchers("/api/storefront/fabrics").permitAll()
                        .requestMatchers("/api/storefront/sizes").permitAll()
                        .requestMatchers("/api/storefront/reviews").permitAll()
                        .requestMatchers("/api/storefront/instagram/**").permitAll()
                        .requestMatchers("/api/storefront/settings/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/storefront/newsletter/subscribe").permitAll()
                        .requestMatchers("/api/storefront/cart/**").hasRole("USER")
                        .requestMatchers("/api/storefront/favorites/**").hasRole("USER")
                        .requestMatchers("/api/storefront/wishlist/**").hasRole("USER")
                        .requestMatchers("/api/admin/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/api/user/**").hasRole("USER")
                        .requestMatchers(HttpMethod.POST, "/api/orders").hasRole("USER")
                        .requestMatchers(HttpMethod.GET, "/api/orders/**").hasRole("USER")
                        .requestMatchers(HttpMethod.PATCH, "/api/orders/**").hasRole("USER")
                        .requestMatchers(HttpMethod.POST, "/api/payment/create-order").hasRole("USER")
                        .anyRequest().denyAll()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:3000"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
