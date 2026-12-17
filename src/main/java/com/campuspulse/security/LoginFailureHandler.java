package com.campuspulse.security;

import com.campuspulse.model.ActivityType;
import com.campuspulse.repository.UserRepository;
import com.campuspulse.service.ActivityService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

/** Runs after a wrong password, unknown email or deactivated account. */
@Component
public class LoginFailureHandler implements AuthenticationFailureHandler {

	private final UserRepository userRepository;
	private final ActivityService activityService;

	public LoginFailureHandler(UserRepository userRepository, ActivityService activityService) {
		this.userRepository = userRepository;
		this.activityService = activityService;
	}

	@Override
	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException exception) throws IOException {
		String email = request.getParameter("email") == null ? "" : request.getParameter("email").trim();
		boolean disabled = exception instanceof DisabledException;

		// keep the typed email in the session so the login form can show it again
		request.getSession().setAttribute("lastEmail", email);

		// failed attempts on real accounts go into that account's history
		if (!disabled && !email.isEmpty()) {
			userRepository.findByEmailIgnoreCase(email).ifPresent(user ->
					activityService.log(user, ActivityType.LOGIN_FAILED, "Wrong password entered from " + request.getRemoteAddr()));
		}
		response.sendRedirect(request.getContextPath() + "/login?" + (disabled ? "disabled" : "error"));
	}
}
