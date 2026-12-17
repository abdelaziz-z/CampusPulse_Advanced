package com.campuspulse.controller;

import com.campuspulse.model.Event;
import com.campuspulse.model.Registration;
import com.campuspulse.model.Role;
import com.campuspulse.model.User;
import com.campuspulse.security.CurrentUser;
import com.campuspulse.service.EventService;
import com.campuspulse.service.RegistrationService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/** Public event list and event details page. */
@Controller
public class EventController {

	/** Cookie that remembers the last events you looked at (shown on the home page). */
	public static final String RECENT_COOKIE = "cp_recent";
	private static final int MAX_RECENT = 3;

	private final EventService eventService;
	private final RegistrationService registrationService;
	private final CurrentUser currentUser;

	public EventController(EventService eventService, RegistrationService registrationService, CurrentUser currentUser) {
		this.eventService = eventService;
		this.registrationService = registrationService;
		this.currentUser = currentUser;
	}

	@GetMapping("/events")
	public String list(@RequestParam(name = "q", required = false) String q,
			@RequestParam(name = "category", required = false) Long category,
			Model model) {
		model.addAttribute("events", eventService.upcoming(q, category));
		model.addAttribute("categories", eventService.categories());
		model.addAttribute("q", q == null ? "" : q.trim());
		model.addAttribute("category", category == null ? 0L : category);
		return "events/list";
	}

	@GetMapping("/events/{id}")
	public String details(@PathVariable("id") Long id,
			@CookieValue(name = RECENT_COOKIE, defaultValue = "") String recentCookie,
			HttpServletResponse response, Model model) {
		User me = currentUser.getOrNull();
		Event event = eventService.getVisible(id, me);

		Registration myRegistration = null;
		if (me != null && me.getRole() == Role.STUDENT) {
			myRegistration = registrationService.find(me, event).orElse(null);
		}
		model.addAttribute("event", event);
		model.addAttribute("isRegistered", myRegistration != null && myRegistration.isActive());

		if (event.isApproved()) {
			rememberRecentlyViewed(event.getId(), recentCookie, response);
		}
		return "events/details";
	}

	/** Cookie value looks like "7-2-5": newest first, at most 3 ids. */
	private void rememberRecentlyViewed(Long id, String cookieValue, HttpServletResponse response) {
		List<Long> ids = new ArrayList<>(parseRecent(cookieValue));
		ids.remove(id);
		ids.add(0, id);
		String value = ids.stream().limit(MAX_RECENT).map(String::valueOf).collect(Collectors.joining("-"));

		Cookie cookie = new Cookie(RECENT_COOKIE, value);
		cookie.setPath("/");
		cookie.setMaxAge(30 * 24 * 60 * 60); // 30 days
		cookie.setHttpOnly(true);
		response.addCookie(cookie);
	}

	static List<Long> parseRecent(String cookieValue) {
		List<Long> ids = new ArrayList<>();
		if (cookieValue == null) {
			return ids;
		}
		for (String part : cookieValue.split("-")) {
			try {
				Long id = Long.parseLong(part.trim());
				if (!ids.contains(id) && ids.size() < MAX_RECENT) {
					ids.add(id);
				}
			} catch (NumberFormatException ignored) {
				// skip anything that is not a number
			}
		}
		return ids;
	}
}
