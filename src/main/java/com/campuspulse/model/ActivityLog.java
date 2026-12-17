package com.campuspulse.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * One line of history: WHO did WHAT and WHEN.
 * Requirement 5 ("keep track of operations/transactions history") is built on this table.
 */
@Entity
@Table(name = "activity_log", indexes = @Index(name = "idx_activity_user_time", columnList = "user_id, created_at"))
public class ActivityLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "user_id")
	private User user;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private ActivityType action;

	@Column(nullable = false, length = 500)
	private String details;

	@Column(nullable = false)
	private LocalDateTime createdAt;

	@PrePersist
	void onCreate() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
	}

	public ActivityLog() {
	}

	public ActivityLog(User user, ActivityType action, String details) {
		this.user = user;
		this.action = action;
		this.details = details;
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public User getUser() { return user; }
	public void setUser(User user) { this.user = user; }
	public ActivityType getAction() { return action; }
	public void setAction(ActivityType action) { this.action = action; }
	public String getDetails() { return details; }
	public void setDetails(String details) { this.details = details; }
	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
