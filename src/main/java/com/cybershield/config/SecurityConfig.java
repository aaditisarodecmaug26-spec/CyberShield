package com.cybershield.config;

import com.cybershield.security.JwtAuthenticationFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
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
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http

            // URL authorization
            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/",
                    "/auth/login",
                    "/auth/register",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/api/auth/**"
                ).permitAll()

                .requestMatchers("/citizen/**").hasRole("CITIZEN")

                .requestMatchers("/admin/**").hasRole("ADMIN")

                .requestMatchers("/officer/**").hasRole("OFFICER")

                .anyRequest().authenticated()
            )

            // Login configuration
            .formLogin(form -> form

                .loginPage("/auth/login")

                .loginProcessingUrl("/auth/login")

                .usernameParameter("email")

                .passwordParameter("password")

                // Redirect to role-based dashboard handler
                .successHandler((request, response, authentication) -> {

                    response.sendRedirect(
                        request.getContextPath() + "/auth/dashboard"
                    );

                })

                .failureUrl("/auth/login?error=true")

                .permitAll()
            )

            // Logout configuration
            .logout(logout -> logout

                .logoutUrl("/logout")

                .logoutSuccessUrl("/auth/login?logout=true")

                .invalidateHttpSession(true)

                .clearAuthentication(true)

                .deleteCookies("JSESSIONID")

                .permitAll()
            )

            // JWT filter
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}