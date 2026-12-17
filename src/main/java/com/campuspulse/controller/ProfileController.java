package com.campuspulse.controller;

import com.campuspulse.dto.ProfileForm;
import com.campuspulse.model.EventStatus;
import com.campuspulse.model.User;
import com.campuspulse.security.CurrentUser;
import com.campuspulse.service.ActivityService;
import com.campuspulse.service.EventService;
import com.campuspulse.service.RegistrationService;
import com.campuspulse.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Requirement 3b: each role has its OWN profile page
 * (templates student/profile.html, organizer/profile.html and admin/profile.html),
 * each showing different information. SecurityConfig makes sure a student cannot open /admin/profile.
 */
@Controller
public class ProfileController {

	private final UserService userService;
	private final EventService eventService;
	private final RegistrationService registrationService;
	private final ActivityService activityService;
	private final CurrentUser currentUser;

	public ProfileController(UserService userService, EventService eventService,
			RegistrationService registrationService, ActivityService activityService, CurrentUser currentUser) {
		this.userService = userService;
		this.eventService = eventService;
		this.registrationService = registrationService;
		this.activityService = activityService;
		this.currentUser = currentUser;
	}

	@GetMapping({"/student/profile", "/organizer/profile", "/admin/profile"})
	public String profile(Model model) {
		User me = currentUser.get();
		model.addAttribute("profileForm", ProfileForm.from(me));
		return showProfile(me, model);
	}

	@PostMapping({"/student/profile", "/organizer/profile", "/admin/profile"})
	public String updateProfile(@Valid @ModelAttribute("profileForm") ProfileForm form, BindingResult result,
			HttpSession session, Model model, RedirectAttributes redirect) {
		User me = currentUser.get();
		if (!result.hasFieldErrors("email") && userService.emailTakenByOther(form.getEmail(), me.getId())) {
			result.rejectValue("email", "taken", "That email address is already used by another account.");
		}
		if (result.hasErrors()) {
			return showProfile(me, model);
		}
		userService.updateProfile(me, form);
		session.setAttribute("userName", me.getFullName()); // keep the session copy up to date
		redirect.addFlashAttribute("success", "Your profile has been updated.");
		return "redirect:/" + me.getRole().name().toLowerCase() + "/profile";
	}

	/** Adds the numbers that are different for each role and picks the right template. */
	private String showProfile(User me, Model model) {
		model.addAttribute("me", me);
		model.addAttribute("historyCount", activityService.countFor(me));
		switch (me.getRole()) {
			case STUDENT -> {
				long active = registrationService.countActiveOf(me);
				long attended = registrationService.countAttendedOf(me);
				model.addAttribute("activeRegistrations", active);
				model.addAttribute("attended", attended);
				model.addAttribute("upcoming", registrationService.upcomingOf(me).size());
			}
			case ORGANIZER -> {
				long registrations = registrationService.countForOrganizer(me);
				model.addAttribute("eventsCreated", eventService.countOf(me));
				model.addAttribute("eventsApproved", eventService.countOf(me, EventStatus.APPROVED));
				model.addAttribute("eventsPending", eventService.countOf(me, EventStatus.PENDING));
				model.addAttribute("registrations", registrations);
				model.addAttribute("attendanceRate",
						RegistrationService.percent(registrationService.countAttendedForOrganizer(me), registrations));
			}
			case ADMIN -> {
				model.addAttribute("eventsDecided", eventService.countDecidedBy(me));
				model.addAttribute("totalUsers", userService.countAll());
				model.addAttribute("pendingEvents", eventService.countByStatus(EventStatus.PENDING));
			}
		}
		return me.getRole().name().toLowerCase() + "/profile";
	}
}
