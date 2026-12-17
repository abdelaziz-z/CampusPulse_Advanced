package com.campuspulse.security;

import com.campuspulse.model.ActivityType;
import com.campuspulse.repository.UserRepository;
import com.campuspulse.service.ActivityService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

/** Runs after logout: records it in the history and goes back to the login page. */
@Component
public class LogoutHandler implements LogoutSuccessHandler {

	private final UserRepository userRepository;
	private final ActivityService activityService;

	public LogoutHandler(UserRepository userRepository, ActivityService activityService) {
		this.userRepository = userRepository;
		this.activityService = activityService;
	}

	@Override
	public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException {
		if (authentication != null && authentication.getPrincipal() instanceof SecurityUser principal) {
			userRepository.findById(principal.getId()).ifPresent(user ->
					activityService.log(user, ActivityType.LOGOUT, "Logged out"));
		}
		response.sendRedirect(request.getContextPath() + "/login?logout");
	}
}
