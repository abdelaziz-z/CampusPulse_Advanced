package com.campuspulse.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** A contact message (anyone) or feedback / suggestion / complaint (students). */
@Entity
@Table(name = "messages")
public class Message {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Empty when a visitor who is not logged in uses the contact form. */
	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private MessageType type = MessageType.CONTACT;

	@Column(nullable = false, length = 120)
	private String name;

	@Column(nullable = false, length = 150)
	private String email;

	@Column(nullable = false, length = 200)
	private String subject;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String message;

	@Column(nullable = false)
	private LocalDateTime sentAt;

	@PrePersist
	void onCreate() {
		if (sentAt == null) {
			sentAt = LocalDateTime.now();
		}
	}

	public Message() {
	}

	public Message(User user, MessageType type, String name, String email, String subject, String message) {
		this.user = user;
		this.type = type;
		this.name = name;
		this.email = email;
		this.subject = subject;
		this.message = message;
	}

	public String shortMessage(int max) {
		if (message == null || message.length() <= max) {
			return message;
		}
		return message.substring(0, max).trim() + "...";
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public User getUser() { return user; }
	public void setUser(User user) { this.user = user; }
	public MessageType getType() { return type; }
	public void setType(MessageType type) { this.type = type; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getSubject() { return subject; }
	public void setSubject(String subject) { this.subject = subject; }
	public String getMessage() { return message; }
	public void setMessage(String message) { this.message = message; }
	public LocalDateTime getSentAt() { return sentAt; }
	public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
}
