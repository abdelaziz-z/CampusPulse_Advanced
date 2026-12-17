package com.campuspulse.dto;

import com.campuspulse.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The "edit my profile" form (same for every role). */
public class ProfileForm {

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

	/** Fills the form with the user's current values. */
	public static ProfileForm from(User user) {
		ProfileForm form = new ProfileForm();
		form.setFullName(user.getFullName());
		form.setEmail(user.getEmail());
		form.setDepartment(user.getDepartment());
		return form;
	}

	public String getFullName() { return fullName; }
	public void setFullName(String fullName) { this.fullName = fullName; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getDepartment() { return department; }
	public void setDepartment(String department) { this.department = department; }
}
