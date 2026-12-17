package com.campuspulse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PasswordForm {

	@NotBlank(message = "Please enter your current password.")
	private String currentPassword;

	@NotBlank(message = "Please enter a new password.")
	@Size(min = 8, max = 100, message = "The new password must be at least 8 characters long.")
	private String newPassword;

	@NotBlank(message = "Please confirm the new password.")
	private String confirmPassword;

	public String getCurrentPassword() { return currentPassword; }
	public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }
	public String getNewPassword() { return newPassword; }
	public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
	public String getConfirmPassword() { return confirmPassword; }
	public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
