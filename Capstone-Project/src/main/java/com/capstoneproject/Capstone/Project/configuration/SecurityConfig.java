package com.capstoneproject.Capstone.Project.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

	 @Bean
	    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
	        http
	            .csrf(AbstractHttpConfigurer::disable) // disable CSRF for simplicity (enable later if needed)
	            .authorizeHttpRequests(auth -> auth
	                .requestMatchers(
	                    "/v3/api-docs/**",
	                    "/swagger-ui.html",
	                    "/swagger-ui/**",
	                    "/ws/**"
	                ).permitAll()
	                .anyRequest().permitAll() // open everything for now
	            )
	            .formLogin(login -> login.disable())   // disable default login page
	            .httpBasic(basic -> basic.disable());  // disable basic auth

	        return http.build();
	    }
}
