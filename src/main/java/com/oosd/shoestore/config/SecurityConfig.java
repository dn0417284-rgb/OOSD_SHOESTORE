package com.oosd.shoestore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.userdetails.UserDetailsService;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	@Bean
	SecurityFilterChain applicationSecurity(HttpSecurity http, UserDetailsService salespointUserDetailsService)
			throws Exception {
		http.userDetailsService(salespointUserDetailsService)
				.authorizeHttpRequests(
						authorize -> authorize.requestMatchers("/login", "/css/**", "/js/**", "/images/**", "/error")
								.permitAll().requestMatchers("/manager", "/manager/**", "/accounts", "/accounts/**")
								.hasAuthority("ROLE_MANAGER").requestMatchers("/sales", "/sales/**")
								.hasAnyAuthority("ROLE_MANAGER", "ROLE_SALES_STAFF").anyRequest().authenticated())
				.formLogin(form -> form.loginPage("/login").usernameParameter("employeeCode")
						.defaultSuccessUrl("/", true).failureUrl("/login?error").permitAll())
				.logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout")
						.invalidateHttpSession(true).deleteCookies("JSESSIONID"));
		return http.build();
	}

}
