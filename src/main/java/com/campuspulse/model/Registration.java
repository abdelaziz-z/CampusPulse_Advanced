package com.campuspulse.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * A student's seat at an event. This is the "transaction" between a student and an event.
 * A student can register only once per event (unique student_id + event_id).
 */
@Entity
@Table(name = "registrations",
		uniqueConstraints = @UniqueConstraint(name = "uq_student_event", columnNames = {"student_id", "event_id"}))
public class Registration {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "student_id")
	private User student;

	@ManyToOne(optional = false)
	@JoinColumn(name = "event_id")
	private Event event;

	@Column(nullable = false)
	private LocalDateTime registeredAt;

	@Column(nullable = false)
	private boolean attended;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private RegistrationStatus status = RegistrationStatus.REGISTERED;

	/** Set to true after the background job emails the "event is tomorrow" reminder. */
	@Column(nullable = false)
	private boolean reminderSent;

	@PrePersist
	void onCreate() {
		if (registeredAt == null) {
			registeredAt = LocalDateTime.now();
		}
	}

	public Registration() {
	}

	public Registration(User student, Event event) {
		this.student = student;
		this.event = event;
	}

	public boolean isActive() {
		return status == RegistrationStatus.REGISTERED;
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public User getStudent() { return student; }
	public void setStudent(User student) { this.student = student; }
	public Event getEvent() { return event; }
	public void setEvent(Event event) { this.event = event; }
	public LocalDateTime getRegisteredAt() { return registeredAt; }
	public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
	public boolean isAttended() { return attended; }
	public void setAttended(boolean attended) { this.attended = attended; }
	public RegistrationStatus getStatus() { return status; }
	public void setStatus(RegistrationStatus status) { this.status = status; }
	public boolean isReminderSent() { return reminderSent; }
	public void setReminderSent(boolean reminderSent) { this.reminderSent = reminderSent; }
}
