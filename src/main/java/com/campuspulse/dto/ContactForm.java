package com.campuspulse.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ContactForm {

	@NotBlank(message = "Please enter your name.")
	@Size(min = 2, max = 120, message = "Name must be 2-120 characters.")
	private String name;

	@NotBlank(message = "Please enter your email.")
	@Email(message = "Please enter a valid email address.")
	@Size(max = 150, message = "Email is too long.")
	private String email;

	@NotBlank(message = "Please add a subject.")
	@Size(max = 200, message = "Subject must be at most 200 characters.")
	private String subject;

	@NotBlank(message = "Please write a message.")
	@Size(min = 10, max = 3000, message = "Your message must be between 10 and 3000 characters.")
	private String message;

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getSubject() { return subject; }
	public void setSubject(String subject) { this.subject = subject; }
	public String getMessage() { return message; }
	public void setMessage(String message) { this.message = message; }
}
