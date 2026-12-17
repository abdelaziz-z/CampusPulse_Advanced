package com.campuspulse.security;

import com.campuspulse.model.Role;
import com.campuspulse.model.User;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * What Spring Security keeps in the session about the logged-in person.
 * We keep the database id so we can always reload the latest data.
 */
public class SecurityUser implements UserDetails {

	private final Long id;
	private final String email;
	private final String passwordHash;
	private final String fullName;
	private final Role role;
	private final boolean active;

	public SecurityUser(User user) {
		this.id = user.getId();
		this.email = user.getEmail();
		this.passwordHash = user.getPasswordHash();
		this.fullName = user.getFullName();
		this.role = user.getRole();
		this.active = user.isActive();
	}

	/** ROLE_STUDENT, ROLE_ORGANIZER or ROLE_ADMIN - used by hasRole(...) checks. */
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
	}

	@Override
	public String getPassword() {
		return passwordHash;
	}

	@Override
	public String getUsername() {
		return email;
	}

	/** A deactivated account is "disabled", so Spring Security refuses the login. */
	@Override
	public boolean isEnabled() {
		return active;
	}

	public Long getId() {
		return id;
	}

	public String getFullName() {
		return fullName;
	}

	public Role getRole() {
		return role;
	}
}
