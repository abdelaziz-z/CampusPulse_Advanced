package com.campuspulse.controller;

import com.campuspulse.dto.UserEditForm;
import com.campuspulse.exception.BusinessException;
import com.campuspulse.exception.NotFoundException;
import com.campuspulse.model.ActivityType;
import com.campuspulse.model.EventStatus;
import com.campuspulse.model.Role;
import com.campuspulse.model.User;
import com.campuspulse.security.CurrentUser;
import com.campuspulse.service.ActivityService;
import com.campuspulse.service.EventService;
import com.campuspulse.service.MessageService;
import com.campuspulse.service.RegistrationService;
import com.campuspulse.service.ReminderService;
import com.campuspulse.service.ReportService;
import com.campuspulse.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

/** Pages only ADMINS can open (every URL starts with /admin). */
@Controller
@RequestMapping("/admin")
public class AdminController {

	private static final List<String> EVENT_FILTERS = List.of("pending", "approved", "rejected", "all");

	private final UserService userService;
	private final EventService eventService;
	private final RegistrationService registrationService;
	private final MessageService messageService;
	private final ActivityService activityService;
	private final ReportService reportService;
	private final ReminderService reminderService;
	private final CurrentUser currentUser;

	public AdminController(UserService userService, EventService eventService,
			RegistrationService registrationService, MessageService messageService,
			ActivityService activityService, ReportService reportService, ReminderService reminderService,
			CurrentUser currentUser) {
		this.userService = userService;
		this.eventService = eventService;
		this.registrationService = registrationService;
		this.messageService = messageService;
		this.activityService = activityService;
		this.reportService = reportService;
		this.reminderService = reminderService;
		this.currentUser = currentUser;
	}

	/** The admin's home page: live numbers from the database. */
	@GetMapping("/dashboard")
	public String dashboard(Model model) {
		long registrations = registrationService.countActive();
		long attended = registrationService.countAttended();
		model.addAttribute("totalUsers", userService.countAll());
		model.addAttribute("students", userService.countByRole(Role.STUDENT));
		model.addAttribute("organizers", userService.countByRole(Role.ORGANIZER));
		model.addAttribute("totalEvents", eventService.countAll());
		model.addAttribute("pendingCount", eventService.countByStatus(EventStatus.PENDING));
		model.addAttribute("registrations", registrations);
		model.addAttribute("attended", attended);
		model.addAttribute("attendanceRate", RegistrationService.percent(attended, registrations));
		model.addAttribute("pendingList", eventService.latestPending());
		model.addAttribute("messageCount", messageService.countAll());
		model.addAttribute("messages", messageService.latest());
		model.addAttribute("recentActivity", activityService.latestForEveryone());
		return "admin/dashboard";
	}

	// ---------------- approve events ----------------

	@GetMapping("/events")
	public String events(@RequestParam(name = "status", defaultValue = "pending") String status, Model model) {
		String filter = EVENT_FILTERS.contains(status) ? status : "pending";
		model.addAttribute("filter", filter);
		model.addAttribute("events", eventService.forAdmin(filter));
		model.addAttribute("counts", eventService.statusCounts());
		return "admin/events";
	}

	@PostMapping("/events/{id}/status")
	public String changeStatus(@PathVariable("id") Long id, @RequestParam("action") String action,
			@RequestParam(name = "back", defaultValue = "pending") String back, RedirectAttributes redirect) {
		try {
			redirect.addFlashAttribute("success", eventService.changeStatus(currentUser.get(), id, action));
		} catch (BusinessException | NotFoundException ex) {
			redirect.addFlashAttribute("warning", ex.getMessage());
		}
		return "redirect:/admin/events?status=" + (EVENT_FILTERS.contains(back) ? back : "pending");
	}

	// ---------------- manage users ----------------

	@GetMapping("/users")
	public String users(@RequestParam(name = "q", required = false) String q,
			@RequestParam(name = "edit", required = false) Long editId, Model model) {
		if (editId != null) {
			User editing = userService.get(editId);
			model.addAttribute("editing", editing);
			model.addAttribute("userEditForm", UserEditForm.from(editing));
		}
		return showUsers(q, model);
	}

