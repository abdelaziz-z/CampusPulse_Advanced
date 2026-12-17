package com.campuspulse.model;

public enum MessageType {
	CONTACT("Contact"),
	FEEDBACK("Feedback"),
	SUGGESTION("Suggestion"),
	COMPLAINT("Complaint");

	private final String label;

	MessageType(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}
}
