package com.campuspulse.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * An event created by an organizer.
 * It starts as PENDING and becomes visible to students once an admin APPROVES it.
 */
@Entity
@Table(name = "events")
public class Event {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Many events belong to one organizer (foreign key organizer_id). */
	@ManyToOne(optional = false)
	@JoinColumn(name = "organizer_id")
	private User organizer;

	@ManyToOne(optional = false)
	@JoinColumn(name = "category_id")
	private Category category;

	/** The admin who approved or rejected the event (empty while pending). */
	@ManyToOne
	@JoinColumn(name = "approved_by")
	private User approvedBy;

	@Column(nullable = false, length = 160)
	private String title;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String description;

	@Column(nullable = false, length = 160)
	private String location;

	@Column(nullable = false)
	private LocalDate eventDate;

	@Column(nullable = false)
	private LocalTime startTime;

	@Column(nullable = false)
	private LocalTime endTime;

	@Column(nullable = false)
	private int capacity;

	/** File name of the uploaded picture (optional). */
	private String image;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private EventStatus status = EventStatus.PENDING;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	/** One event has many registrations (the other side of Registration.event). */
	@OneToMany(mappedBy = "event")
	private List<Registration> registrations = new ArrayList<>();

	@PrePersist
	void onCreate() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
	}

	// ----- small helper methods used by the pages -----

	/** Number of students currently registered (cancelled ones do not count). */
	public long getTakenSeats() {
		return registrations.stream().filter(Registration::isActive).count();
	}

	public long getSeatsLeft() {
		return Math.max(0, capacity - getTakenSeats());
	}

	public long getAttendedCount() {
		return registrations.stream().filter(r -> r.isActive() && r.isAttended()).count();
	}

	public boolean isFull() {
		return getSeatsLeft() == 0;
	}

	public boolean isPast() {
		return eventDate != null && eventDate.isBefore(LocalDate.now());
	}

	public boolean isApproved() {
		return status == EventStatus.APPROVED;
	}

	/** Shortened description for cards, e.g. the first 100 characters. */
	public String shortDescription(int max) {
		if (description == null || description.length() <= max) {
			return description;
		}
		return description.substring(0, max).trim() + "...";
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public User getOrganizer() { return organizer; }
	public void setOrganizer(User organizer) { this.organizer = organizer; }
	public Category getCategory() { return category; }
	public void setCategory(Category category) { this.category = category; }
	public User getApprovedBy() { return approvedBy; }
	public void setApprovedBy(User approvedBy) { this.approvedBy = approvedBy; }
	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }
	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }
	public String getLocation() { return location; }
	public void setLocation(String location) { this.location = location; }
	public LocalDate getEventDate() { return eventDate; }
	public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }
	public LocalTime getStartTime() { return startTime; }
	public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
	public LocalTime getEndTime() { return endTime; }
	public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
	public int getCapacity() { return capacity; }
	public void setCapacity(int capacity) { this.capacity = capacity; }
	public String getImage() { return image; }
	public void setImage(String image) { this.image = image; }
	public EventStatus getStatus() { return status; }
	public void setStatus(EventStatus status) { this.status = status; }
	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
	public List<Registration> getRegistrations() { return registrations; }
	public void setRegistrations(List<Registration> registrations) { this.registrations = registrations; }
}
