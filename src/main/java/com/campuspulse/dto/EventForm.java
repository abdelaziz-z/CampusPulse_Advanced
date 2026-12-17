package com.campuspulse.dto;

import com.campuspulse.model.Event;
import com.campuspulse.validation.EndAfterStart;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

/** Create / edit event form used by organizers. */
@EndAfterStart
public class EventForm {

	@NotBlank(message = "Please enter a title.")
	@Size(min = 3, max = 160, message = "Title must be 3-160 characters.")
	private String title;

	@NotBlank(message = "Please enter a description.")
	@Size(min = 20, max = 5000, message = "Description must be 20-5000 characters.")
	private String description;

	@NotNull(message = "Please choose a category.")
	private Long categoryId;

	@NotBlank(message = "Please enter a location.")
	@Size(max = 160, message = "Location is too long.")
	private String location;

	@NotNull(message = "Please enter a date.")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate eventDate;

	@NotNull(message = "Please enter a start time.")
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime startTime;

	@NotNull(message = "Please enter an end time.")
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime endTime;

	@NotNull(message = "Please enter the capacity.")
	@Min(value = 1, message = "Capacity must be at least 1.")
	@Max(value = 100000, message = "Capacity cannot be more than 100000.")
	private Integer capacity;

	/** Optional picture (checked in FileStorageService: JPG/PNG/WebP, max 2 MB). */
	private MultipartFile image;

	private boolean removeImage;

	public static EventForm from(Event event) {
		EventForm form = new EventForm();
		form.setTitle(event.getTitle());
		form.setDescription(event.getDescription());
		form.setCategoryId(event.getCategory().getId());
		form.setLocation(event.getLocation());
		form.setEventDate(event.getEventDate());
		form.setStartTime(event.getStartTime());
		form.setEndTime(event.getEndTime());
		form.setCapacity(event.getCapacity());
		return form;
	}

	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }
	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }
	public Long getCategoryId() { return categoryId; }
	public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
	public String getLocation() { return location; }
	public void setLocation(String location) { this.location = location; }
	public LocalDate getEventDate() { return eventDate; }
	public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }
	public LocalTime getStartTime() { return startTime; }
	public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
	public LocalTime getEndTime() { return endTime; }
	public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
	public Integer getCapacity() { return capacity; }
	public void setCapacity(Integer capacity) { this.capacity = capacity; }
	public MultipartFile getImage() { return image; }
	public void setImage(MultipartFile image) { this.image = image; }
	public boolean isRemoveImage() { return removeImage; }
	public void setRemoveImage(boolean removeImage) { this.removeImage = removeImage; }
}
