package com.campuspulse.config;

import com.campuspulse.security.CustomUserDetailsService;
import com.campuspulse.security.LoginFailureHandler;
import com.campuspulse.security.LoginSuccessHandler;
import com.campuspulse.security.LogoutHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * BONUS 2: Spring Security form login.
 * This one class decides who may open which URL, how login / logout work,
 * and sets up the "remember me" cookie (BONUS 3).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

	/** BCrypt turns "Password123" into a one-way hash like $2a$10$... */
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http,
			CustomUserDetailsService userDetailsService,
			LoginSuccessHandler loginSuccessHandler,
			LoginFailureHandler loginFailureHandler,
			LogoutHandler logoutHandler,
			@Value("${app.remember-me-key}") String rememberMeKey) throws Exception {

		http
			// 1. Permissions: which role can open which pages
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/", "/about", "/events", "/events/*", "/contact",
						"/login", "/register", "/theme", "/access-denied", "/error",
						"/css/**", "/js/**", "/uploads/**", "/favicon.ico").permitAll()
				.requestMatchers("/student/**").hasRole("STUDENT")
				.requestMatchers("/organizer/**").hasRole("ORGANIZER")
				.requestMatchers("/admin/**").hasRole("ADMIN")
				.anyRequest().authenticated())

			// 2. Login form (our own page at /login, the email field is the username)
			.formLogin(form -> form
				.loginPage("/login")
				.loginProcessingUrl("/login")
				.usernameParameter("email")
				.passwordParameter("password")
				.successHandler(loginSuccessHandler)
				.failureHandler(loginFailureHandler)
				.permitAll())

			// 3. "Remember me" checkbox -> a cookie that keeps you logged in for 14 days
			.rememberMe(remember -> remember
				.key(rememberMeKey)
				.rememberMeParameter("remember-me")
				.rememberMeCookieName("remember-me")
				.tokenValiditySeconds(14 * 24 * 60 * 60)
				.userDetailsService(userDetailsService))

			// 4. Logout: destroy the session and delete the cookies
			.logout(logout -> logout
				.logoutUrl("/logout")
				.invalidateHttpSession(true)
				.deleteCookies("JSESSIONID", "remember-me")
				.logoutSuccessHandler(logoutHandler))

			// 5. Sessions: give the user a NEW session id after login (stops session fixation attacks)
			.sessionManagement(session -> session
				.sessionFixation(fixation -> fixation.migrateSession()))

			// 6. Logged in but wrong role (e.g. a student opening /admin) -> friendly page
			.exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"));

		return http.build();
	}
}
