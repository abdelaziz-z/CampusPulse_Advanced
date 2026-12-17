package com.campuspulse.service;

import com.campuspulse.exception.BusinessException;
import com.campuspulse.exception.NotFoundException;
import com.campuspulse.model.ActivityType;
import com.campuspulse.model.Event;
import com.campuspulse.model.Registration;
import com.campuspulse.model.RegistrationStatus;
import com.campuspulse.model.User;
import com.campuspulse.repository.EventRepository;
import com.campuspulse.repository.RegistrationRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Students booking / cancelling seats, and organizers taking attendance. */
@Service
public class RegistrationService {

	private final RegistrationRepository registrationRepository;
	private final EventRepository eventRepository;
	private final ActivityService activityService;
	private final NotificationService notificationService;

	public RegistrationService(RegistrationRepository registrationRepository, EventRepository eventRepository,
			ActivityService activityService, NotificationService notificationService) {
		this.registrationRepository = registrationRepository;
		this.eventRepository = eventRepository;
		this.activityService = activityService;
		this.notificationService = notificationService;
	}

	/**
	 * Books a seat. @Transactional = everything inside happens completely or not at all.
	 * The event row is locked first so two students cannot take the last seat at the same time.
	 */
	@Transactional
	public void register(User student, Long eventId) {
		Event event = eventRepository.findByIdForUpdate(eventId)
				.orElseThrow(() -> new BusinessException("That event does not exist."));
		if (!event.isApproved()) {
			throw new BusinessException("This event is not open for registration.");
		}
		if (event.isPast()) {
			throw new BusinessException("This event has already taken place.");
		}
		Registration registration = registrationRepository.findByStudentAndEvent(student, event).orElse(null);
		if (registration != null && registration.isActive()) {
			throw new BusinessException("You are already registered for this event.");
		}
		long taken = registrationRepository.countByEventAndStatus(event, RegistrationStatus.REGISTERED);
		if (taken >= event.getCapacity()) {
			throw new BusinessException("Sorry, this event is full.");
		}

		if (registration == null) {
			registration = new Registration(student, event);
		} else {
			// they cancelled before and are coming back: reuse the old row
			registration.setStatus(RegistrationStatus.REGISTERED);
			registration.setRegisteredAt(LocalDateTime.now());
			registration.setAttended(false);
			registration.setReminderSent(false);
		}
		registrationRepository.save(registration);
		activityService.log(student, ActivityType.EVENT_REGISTERED, "Registered for \"" + event.getTitle() + "\"");
		notificationService.registrationConfirmed(student, event);
	}

	@Transactional
	public void cancel(User student, Long eventId) {
		Event event = eventRepository.findById(eventId)
				.orElseThrow(() -> new BusinessException("That event does not exist."));
		Registration registration = registrationRepository.findByStudentAndEvent(student, event)
				.filter(Registration::isActive)
				.orElseThrow(() -> new BusinessException("You have no active registration for this event."));
		if (event.isPast()) {
			throw new BusinessException("This event has already taken place.");
		}
		registration.setStatus(RegistrationStatus.CANCELLED);
		registration.setAttended(false);
		registrationRepository.save(registration);
		activityService.log(student, ActivityType.EVENT_CANCELLED, "Cancelled registration for \"" + event.getTitle() + "\"");
		notificationService.registrationCancelled(student, event);
	}

	public Optional<Registration> find(User student, Event event) {
		return registrationRepository.findByStudentAndEvent(student, event);
	}

	public List<Registration> allOf(User student) {
		return registrationRepository.findAllForStudent(student);
	}

	public List<Registration> upcomingOf(User student) {
		return registrationRepository.findUpcomingForStudent(student, RegistrationStatus.REGISTERED, LocalDate.now());
	}

	/** Registrations of one event: active ones first, then by name. */
	public List<Registration> ofEvent(Event event) {
		List<Registration> list = registrationRepository.findAllForEvent(event);
		list.sort(Comparator.comparing((Registration r) -> !r.isActive()));
		return list;
	}

	// ---------------- attendance (organizer) ----------------

	@Transactional
	public boolean setAttendance(User organizer, Long registrationId, boolean attended) {
		Registration registration = registrationRepository.findById(registrationId)
				.orElseThrow(() -> new NotFoundException("Registration not found."));
		Event event = registration.getEvent();
		if (!event.getOrganizer().getId().equals(organizer.getId())) {
			throw new BusinessException("You can only take attendance for your own events.");
		}
		if (!registration.isActive()) {
			throw new BusinessException("This registration was cancelled.");
		}
		registration.setAttended(attended);
		registrationRepository.save(registration);
		activityService.log(organizer, attended ? ActivityType.ATTENDANCE_MARKED : ActivityType.ATTENDANCE_REMOVED,
				(attended ? "Marked " : "Removed attendance of ") + registration.getStudent().getFullName()
						+ " at \"" + event.getTitle() + "\"");
		return attended;
	}

	@Transactional
	public int markAllAttended(User organizer, Event event) {
		int changed = registrationRepository.markAllAttended(event, RegistrationStatus.REGISTERED);
		activityService.log(organizer, ActivityType.ATTENDANCE_MARKED,
				"Marked all " + changed + " registered students as attended at \"" + event.getTitle() + "\"");
		return changed;
	}

	// ---------------- numbers for dashboards ----------------

	public long countActive() {
		return registrationRepository.countByStatus(RegistrationStatus.REGISTERED);
	}

	public long countCancelled() {
		return registrationRepository.countByStatus(RegistrationStatus.CANCELLED);
	}

	public long countAttended() {
		return registrationRepository.countByStatusAndAttendedTrue(RegistrationStatus.REGISTERED);
	}

	public long countActiveOf(User student) {
		return registrationRepository.countByStudentAndStatus(student, RegistrationStatus.REGISTERED);
	}

	public long countAttendedOf(User student) {
		return registrationRepository.countByStudentAndStatusAndAttendedTrue(student, RegistrationStatus.REGISTERED);
	}

	public long countForOrganizer(User organizer) {
		return registrationRepository.countForOrganizer(organizer, RegistrationStatus.REGISTERED);
	}

	public long countAttendedForOrganizer(User organizer) {
		return registrationRepository.countAttendedForOrganizer(organizer, RegistrationStatus.REGISTERED);
	}

	/** Whole-number percentage, 0 when there is nothing to divide by. */
	public static int percent(long part, long total) {
		return total == 0 ? 0 : (int) Math.round(part * 100.0 / total);
	}
}
