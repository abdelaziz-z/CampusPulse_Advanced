package com.campuspulse.service;

import com.campuspulse.dto.EventForm;
import com.campuspulse.exception.BusinessException;
import com.campuspulse.exception.NotFoundException;
import com.campuspulse.model.ActivityType;
import com.campuspulse.model.Category;
import com.campuspulse.model.Event;
import com.campuspulse.model.EventStatus;
import com.campuspulse.model.RegistrationStatus;
import com.campuspulse.model.Role;
import com.campuspulse.model.User;
import com.campuspulse.repository.CategoryRepository;
import com.campuspulse.repository.EventRepository;
import com.campuspulse.repository.RegistrationRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Creating, editing, approving and listing events. */
@Service
public class EventService {

	private final EventRepository eventRepository;
	private final CategoryRepository categoryRepository;
	private final RegistrationRepository registrationRepository;
	private final FileStorageService fileStorageService;
	private final ActivityService activityService;
	private final NotificationService notificationService;

	public EventService(EventRepository eventRepository, CategoryRepository categoryRepository,
			RegistrationRepository registrationRepository, FileStorageService fileStorageService,
			ActivityService activityService, NotificationService notificationService) {
		this.eventRepository = eventRepository;
		this.categoryRepository = categoryRepository;
		this.registrationRepository = registrationRepository;
		this.fileStorageService = fileStorageService;
		this.activityService = activityService;
		this.notificationService = notificationService;
	}

	public List<Category> categories() {
		return categoryRepository.findAllByOrderByNameAsc();
	}

	public boolean categoryExists(Long id) {
		return categoryRepository.existsById(id);
	}

	// ---------------- public pages ----------------

	/** Approved events from today onwards, optionally filtered by text and category. */
	public List<Event> upcoming(String q, Long categoryId) {
		String text = (q == null || q.isBlank()) ? null : q.trim();
		Long category = (categoryId != null && categoryId > 0) ? categoryId : null;
		return eventRepository.searchUpcoming(EventStatus.APPROVED, LocalDate.now(), text, category);
	}

	/** "Event of the week" = the upcoming event with the most registrations. */
	public Optional<Event> featured(List<Event> upcoming) {
		return upcoming.stream().max(Comparator.comparingLong(Event::getTakenSeats)
				.thenComparing(Event::getEventDate, Comparator.reverseOrder()));
	}

	/** Anyone can see approved events; organizers can preview their own and admins can see everything. */
	public Event getVisible(Long id, User viewer) {
		Event event = eventRepository.findById(id).orElseThrow(() -> new NotFoundException("Event not found."));
		if (event.isApproved()) {
			return event;
		}
		if (viewer != null && (viewer.getRole() == Role.ADMIN || event.getOrganizer().getId().equals(viewer.getId()))) {
			return event;
		}
		throw new NotFoundException("Event not found.");
	}

	/** Approved events with these ids, kept in the same order (used by the "recently viewed" cookie). */
	public List<Event> approvedInOrder(List<Long> ids) {
		if (ids.isEmpty()) {
			return List.of();
		}
		List<Event> found = eventRepository.findByIdInAndStatus(ids, EventStatus.APPROVED);
		found.sort(Comparator.comparingInt(e -> ids.indexOf(e.getId())));
		return found;
	}

	// ---------------- organizer ----------------

	public List<Event> ofOrganizer(User organizer) {
		return eventRepository.findByOrganizerOrderByEventDateDesc(organizer);
	}

	/** Loads an event only if it belongs to this organizer. */
	public Event getOwned(Long id, User organizer) {
		return eventRepository.findByIdAndOrganizer(id, organizer)
				.orElseThrow(() -> new NotFoundException("Event not found, or you do not have permission to change it."));
	}

	public long takenSeats(Event event) {
		return registrationRepository.countByEventAndStatus(event, RegistrationStatus.REGISTERED);
	}

	@Transactional
	public Event create(User organizer, EventForm form) {
		Event event = new Event();
		copyForm(form, event);
		event.setOrganizer(organizer);
		event.setStatus(EventStatus.PENDING);
		event.setImage(fileStorageService.saveImage(form.getImage()));
		eventRepository.save(event);
		activityService.log(organizer, ActivityType.EVENT_CREATED, "Created \"" + event.getTitle() + "\" (waiting for approval)");
		return event;
	}

