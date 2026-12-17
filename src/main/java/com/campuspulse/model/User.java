package com.campuspulse.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * A person who can log in: a student, an organizer or an admin.
 * JPA turns this class into the "users" table automatically.
 */
@Entity
@Table(name = "users")
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 120)
	private String fullName;

	@Column(nullable = false, unique = true, length = 150)
	private String email;

	/** We never store the real password, only its BCrypt hash. */
	@Column(nullable = false)
	private String passwordHash;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Role role = Role.STUDENT;

	@Column(length = 120)
	private String department;

	/** An admin can deactivate an account; it then cannot log in. */
	@Column(nullable = false)
	private boolean active = true;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	/** Runs automatically just before the row is inserted. */
	@PrePersist
	void onCreate() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
	}

	public User() {
	}

	public User(String fullName, String email, String passwordHash, Role role, String department) {
		this.fullName = fullName;
		this.email = email;
		this.passwordHash = passwordHash;
		this.role = role;
		this.department = department;
	}

	/** "Sara Ahmed" becomes "Sara". */
	public String getFirstName() {
		return fullName == null ? "" : fullName.trim().split("\\s+")[0];
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getFullName() { return fullName; }
	public void setFullName(String fullName) { this.fullName = fullName; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getPasswordHash() { return passwordHash; }
	public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
	public Role getRole() { return role; }
	public void setRole(Role role) { this.role = role; }
	public String getDepartment() { return department; }
	public void setDepartment(String department) { this.department = department; }
	public boolean isActive() { return active; }
	public void setActive(boolean active) { this.active = active; }
	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
