package com.campuspulse.model;

/** An event is only shown to the public after an admin approves it. */
public enum EventStatus {
	PENDING("Pending", "warning text-dark"),
	APPROVED("Approved", "success"),
	REJECTED("Rejected", "danger");

	private final String label;
	private final String badge;

	EventStatus(String label, String badge) {
		this.label = label;
		this.badge = badge;
	}

	public String getLabel() {
		return label;
	}

	/** Bootstrap colour used for the status badge. */
	public String getBadge() {
		return badge;
	}
}
