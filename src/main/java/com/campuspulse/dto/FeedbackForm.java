package com.campuspulse.dto;

import com.campuspulse.model.MessageType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class FeedbackForm {

	@NotNull(message = "Please choose a message type.")
	private MessageType type = MessageType.FEEDBACK;

	@NotBlank(message = "Please add a subject.")
	@Size(max = 200, message = "Subject must be at most 200 characters.")
	private String subject;

	@NotBlank(message = "Please write a message.")
	@Size(min = 10, max = 3000, message = "Your message must be between 10 and 3000 characters.")
	private String message;

	public MessageType getType() { return type; }
	public void setType(MessageType type) { this.type = type; }
	public String getSubject() { return subject; }
	public void setSubject(String subject) { this.subject = subject; }
	public String getMessage() { return message; }
	public void setMessage(String message) { this.message = message; }
}
