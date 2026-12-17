package com.campuspulse.config;

import com.campuspulse.security.ActiveUserInterceptor;
import com.campuspulse.service.FileStorageService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Spring MVC settings. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

	private final ActiveUserInterceptor activeUserInterceptor;
	private final FileStorageService fileStorageService;

	public WebConfig(ActiveUserInterceptor activeUserInterceptor, FileStorageService fileStorageService) {
		this.activeUserInterceptor = activeUserInterceptor;
		this.fileStorageService = fileStorageService;
	}

	/** Uploaded pictures are saved in the "uploads" folder and shown at /uploads/<file name>. */
	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		String location = fileStorageService.getUploadDir().toUri().toString();
		if (!location.endsWith("/")) {
			location += "/"; // a folder location must end with a slash
		}
		registry.addResourceHandler("/uploads/**").addResourceLocations(location);
	}

	/** Check on every page that the logged-in account is still active. */
	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(activeUserInterceptor)
				.excludePathPatterns("/css/**", "/js/**", "/uploads/**", "/error", "/favicon.ico");
	}
}
