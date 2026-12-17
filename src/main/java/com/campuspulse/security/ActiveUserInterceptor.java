package com.campuspulse.security;

import com.campuspulse.model.User;
import com.campuspulse.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Session check on every page: if an admin deactivated this account (or changed its role)
 * while the user was logged in, end the session immediately and send them to the login page.
 */
@Component
public class ActiveUserInterceptor implements HandlerInterceptor {

	private final UserRepository userRepository;

	public ActiveUserInterceptor(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !(auth.getPrincipal() instanceof SecurityUser principal)) {
			return true; // visitor, nothing to check
		}
		User user = userRepository.findById(principal.getId()).orElse(null);
		boolean stillValid = user != null && user.isActive() && user.getRole() == principal.getRole();
		if (stillValid) {
			return true;
		}

		new SecurityContextLogoutHandler().logout(request, response, auth); // invalidates the session
		Cookie rememberMe = new Cookie("remember-me", "");
		rememberMe.setMaxAge(0);
		rememberMe.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
		response.addCookie(rememberMe);

		String reason = (user != null && user.isActive()) ? "roleChanged" : "disabled";
		response.sendRedirect(request.getContextPath() + "/login?" + reason);
		return false;
	}
}
