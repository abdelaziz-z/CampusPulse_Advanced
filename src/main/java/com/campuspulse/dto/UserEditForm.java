package com.campuspulse.dto;

import com.campuspulse.model.Role;
import com.campuspulse.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Form an admin uses to edit any user (including changing the role). */
public class UserEditForm {

	@NotBlank(message = "Please enter the full name.")
	@Size(min = 2, max = 120, message = "Name must be 2-120 characters.")
	private String fullName;

	@NotBlank(message = "Please enter the email.")
	@Email(message = "Enter a valid email address.")
	@Size(max = 150, message = "Email is too long.")
	private String email;

	@Size(max = 120, message = "Department is too long.")
	private String department;

	@NotNull(message = "Please choose a role.")
	private Role role;

	public static UserEditForm from(User user) {
		UserEditForm form = new UserEditForm();
		form.setFullName(user.getFullName());
		form.setEmail(user.getEmail());
		form.setDepartment(user.getDepartment());
		form.setRole(user.getRole());
		return form;
	}

	public String getFullName() { return fullName; }
	public void setFullName(String fullName) { this.fullName = fullName; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getDepartment() { return department; }
	public void setDepartment(String department) { this.department = department; }
	public Role getRole() { return role; }
	public void setRole(Role role) { this.role = role; }
}
