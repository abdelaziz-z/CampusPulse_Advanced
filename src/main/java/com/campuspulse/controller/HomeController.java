package com.campuspulse.controller;

import com.campuspulse.dto.ContactForm;
import com.campuspulse.model.Event;
import com.campuspulse.model.User;
import com.campuspulse.security.CurrentUser;
import com.campuspulse.service.EventService;
import com.campuspulse.service.MessageService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Public pages: home, about, contact, plus the /dashboard shortcut. */
@Controller
public class HomeController {

	private final EventService eventService;
	private final MessageService messageService;
	private final CurrentUser currentUser;

	public HomeController(EventService eventService, MessageService messageService, CurrentUser currentUser) {
		this.eventService = eventService;
		this.messageService = messageService;
		this.currentUser = currentUser;
	}

	@GetMapping("/")
	public String home(@CookieValue(name = EventController.RECENT_COOKIE, defaultValue = "") String recentCookie,
			Model model) {
		List<Event> upcoming = eventService.upcoming(null, null);
		Optional<Event> featured = eventService.featured(upcoming);

		model.addAttribute("featured", featured.orElse(null));
		model.addAttribute("upcoming", upcoming.stream()
				.filter(e -> featured.isEmpty() || !e.getId().equals(featured.get().getId()))
				.limit(6)
				.toList());
		model.addAttribute("categories", eventService.categories());
		model.addAttribute("recentlyViewed", eventService.approvedInOrder(EventController.parseRecent(recentCookie)));
		return "index";
	}

	@GetMapping("/about")
	public String about() {
		return "about";
	}

	/** Sends each role to its own home page. */
	@GetMapping("/dashboard")
	public String dashboard() {
		return "redirect:" + currentUser.get().getRole().getHomeUrl();
	}

	@GetMapping("/access-denied")
	public String accessDenied() {
		return "error/access-denied";
	}

	@GetMapping("/contact")
	public String contactForm(Model model) {
		ContactForm form = new ContactForm();
		User me = currentUser.getOrNull();
		if (me != null) {
			form.setName(me.getFullName());
			form.setEmail(me.getEmail());
		}
		model.addAttribute("contactForm", form);
		return "contact";
	}

	/** @Valid checks the annotations in ContactForm; any problems end up in BindingResult. */
	@PostMapping("/contact")
	public String sendContact(@Valid @ModelAttribute("contactForm") ContactForm form, BindingResult result,
			RedirectAttributes redirect) {
		if (result.hasErrors()) {
			return "contact"; // show the same page again with the error messages
		}
		messageService.saveContact(form, currentUser.getOrNull());
		redirect.addFlashAttribute("success", "Thanks, your message was sent.");
		return "redirect:/contact";
	}
}