	@PostMapping("/users/{id}/edit")
	public String saveUser(@PathVariable("id") Long id, @Valid @ModelAttribute("userEditForm") UserEditForm form,
			BindingResult result, Model model, RedirectAttributes redirect) {
		User admin = currentUser.get();
		User target = userService.get(id);
		if (target.getId().equals(admin.getId()) && form.getRole() != Role.ADMIN) {
			result.rejectValue("role", "self", "You cannot remove your own admin role.");
		}
		if (!result.hasFieldErrors("email") && userService.emailTakenByOther(form.getEmail(), id)) {
			result.rejectValue("email", "taken", "That email is already used by another account.");
		}
		if (result.hasErrors()) {
			model.addAttribute("editing", target);
			return showUsers(null, model);
		}
		userService.adminUpdate(admin, target, form);
		redirect.addFlashAttribute("success", "User " + target.getFullName() + " updated.");
		return "redirect:/admin/users";
	}

	@PostMapping("/users/{id}/toggle")
	public String toggleUser(@PathVariable("id") Long id, @RequestParam(name = "q", required = false) String q,
			RedirectAttributes redirect) {
		User admin = currentUser.get();
		User target = userService.get(id);
		if (target.getId().equals(admin.getId())) {
			redirect.addFlashAttribute("error", "You cannot deactivate your own account.");
		} else {
			boolean active = userService.toggleActive(admin, target);
			redirect.addFlashAttribute("success", target.getFullName() + (active ? " was activated." : " was deactivated."));
		}
		String back = UriComponentsBuilder.fromPath("/admin/users")
				.queryParamIfPresent("q", Optional.ofNullable(q).filter(s -> !s.isBlank()))
				.encode().build().toUriString();
		return "redirect:" + back;
	}

	private String showUsers(String q, Model model) {
		model.addAttribute("q", q == null ? "" : q.trim());
		model.addAttribute("users", userService.search(q));
		model.addAttribute("roles", Role.values());
		return "admin/users";
	}

	// ---------------- reports ----------------

	@GetMapping("/reports")
	public String reports(Model model) {
		Map<EventStatus, Long> counts = eventService.statusCounts();
		long registered = registrationService.countActive();
		long cancelled = registrationService.countCancelled();
		long attended = registrationService.countAttended();
		long maxStatus = Math.max(1, counts.values().stream().mapToLong(Long::longValue).max().orElse(1));
		long maxRegs = Math.max(1, Math.max(registered, cancelled));

		model.addAttribute("counts", counts);
		model.addAttribute("totalEvents", eventService.countAll());
		model.addAttribute("maxStatus", maxStatus);
		model.addAttribute("registered", registered);
		model.addAttribute("cancelled", cancelled);
		model.addAttribute("maxRegs", maxRegs);
		model.addAttribute("attended", attended);
		model.addAttribute("attendanceRate", RegistrationService.percent(attended, registered));
		model.addAttribute("byCategory", reportService.registrationsByCategory());
		model.addAttribute("perEvent", reportService.perEvent());
		return "admin/reports";
	}

	/** Runs the "event is tomorrow" reminder job right now instead of waiting for 08:00. */
	@PostMapping("/reminders")
	public String sendReminders(RedirectAttributes redirect) {
		int sent = reminderService.sendRemindersForTomorrow();
		activityService.log(currentUser.get(), ActivityType.REMINDERS_SENT,
				"Sent " + sent + " reminder email(s) for tomorrow's events");
		redirect.addFlashAttribute("success", sent == 0
				? "No reminders to send: everyone registered for tomorrow's events was already reminded."
				: sent + " reminder email(s) are being sent in the background.");
		return "redirect:/admin/reports";
	}

	// ---------------- activity log (everyone's history) ----------------

	@GetMapping("/activity")
	public String activity(@RequestParam(name = "type", required = false) ActivityType type,
			@RequestParam(name = "q", required = false) String q,
			@RequestParam(name = "page", defaultValue = "0") int page, Model model) {
		model.addAttribute("logs", activityService.search(type, q, page));
		model.addAttribute("types", ActivityType.values());
		model.addAttribute("type", type);
		model.addAttribute("q", q == null ? "" : q.trim());
		return "admin/activity";
	}
}
