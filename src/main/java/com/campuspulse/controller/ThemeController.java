package com.campuspulse.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import java.net.URI;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * BONUS 3: Cookie handling.
 * The Dark / Light button calls /theme. We READ the old value with @CookieValue,
 * then WRITE the new value back to the browser with response.addCookie(...).
 * The browser keeps it for one year, so the site remembers your choice.
 */
@Controller
public class ThemeController {

	public static final String THEME_COOKIE = "cp_theme";

	@GetMapping("/theme")
	public String toggleTheme(@CookieValue(name = THEME_COOKIE, defaultValue = "light") String current,
			@RequestHeader(name = "Referer", required = false) String referer,
			HttpServletResponse response) {
		String next = "dark".equals(current) ? "light" : "dark";

		Cookie cookie = new Cookie(THEME_COOKIE, next);
		cookie.setPath("/");
		cookie.setMaxAge(365 * 24 * 60 * 60); // one year, in seconds
		cookie.setHttpOnly(true);
		response.addCookie(cookie);

		return "redirect:" + samePageAs(referer);
	}

	/** Go back to the page the user was on (only paths on our own site, never another website). */
	static String samePageAs(String referer) {
		if (referer == null) {
			return "/";
		}
		try {
			URI uri = URI.create(referer);
			String path = uri.getRawPath();
			if (path == null || !path.startsWith("/") || path.startsWith("//")) {
				return "/";
			}
			return uri.getRawQuery() == null ? path : path + "?" + uri.getRawQuery();
		} catch (IllegalArgumentException ex) {
			return "/";
		}
	}
}
