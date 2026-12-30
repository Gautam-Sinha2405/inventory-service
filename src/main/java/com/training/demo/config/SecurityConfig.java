package com.training.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
		   // 1. Configure API security and access permissions
	    @Bean
	    public SecurityFilterChain securityFilterChain(
	            HttpSecurity http) throws Exception {
	
	        http
	            .csrf(csrf -> csrf.disable())
	
	            .authorizeHttpRequests(auth -> auth
	
	                // Swagger access without authentication
	                .requestMatchers(
	                    "/swagger-ui/**",
	                    "/swagger-ui.html",
	                    "/v3/api-docs/**"
	                ).permitAll()
	
	                // ADMIN and CUSTOMER can view products
	                .requestMatchers(
	                    HttpMethod.GET,
	                    "/api/inventory/products",
	                    "/api/inventory/products/**"
	                ).hasAnyRole("ADMIN", "CUSTOMER")
	
	                // Only ADMIN can create products
	                .requestMatchers(
	                    HttpMethod.POST,
	                    "/api/inventory/products",
	                    "/api/inventory/products/**"
	                ).hasRole("ADMIN")
	
	                // Only ADMIN can update products
	                .requestMatchers(
	                    HttpMethod.PUT,
	                    "/api/inventory/products/**"
	                ).hasRole("ADMIN")
	
	                // Only ADMIN can delete products
	                .requestMatchers(
	                    HttpMethod.DELETE,
	                    "/api/inventory/products/**"
	                ).hasRole("ADMIN")
	
	                // Remaining endpoints require authentication
	                .anyRequest().authenticated()
	            )
	
	            .httpBasic(Customizer.withDefaults());
	
	        return http.build();
	    }
	
	    // 2. Configure ADMIN and CUSTOMER users
	    @Bean
	    public UserDetailsService userDetailsService(
	            PasswordEncoder passwordEncoder) {
	
	        UserDetails admin = User.builder()
	                .username("admin")
	                .password(passwordEncoder.encode("admin123"))
	                .roles("ADMIN")
	                .build();
	
	        UserDetails customer = User.builder()
	                .username("customer")
	                .password(passwordEncoder.encode("customer123"))
	                .roles("CUSTOMER")
	                .build();
	
	        return new InMemoryUserDetailsManager(admin, customer);
	    }
	
	    // 3. Configure password encryption
	    @Bean
	    public PasswordEncoder passwordEncoder() {
	        return new BCryptPasswordEncoder();
	    }
	

}