	/** Saving changes sends the event back to "pending" so an admin checks it again. */
	@Transactional
	public void update(Event event, User organizer, EventForm form) {
		String oldImage = event.getImage();
		String newImage = fileStorageService.saveImage(form.getImage());
		copyForm(form, event);
		if (newImage != null) {
			event.setImage(newImage);
		} else if (form.isRemoveImage()) {
			event.setImage(null);
		}
		event.setStatus(EventStatus.PENDING);
		event.setApprovedBy(null);
		eventRepository.save(event);
		if (oldImage != null && !oldImage.equals(event.getImage())) {
			fileStorageService.delete(oldImage);
		}
		activityService.log(organizer, ActivityType.EVENT_UPDATED, "Edited \"" + event.getTitle() + "\" (sent back for approval)");
	}

	@Transactional
	public void delete(User organizer, Long id) {
		Event event = getOwned(id, organizer);
		String title = event.getTitle();
		long seats = takenSeats(event);
		registrationRepository.deleteByEvent(event);
		eventRepository.delete(event);
		fileStorageService.delete(event.getImage());
		activityService.log(organizer, ActivityType.EVENT_DELETED, "Deleted \"" + title + "\" (" + seats + " registrations removed)");
	}

	private void copyForm(EventForm form, Event event) {
		Category category = categoryRepository.findById(form.getCategoryId())
				.orElseThrow(() -> new BusinessException("Please choose a category."));
		event.setCategory(category);
		event.setTitle(form.getTitle().trim());
		event.setDescription(form.getDescription().trim());
		event.setLocation(form.getLocation().trim());
		event.setEventDate(form.getEventDate());
		event.setStartTime(form.getStartTime());
		event.setEndTime(form.getEndTime());
		event.setCapacity(form.getCapacity());
	}

	// ---------------- admin ----------------

	public List<Event> forAdmin(String filter) {
		return switch (filter) {
			case "approved" -> eventRepository.findByStatusOrderByCreatedAtDesc(EventStatus.APPROVED);
			case "rejected" -> eventRepository.findByStatusOrderByCreatedAtDesc(EventStatus.REJECTED);
			case "all" -> eventRepository.findAllByOrderByCreatedAtDesc();
			default -> eventRepository.findByStatusOrderByCreatedAtDesc(EventStatus.PENDING);
		};
	}

	public List<Event> latestPending() {
		return eventRepository.findTop5ByStatusOrderByCreatedAtDesc(EventStatus.PENDING);
	}

	public Map<EventStatus, Long> statusCounts() {
		Map<EventStatus, Long> counts = new EnumMap<>(EventStatus.class);
		for (EventStatus status : EventStatus.values()) {
			counts.put(status, eventRepository.countByStatus(status));
		}
		return counts;
	}

	/** Approve, reject or reset an event. Returns the message to show. */
	@Transactional
	public String changeStatus(User admin, Long id, String action) {
		Event event = eventRepository.findById(id).orElseThrow(() -> new NotFoundException("Event not found."));
		EventStatus newStatus = switch (action) {
			case "approve" -> EventStatus.APPROVED;
			case "reject" -> EventStatus.REJECTED;
			case "reset" -> EventStatus.PENDING;
			default -> throw new BusinessException("Unknown action.");
		};
		if (event.getStatus() == newStatus) {
			throw new BusinessException("No change was made.");
		}
		event.setStatus(newStatus);
		event.setApprovedBy(newStatus == EventStatus.PENDING ? null : admin);
		eventRepository.save(event);

		ActivityType type = switch (newStatus) {
			case APPROVED -> ActivityType.EVENT_APPROVED;
			case REJECTED -> ActivityType.EVENT_REJECTED;
			case PENDING -> ActivityType.EVENT_RESET;
		};
		activityService.log(admin, type, newStatus.getLabel() + " \"" + event.getTitle() + "\" by " + event.getOrganizer().getFullName());
		if (newStatus != EventStatus.PENDING) {
			notificationService.eventDecision(event, newStatus == EventStatus.APPROVED);
		}
		return "Event \"" + event.getTitle() + "\" is now " + newStatus.getLabel().toLowerCase() + ".";
	}

	// ---------------- numbers for dashboards ----------------

	public long countAll() {
		return eventRepository.count();
	}

	public long countByStatus(EventStatus status) {
		return eventRepository.countByStatus(status);
	}

	public long countOf(User organizer) {
		return eventRepository.countByOrganizer(organizer);
	}

	public long countOf(User organizer, EventStatus status) {
		return eventRepository.countByOrganizerAndStatus(organizer, status);
	}

	public long countUpcomingOf(User organizer) {
		return eventRepository.countByOrganizerAndStatusAndEventDateGreaterThanEqual(organizer, EventStatus.APPROVED, LocalDate.now());
	}

	public long countDecidedBy(User admin) {
		return eventRepository.countByApprovedBy(admin);
	}
}
