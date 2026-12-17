package com.campuspulse.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Data typed into the Sign Up form. The annotations are the validation rules. */
public class RegisterForm {

	@NotBlank(message = "Please enter your full name.")
	@Size(min = 2, max = 120, message = "Full name must be 2-120 characters.")
	private String fullName;

	@NotBlank(message = "Please enter your email.")
	@Email(message = "Please enter a valid email address.")
	@Size(max = 150, message = "Email is too long.")
	private String email;

	@NotBlank(message = "Please enter your department.")
	@Size(max = 120, message = "Department is too long.")
	private String department;

	@NotBlank(message = "Please choose a password.")
	@Size(min = 8, max = 100, message = "Password must be at least 8 characters long.")
	private String password;

	@NotBlank(message = "Please confirm your password.")
	private String confirmPassword;

	public String getFullName() { return fullName; }
	public void setFullName(String fullName) { this.fullName = fullName; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getDepartment() { return department; }
	public void setDepartment(String department) { this.department = department; }
	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }
	public String getConfirmPassword() { return confirmPassword; }
	public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
