
package com.EMS.ems.config;

import com.EMS.ems.security.JwtAuthenticationFilter;
import com.EMS.ems.service.UserDetailsServiceImpl;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import com.EMS.ems.logging.RequestLoggingFilter;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
<<<<<<< HEAD
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.slf4j.MDC;
import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.logging.RequestErrorContext;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
=======
>>>>>>> origin/main

@Configuration
public class SecurityConfig {

<<<<<<< HEAD
    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    private final UserDetailsServiceImpl userDetailsService;
    private final JwtAuthenticationFilter jwtFilter;
    private final RequestLoggingFilter requestLoggingFilter;
    private final ObjectMapper objectMapper;
    public SecurityConfig(
            UserDetailsServiceImpl userDetailsService,
            JwtAuthenticationFilter jwtFilter,
            RequestLoggingFilter requestLoggingFilter,
            ObjectMapper objectMapper
=======
    private final UserDetailsServiceImpl userDetailsService;
    private final JwtAuthenticationFilter jwtFilter;
    private final RequestLoggingFilter requestLoggingFilter;
    public SecurityConfig(
            UserDetailsServiceImpl userDetailsService,
            JwtAuthenticationFilter jwtFilter,
            RequestLoggingFilter requestLoggingFilter
>>>>>>> origin/main
    ) {
        this.userDetailsService = userDetailsService;
        this.jwtFilter = jwtFilter;
        this.requestLoggingFilter = requestLoggingFilter;
<<<<<<< HEAD
        this.objectMapper = objectMapper;
=======
>>>>>>> origin/main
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

<<<<<<< HEAD
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, exception) ->
                                writeSecurityError(request, response, HttpStatus.UNAUTHORIZED,
                                        "Authentication is required.", "AuthenticationException"))
                        .accessDeniedHandler((request, response, exception) ->
                                writeSecurityError(request, response, HttpStatus.FORBIDDEN,
                                        "Access is denied.", "AccessDeniedException")))

=======
>>>>>>> origin/main
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/login",
                                "/api/setup/superuser"
                        ).permitAll()

                        .requestMatchers("/api/auth/**")
                        .authenticated()

                        .requestMatchers("/api/superuser/**")
                        .hasRole("SUPERUSER")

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

<<<<<<< HEAD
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

=======
>>>>>>> origin/main
    // Browser security: session and form login
    @Bean
    @Order(2)
    public SecurityFilterChain browserSecurity(
            HttpSecurity http
    ) throws Exception {

        http
                .userDetailsService(userDetailsService)

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/",
                                "/setup",
                                "/login",
                                "/error",
                                "/css/**",
                                "/js/**",
                                "/images/**"
                        ).permitAll()

                        .requestMatchers("/superuser/**")
                        .hasRole("SUPERUSER")

                        .requestMatchers("/employee/**")
                        .hasAnyRole("EMPLOYEE", "ADMIN", "SUPERUSER")

                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler((request, response, authentication) -> {

                            boolean superuser = authentication
                                    .getAuthorities()
                                    .stream()
                                    .anyMatch(a ->
                                            a.getAuthority().equals("ROLE_SUPERUSER")
                                    );

                            if (superuser) {
                                response.sendRedirect("/superuser/dashboard");
                            } else {
                                response.sendRedirect("/employee/dashboard");
                            }
                        })
                        .failureUrl("/login?error=true")
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );
        http.addFilterAfter(
                requestLoggingFilter,
                AnonymousAuthenticationFilter.class
        );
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
