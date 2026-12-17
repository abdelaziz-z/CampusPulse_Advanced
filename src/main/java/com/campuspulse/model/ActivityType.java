package com.campuspulse.model;

/**
 * Every operation we save in the history table (activity_log).
 * The badge is the Bootstrap colour used on the history pages.
 */
public enum ActivityType {
	ACCOUNT_CREATED("Account created", "success"),
	LOGIN("Logged in", "secondary"),
	LOGIN_FAILED("Failed login", "danger"),
	LOGOUT("Logged out", "secondary"),
	PROFILE_UPDATED("Profile updated", "info"),
	PASSWORD_CHANGED("Password changed", "info"),
	EVENT_REGISTERED("Registered for event", "primary"),
	EVENT_CANCELLED("Cancelled registration", "warning"),
	EVENT_CREATED("Event created", "primary"),
	EVENT_UPDATED("Event updated", "info"),
	EVENT_DELETED("Event deleted", "danger"),
	EVENT_APPROVED("Event approved", "success"),
	EVENT_REJECTED("Event rejected", "danger"),
	EVENT_RESET("Event set to pending", "warning"),
	ATTENDANCE_MARKED("Attendance marked", "success"),
	ATTENDANCE_REMOVED("Attendance removed", "warning"),
	FEEDBACK_SENT("Feedback sent", "info"),
	CONTACT_SENT("Contact message sent", "info"),
	USER_UPDATED("User edited", "info"),
	USER_ACTIVATED("User activated", "success"),
	USER_DEACTIVATED("User deactivated", "danger"),
	REMINDERS_SENT("Reminders sent", "primary");

	private final String label;
	private final String badge;

	ActivityType(String label, String badge) {
		this.label = label;
		this.badge = badge;
	}

	public String getLabel() {
		return label;
	}

	public String getBadge() {
		return badge;
	}
}
