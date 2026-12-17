package com.campuspulse.controller;

import com.campuspulse.security.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Runs before EVERY controller method and adds values that every page needs
 * (the logged-in user for the navigation bar, the colour theme from the cookie, ...).
 */
@ControllerAdvice
public class GlobalModelAdvice {

	private final CurrentUser currentUser;

	public GlobalModelAdvice(CurrentUser currentUser) {
		this.currentUser = currentUser;
	}

	@ModelAttribute
	public void addCommonAttributes(Model model, HttpServletRequest request,
			@CookieValue(name = ThemeController.THEME_COOKIE, defaultValue = "light") String theme) {
		model.addAttribute("theme", "dark".equals(theme) ? "dark" : "light");
		model.addAttribute("currentUser", currentUser.getOrNull());

		HttpSession session = request.getSession(false); // false = do not create a session for visitors
		model.addAttribute("loginTime", session == null ? null : session.getAttribute("loginTime"));
	}

	/** A picture bigger than the upload limit. */
	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public String uploadTooLarge(RedirectAttributes redirect) {
		redirect.addFlashAttribute("error", "The uploaded file is too large. Images must be 2 MB or smaller.");
		return "redirect:/organizer/events";
	}
}
