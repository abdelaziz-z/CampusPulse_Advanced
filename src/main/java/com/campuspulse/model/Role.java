package com.campuspulse.model;

/** The three kinds of users. Each one has its own pages and permissions. */
public enum Role {
	STUDENT("Student"),
	ORGANIZER("Organizer"),
	ADMIN("Admin");

	private final String label;

	Role(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

	/** Where this role lands after logging in. */
	public String getHomeUrl() {
		return "/" + name().toLowerCase() + "/dashboard";
	}
}
