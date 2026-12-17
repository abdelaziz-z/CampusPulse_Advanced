package com.campuspulse.security;

import com.campuspulse.model.User;
import com.campuspulse.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Small helper so every controller can write currentUser.get() to know who is logged in. */
@Component
public class CurrentUser {

	private final UserRepository userRepository;

	public CurrentUser(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	/** The logged-in user, or null for a visitor. */
	public User getOrNull() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.getPrincipal() instanceof SecurityUser principal) {
			return userRepository.findById(principal.getId()).orElse(null);
		}
		return null;
	}

	/** The logged-in user (only call this on pages that require login). */
	public User get() {
		User user = getOrNull();
		if (user == null) {
			throw new IllegalStateException("No user is logged in");
		}
		return user;
	}
}
