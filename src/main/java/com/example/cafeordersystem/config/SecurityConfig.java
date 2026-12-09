package com.example.cafeordersystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.authorizeHttpRequests(auth -> auth.requestMatchers("/", "/log", "/css/**", "/images/**").permitAll()
				.requestMatchers("/admin/**").hasRole("ADMIN").requestMatchers("/customer/**").hasRole("CUSTOMER")
				.anyRequest().authenticated())
				.formLogin(form -> form.loginPage("/log").loginProcessingUrl("/log").defaultSuccessUrl("/", true)
						.failureUrl("/log?error").permitAll())
				.logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/log?logout")
						.invalidateHttpSession(true).deleteCookies("JSESSIONID").permitAll());
		return http.build();
	}
}