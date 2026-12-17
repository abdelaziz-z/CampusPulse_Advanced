package com.campuspulse.service;

import com.campuspulse.model.Event;
import com.campuspulse.model.User;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;

/**
 * Writes the text of each email, then hands it to EmailService which sends it in the background.
 * The text is built here (on the normal request thread) so the background thread only gets plain Strings.
 */
@Service
public class NotificationService {

	private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy");
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a");

	private final EmailService emailService;

	public NotificationService(EmailService emailService) {
		this.emailService = emailService;
	}

	public void welcome(User user) {
		emailService.send(user.getEmail(), "Welcome to CampusPulse!", """
				Hi %s,

				Your CampusPulse student account is ready.
				Log in with %s to browse events and register in one click.

				See you on campus,
				The CampusPulse team""".formatted(user.getFirstName(), user.getEmail()));
	}

	public void registrationConfirmed(User student, Event event) {
		emailService.send(student.getEmail(), "You're registered: " + event.getTitle(), """
				Hi %s,

				Your seat is booked. Here are the details:

				  Event:  %s
				  Date:   %s
				  Time:   %s - %s
				  Place:  %s

				Changed your mind? You can cancel from "My Registrations".

				The CampusPulse team""".formatted(student.getFirstName(), event.getTitle(), event.getEventDate().format(DATE),
				event.getStartTime().format(TIME), event.getEndTime().format(TIME), event.getLocation()));
	}

	public void registrationCancelled(User student, Event event) {
		emailService.send(student.getEmail(), "Registration cancelled: " + event.getTitle(), """
				Hi %s,

				Your registration for "%s" on %s was cancelled and your seat was released.

				The CampusPulse team""".formatted(student.getFirstName(), event.getTitle(), event.getEventDate().format(DATE)));
	}

	public void eventDecision(Event event, boolean approved) {
		User organizer = event.getOrganizer();
		String result = approved
				? "has been APPROVED and is now visible to all students."
				: "was REJECTED by an administrator. You can edit it and submit it again.";
		emailService.send(organizer.getEmail(), "Your event \"" + event.getTitle() + "\" was " + (approved ? "approved" : "rejected"), """
				Hi %s,

				Your event "%s" (%s) %s

				The CampusPulse team""".formatted(organizer.getFirstName(), event.getTitle(), event.getEventDate().format(DATE), result));
	}

	public void eventReminder(User student, Event event) {
		emailService.send(student.getEmail(), "Reminder: " + event.getTitle() + " is tomorrow", """
				Hi %s,

				Just a reminder that "%s" is tomorrow.

				  Date:   %s
				  Time:   %s - %s
				  Place:  %s

				See you there!
				The CampusPulse team""".formatted(student.getFirstName(), event.getTitle(), event.getEventDate().format(DATE),
				event.getStartTime().format(TIME), event.getEndTime().format(TIME), event.getLocation()));
	}
}
