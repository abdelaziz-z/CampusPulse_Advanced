package com.campuspulse.controller;

import com.campuspulse.dto.RegisterForm;
import com.campuspulse.security.CurrentUser;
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
 * Sign up and the login PAGE.
 * Note: checking the password after "Login" is clicked is done by Spring Security (see SecurityConfig),
 * so there is no @PostMapping("/login") here.
 */
@Controller
public class AuthController {

	private final UserService userService;
	private final CurrentUser currentUser;

	public AuthController(UserService userService, CurrentUser currentUser) {
		this.userService = userService;
		this.currentUser = currentUser;
	}

	@GetMapping("/login")
	public String loginPage(HttpSession session, Model model) {
		if (currentUser.getOrNull() != null) {
			return "redirect:/dashboard"; // already logged in
		}
		// the email typed in the last failed attempt (saved by LoginFailureHandler)
		Object lastEmail = session.getAttribute("lastEmail");
		model.addAttribute("lastEmail", lastEmail == null ? "" : lastEmail);
		session.removeAttribute("lastEmail");
		return "auth/login";
	}

	@GetMapping("/register")
	public String registerPage(Model model) {
		if (currentUser.getOrNull() != null) {
			return "redirect:/dashboard";
		}
		model.addAttribute("registerForm", new RegisterForm());
		return "auth/register";
	}

	@PostMapping("/register")
	public String register(@Valid @ModelAttribute("registerForm") RegisterForm form, BindingResult result,
			RedirectAttributes redirect) {
		// rules that annotations cannot express
		if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
			result.rejectValue("confirmPassword", "mismatch", "Passwords do not match.");
		}
		if (!result.hasFieldErrors("email") && userService.emailTaken(form.getEmail())) {
			result.rejectValue("email", "taken", "An account with this email already exists.");
		}
		if (result.hasErrors()) {
			return "auth/register";
		}

		userService.registerStudent(form);
		redirect.addFlashAttribute("success", "Your account is ready. Please log in.");
		return "redirect:/login";
	}
}
