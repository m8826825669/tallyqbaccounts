package com.buzz.accounting.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception{
//		http.csrf(csrf -> csrf.disable())
//		.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
//		http.cors().and().csrf().disable();
		
		http.csrf(csrf -> csrf.disable())
		.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
		http.cors(cors -> cors.disable());
		return http.build();
	}
}
