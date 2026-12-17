package com.campuspulse.security;

import com.campuspulse.model.ActivityType;
import com.campuspulse.repository.UserRepository;
import com.campuspulse.service.ActivityService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDateTime;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

/**
 * Runs right after a correct email + password.
 * 1. saves some values in the HTTP session  2. writes "Logged in" to the history
 * 3. sends the user to the page they wanted, or to /dashboard (which picks the right home page for the role).
 */
@Component
public class LoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

	private final UserRepository userRepository;
	private final ActivityService activityService;

	public LoginSuccessHandler(UserRepository userRepository, ActivityService activityService) {
		this.userRepository = userRepository;
		this.activityService = activityService;
		setDefaultTargetUrl("/dashboard");
	}

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws ServletException, IOException {
		SecurityUser principal = (SecurityUser) authentication.getPrincipal();

		// Basic session handling: values stored here stay until logout or 30 minutes of inactivity
		HttpSession session = request.getSession();
		session.setAttribute("loginTime", LocalDateTime.now());
		session.setAttribute("userName", principal.getFullName());
		session.removeAttribute("lastEmail");

		userRepository.findById(principal.getId()).ifPresent(user ->
				activityService.log(user, ActivityType.LOGIN, "Logged in from " + request.getRemoteAddr()));

		super.onAuthenticationSuccess(request, response, authentication);
	}
}
