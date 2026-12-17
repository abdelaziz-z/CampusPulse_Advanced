package com.campuspulse.controller;

import com.campuspulse.dto.FeedbackForm;
import com.campuspulse.exception.BusinessException;
import com.campuspulse.model.MessageType;
import com.campuspulse.model.User;
import com.campuspulse.security.CurrentUser;
import com.campuspulse.service.ActivityService;
import com.campuspulse.service.MessageService;
import com.campuspulse.service.RegistrationService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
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

/** Pages only STUDENTS can open (every URL starts with /student). */
@Controller
@RequestMapping("/student")
public class StudentController {

	private final RegistrationService registrationService;
	private final MessageService messageService;
	private final ActivityService activityService;
	private final CurrentUser currentUser;

	public StudentController(RegistrationService registrationService, MessageService messageService,
			ActivityService activityService, CurrentUser currentUser) {
		this.registrationService = registrationService;
		this.messageService = messageService;
		this.activityService = activityService;
		this.currentUser = currentUser;
	}

	/** The student's home page. */
	@GetMapping("/dashboard")
	public String dashboard(Model model) {
		User me = currentUser.get();
		var upcoming = registrationService.upcomingOf(me);
		model.addAttribute("totalRegistrations", registrationService.countActiveOf(me));
		model.addAttribute("upcomingCount", upcoming.size());
		model.addAttribute("attendedCount", registrationService.countAttendedOf(me));
		model.addAttribute("nextEvents", upcoming.stream().limit(5).toList());
		model.addAttribute("recentActivity", activityService.latestOf(me));
		return "student/dashboard";
	}

	@GetMapping("/registrations")
	public String registrations(Model model) {
		model.addAttribute("registrations", registrationService.allOf(currentUser.get()));
		model.addAttribute("today", LocalDate.now());
		return "student/registrations";
	}

	@PostMapping("/events/{id}/register")
	public String register(@PathVariable("id") Long eventId, RedirectAttributes redirect) {
		try {
			registrationService.register(currentUser.get(), eventId);
			redirect.addFlashAttribute("success", "You are registered! A confirmation email is on its way.");
		} catch (BusinessException ex) {
			redirect.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/events/" + eventId;
	}

	@PostMapping("/events/{id}/cancel")
	public String cancel(@PathVariable("id") Long eventId,
			@RequestParam(name = "from", defaultValue = "details") String from,
			RedirectAttributes redirect) {
		try {
			registrationService.cancel(currentUser.get(), eventId);
			redirect.addFlashAttribute("success", "Your registration was cancelled and the seat has been released.");
		} catch (BusinessException ex) {
			redirect.addFlashAttribute("error", ex.getMessage());
		}
		return "registrations".equals(from) ? "redirect:/student/registrations" : "redirect:/events/" + eventId;
	}

	@GetMapping("/feedback")
	public String feedbackPage(Model model) {
		model.addAttribute("feedbackForm", new FeedbackForm());
		return showFeedback(model);
	}

	@PostMapping("/feedback")
	public String sendFeedback(@Valid @ModelAttribute("feedbackForm") FeedbackForm form, BindingResult result,
			Model model, RedirectAttributes redirect) {
		if (form.getType() == MessageType.CONTACT) {
			result.rejectValue("type", "invalid", "Please choose a message type.");
		}
		if (result.hasErrors()) {
			return showFeedback(model);
		}
		messageService.saveFeedback(currentUser.get(), form);
		redirect.addFlashAttribute("success", "Thank you! Your " + form.getType().getLabel().toLowerCase() + " has been submitted.");
		return "redirect:/student/feedback";
	}

	private String showFeedback(Model model) {
		model.addAttribute("types", List.of(MessageType.FEEDBACK, MessageType.SUGGESTION, MessageType.COMPLAINT));
		model.addAttribute("mine", messageService.recentFeedbackOf(currentUser.get()));
		return "student/feedback";
	}
}
