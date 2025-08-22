package com.ra.base_spring_boot.security;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.model.constants.RoleName;
import com.ra.base_spring_boot.repository.BlacklistTokenRepo;
import com.ra.base_spring_boot.security.jwt.JwtAuthFilter;
import com.ra.base_spring_boot.security.jwt.JwtTokenProvider;
import com.ra.base_spring_boot.security.mes.CustomAccessDeniedHandler;
import com.ra.base_spring_boot.security.mes.CustomAuthenticationEntryPoint;
import com.ra.base_spring_boot.security.principle.CustomAccountDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtTokenProvider jwtTokenProvider;
    private final CustomAccountDetailsService userDetailsService;
    private final BlacklistTokenRepo blacklistTokenRepo;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,  ObjectMapper mapper) throws Exception {
        JwtAuthFilter jwtFilter = new JwtAuthFilter(jwtTokenProvider, userDetailsService, blacklistTokenRepo, mapper);

        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers(
//                                "/api/auth/**",
//                                "/v3/api-docs/**",
//                                "/swagger-ui.html",
//                                "/swagger-ui/**",
//                                "/api/home/**",
//                                "/api/booking/filter"
//                        ).permitAll()
//                        .requestMatchers("/api/public/routes/**").permitAll()
//                        .requestMatchers("/api/routes/**").hasAuthority(RoleName.ROLE_ADMIN.name())
//
//                        .requestMatchers("/api/schedules/export/**").hasAuthority(RoleName.ROLE_ADMIN.name())
//                        .requestMatchers("/api/accounts/**").hasAuthority(RoleName.ROLE_ADMIN.name())
//
//                        .requestMatchers("/api/payment-providers", "/api/payment-providers/**").hasAuthority("ROLE_ADMIN")
//                        .anyRequest().authenticated()
                                .anyRequest().permitAll()
                )

                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new CustomAuthenticationEntryPoint(mapper))
                        .accessDeniedHandler(new CustomAccessDeniedHandler(mapper))
                )

                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
