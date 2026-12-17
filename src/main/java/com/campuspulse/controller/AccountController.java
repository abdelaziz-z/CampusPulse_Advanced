package com.campuspulse.controller;

import com.campuspulse.dto.PasswordForm;
import com.campuspulse.model.User;
import com.campuspulse.security.CurrentUser;
import com.campuspulse.service.ActivityService;
import com.campuspulse.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Pages every logged-in user has: change password and "My History". */
@Controller
@RequestMapping("/account")
public class AccountController {

	private final UserService userService;
	private final ActivityService activityService;
	private final CurrentUser currentUser;

	public AccountController(UserService userService, ActivityService activityService, CurrentUser currentUser) {
		this.userService = userService;
		this.activityService = activityService;
		this.currentUser = currentUser;
	}

	@GetMapping("/password")
	public String passwordPage(Model model) {
		model.addAttribute("passwordForm", new PasswordForm());
		return "account/password";
	}

	@PostMapping("/password")
	public String changePassword(@Valid @ModelAttribute("passwordForm") PasswordForm form, BindingResult result,
			HttpServletRequest request, RedirectAttributes redirect) {
		User me = currentUser.get();
		if (!result.hasFieldErrors("currentPassword") && !userService.passwordMatches(me, form.getCurrentPassword())) {
			result.rejectValue("currentPassword", "wrong", "Your current password is incorrect.");
		}
		if (form.getNewPassword() != null && !form.getNewPassword().equals(form.getConfirmPassword())) {
			result.rejectValue("confirmPassword", "mismatch", "The new passwords do not match.");
		}
		if (!result.hasErrors() && form.getNewPassword().equals(form.getCurrentPassword())) {
			result.rejectValue("newPassword", "same", "Choose a new password that is different from the current one.");
		}
		if (result.hasErrors()) {
			return "account/password";
		}

		userService.changePassword(me, form.getNewPassword());
		request.changeSessionId(); // new session id after a security change
		redirect.addFlashAttribute("success", "Your password has been changed.");
		return "redirect:/account/password";
	}

	/** Requirement 5: the user's own history of operations, 15 per page. */
	@GetMapping("/history")
	public String history(@RequestParam(name = "page", defaultValue = "0") int page, Model model) {
		User me = currentUser.get();
		model.addAttribute("logs", activityService.historyOf(me, page));
		return "account/history";
	}
}
