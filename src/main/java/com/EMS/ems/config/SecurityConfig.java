
package com.EMS.ems.config;

import com.EMS.ems.security.JwtAuthenticationFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import com.EMS.ems.logging.RequestLoggingFilter;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.slf4j.MDC;
import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.logging.RequestErrorContext;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
public class SecurityConfig {

    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    private final JwtAuthenticationFilter jwtFilter;
    private final RequestLoggingFilter requestLoggingFilter;
    private final ObjectMapper objectMapper;
    public SecurityConfig(
            JwtAuthenticationFilter jwtFilter,
            RequestLoggingFilter requestLoggingFilter,
            ObjectMapper objectMapper
    ) {
        this.jwtFilter = jwtFilter;
        this.requestLoggingFilter = requestLoggingFilter;
        this.objectMapper = objectMapper;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // REST API security: JWT
    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurity(
            HttpSecurity http
    ) throws Exception {

        http
                .securityMatcher("/api/**")

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, exception) ->
                                writeSecurityError(request, response, HttpStatus.UNAUTHORIZED,
                                        "Authentication is required.", "AuthenticationException"))
                        .accessDeniedHandler((request, response, exception) ->
                                writeSecurityError(request, response, HttpStatus.FORBIDDEN,
                                        "Access is denied.", "AccessDeniedException")))

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/login",
                                "/api/setup/superuser"
                        ).permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/setup/status")
                        .permitAll()

                        .requestMatchers("/api/auth/**")
                        .authenticated()

                        .requestMatchers("/api/superuser/**")
                        .hasRole("SUPERUSER")

                        // The additive salary/attendance/leave endpoints have explicit
                        // role fences so authenticated employees cannot use admin paths.
                        .requestMatchers("/api/salary/admin/**", "/api/attendance/admin/**", "/api/leaves/admin/**")
                        .hasRole("ADMIN")
                        .requestMatchers("/api/salary/me/**", "/api/attendance/me/**", "/api/leaves/me/**")
                        .hasRole("EMPLOYEE")

                        .requestMatchers(HttpMethod.GET, "/api/v1/salary/me")
                        .hasRole("EMPLOYEE")

                        // Payroll remains separate from the existing employee/auth flows.
                        // Self-service payslips resolve ownership from the authenticated user.
                        .requestMatchers("/api/v1/payslips/my/**")
                        .hasRole("EMPLOYEE")
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/salary-structures", "/api/v1/salary-revisions",
                                "/api/v1/payroll/**", "/api/v1/payslips",
                                "/api/v1/payslips/*/download")
                        .hasAnyRole("ADMIN", "SUPERUSER")
                        .requestMatchers("/api/v1/payslips/**", "/api/v1/salary-structures/**",
                                "/api/v1/salary-revisions/**", "/api/v1/payroll/**")
                        .hasRole("ADMIN")

                        .requestMatchers("/api/admin/**")
                        .hasAnyRole("ADMIN", "SUPERUSER")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/employees/me"
                        ).hasAnyRole("SUPERUSER", "ADMIN", "EMPLOYEE")

                        .requestMatchers("/api/employees/**")
                        .hasAnyRole("SUPERUSER", "ADMIN")

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                );
        http.addFilterAfter(requestLoggingFilter, JwtAuthenticationFilter.class);

        return http.build();
    }

    private void writeSecurityError(jakarta.servlet.http.HttpServletRequest request,
                                    jakarta.servlet.http.HttpServletResponse response,
                                    HttpStatus status, String message, String errorName)
            throws java.io.IOException {
        MDC.put("errorName", errorName);
        String location = "SecurityConfig.apiSecurity";
        MDC.put("errorLocation", location);
        RequestErrorContext.set(request, errorName, message, location);
        logger.warn("API security request rejected status={} errorName={} location={}",
                status.value(), errorName, location);
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(),
                ApiResponse.error(status.value(), message));
    }

    // React assets are public; all data operations use the JWT-protected API chain.
    @Bean
    @Order(2)
    public SecurityFilterChain frontendSecurity(
            HttpSecurity http
    ) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/assets/**",
                                "/favicon.ico"
                        ).permitAll()
                        .anyRequest().denyAll()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );
        http.addFilterAfter(requestLoggingFilter,
                org.springframework.security.web.authentication.AnonymousAuthenticationFilter.class);
        return http.build();
    }
    @Bean
    public FilterRegistrationBean<RequestLoggingFilter>
    requestLoggingFilterRegistration(RequestLoggingFilter filter) {

        FilterRegistrationBean<RequestLoggingFilter> registration =
                new FilterRegistrationBean<>();

        registration.setFilter(filter);
        registration.setEnabled(false);

        return registration;
    }
}
