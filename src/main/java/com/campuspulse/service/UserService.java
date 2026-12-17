package com.campuspulse.service;

import com.campuspulse.dto.ProfileForm;
import com.campuspulse.dto.RegisterForm;
import com.campuspulse.dto.UserEditForm;
import com.campuspulse.exception.NotFoundException;
import com.campuspulse.model.ActivityType;
import com.campuspulse.model.Role;
import com.campuspulse.model.User;
import com.campuspulse.repository.UserRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Everything about user accounts: sign up, profile, password, admin management. */
@Service
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final ActivityService activityService;
	private final NotificationService notificationService;

	public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
			ActivityService activityService, NotificationService notificationService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.activityService = activityService;
		this.notificationService = notificationService;
	}

	public User get(Long id) {
		return userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found."));
	}

	public boolean emailTaken(String email) {
		return userRepository.existsByEmailIgnoreCase(normalizeEmail(email));
	}

	public boolean emailTakenByOther(String email, Long userId) {
		return userRepository.existsByEmailIgnoreCaseAndIdNot(normalizeEmail(email), userId);
	}

	/** New accounts are always students. An admin can promote someone to organizer later. */
	@Transactional
	public User registerStudent(RegisterForm form) {
		User user = new User(form.getFullName().trim(), normalizeEmail(form.getEmail()),
				passwordEncoder.encode(form.getPassword()), Role.STUDENT, form.getDepartment().trim());
		userRepository.save(user);
		activityService.log(user, ActivityType.ACCOUNT_CREATED, "Signed up as a student");
		notificationService.welcome(user);
		return user;
	}

	@Transactional
	public void updateProfile(User user, ProfileForm form) {
		user.setFullName(form.getFullName().trim());
		user.setEmail(normalizeEmail(form.getEmail()));
		user.setDepartment(form.getDepartment().trim());
		userRepository.save(user);
		activityService.log(user, ActivityType.PROFILE_UPDATED, "Updated profile details");
	}

	public boolean passwordMatches(User user, String rawPassword) {
		return rawPassword != null && passwordEncoder.matches(rawPassword, user.getPasswordHash());
	}

	@Transactional
	public void changePassword(User user, String newPassword) {
		user.setPasswordHash(passwordEncoder.encode(newPassword));
		userRepository.save(user);
		activityService.log(user, ActivityType.PASSWORD_CHANGED, "Changed account password");
	}

	/** Admin search by name, email, department or role. Admins first, then organizers, then students. */
	public List<User> search(String q) {
		List<User> users;
		if (q == null || q.isBlank()) {
			users = userRepository.findAll();
		} else {
			users = userRepository.search(q.trim(), parseRole(q));
		}
		users.sort(Comparator.<User, Role>comparing(User::getRole).reversed()
				.thenComparing(User::getFullName, String.CASE_INSENSITIVE_ORDER));
		return users;
	}

	@Transactional
	public void adminUpdate(User admin, User target, UserEditForm form) {
		Role oldRole = target.getRole();
		target.setFullName(form.getFullName().trim());
		target.setEmail(normalizeEmail(form.getEmail()));
		target.setDepartment(form.getDepartment() == null ? null : form.getDepartment().trim());
		target.setRole(form.getRole());
		userRepository.save(target);
		String roleNote = oldRole != form.getRole()
				? " (role " + oldRole.getLabel() + " -> " + form.getRole().getLabel() + ")"
				: "";
		activityService.log(admin, ActivityType.USER_UPDATED, "Edited account of " + target.getFullName() + roleNote);
	}

	/** Activates a deactivated account or deactivates an active one. Returns the new state. */
	@Transactional
	public boolean toggleActive(User admin, User target) {
		target.setActive(!target.isActive());
		userRepository.save(target);
		activityService.log(admin, target.isActive() ? ActivityType.USER_ACTIVATED : ActivityType.USER_DEACTIVATED,
				(target.isActive() ? "Activated " : "Deactivated ") + target.getFullName() + " (" + target.getEmail() + ")");
		return target.isActive();
	}

	public long countAll() {
		return userRepository.count();
	}

	public long countByRole(Role role) {
		return userRepository.countByRole(role);
	}

	private static String normalizeEmail(String email) {
		return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
	}

	private static Role parseRole(String q) {
		for (Role role : Role.values()) {
			if (role.name().equalsIgnoreCase(q.trim())) {
				return role;
			}
		}
		return null;
	}
}
