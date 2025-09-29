package com.cts.adoptionanalyzer.config;

import com.cts.adoptionanalyzer.security.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class AuthConfig {
    private final JwtAuthFilter jwtAuthFilter;

    public AuthConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain configureSecurityFilterChain(HttpSecurity http) throws Exception {

        return http.authorizeHttpRequests(
                        request -> request.requestMatchers("/**").permitAll()
                )
                .csrf(c -> c.disable())
//                .formLogin(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
//                .httpBasic(Customizer.withDefaults())
                .build();

                //requestMatchers("/api/v1/bookmark/**").hasRole("USER")
                //                .requestMatchers("/api/v1/job/**").hasRole("USER")
                //                .requestMatchers("/api/v1/user/**").hasAnyRole( "USER")
                //                .requestMatchers("/api/v1/job/all/**",
                //                        "/api/v1/job/industry/**",
                //                        "/api/v1/job/location/**",
                //                       "/api/v1/job/growthProjection/**").permitAll(
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


}
