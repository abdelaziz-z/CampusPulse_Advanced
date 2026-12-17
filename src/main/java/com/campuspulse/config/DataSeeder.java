package com.campuspulse.config;

import com.campuspulse.model.ActivityLog;
import com.campuspulse.model.ActivityType;
import com.campuspulse.model.Category;
import com.campuspulse.model.Event;
import com.campuspulse.model.EventStatus;
import com.campuspulse.model.Message;
import com.campuspulse.model.MessageType;
import com.campuspulse.model.Registration;
import com.campuspulse.model.RegistrationStatus;
import com.campuspulse.model.Role;
import com.campuspulse.model.User;
import com.campuspulse.repository.ActivityLogRepository;
import com.campuspulse.repository.CategoryRepository;
import com.campuspulse.repository.EventRepository;
import com.campuspulse.repository.MessageRepository;
import com.campuspulse.repository.RegistrationRepository;
import com.campuspulse.repository.UserRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Fills an EMPTY database with demo data the first time the app starts
 * (same people and events as the original PHP version).
 * Every demo account uses the password: Password123
 */
@Component
public class DataSeeder implements CommandLineRunner {

	public static final String DEMO_PASSWORD = "Password123";

	private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

	private final UserRepository users;
	private final CategoryRepository categories;
	private final EventRepository events;
	private final RegistrationRepository registrations;
	private final MessageRepository messages;
	private final ActivityLogRepository activity;
	private final PasswordEncoder passwordEncoder;

	public DataSeeder(UserRepository users, CategoryRepository categories, EventRepository events,
			RegistrationRepository registrations, MessageRepository messages, ActivityLogRepository activity,
			PasswordEncoder passwordEncoder) {
		this.users = users;
		this.categories = categories;
		this.events = events;
		this.registrations = registrations;
		this.messages = messages;
		this.activity = activity;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@Transactional
	public void run(String... args) {
		if (users.count() > 0) {
			return; // database already has data, do nothing
		}
		log.info("Empty database detected - adding demo data (password for every account: {})", DEMO_PASSWORD);

		// ---------- categories ----------
		Category academic = categories.save(new Category("Academic", "Lectures, symposiums and study workshops", "#7a1f3d"));
		Category career = categories.save(new Category("Career", "Career fairs, interviews and networking", "#0f5c63"));
		Category tech = categories.save(new Category("Technology", "Hackathons, coding clubs and tech talks", "#2f4b9a"));
		Category arts = categories.save(new Category("Arts & Culture", "Exhibitions, music, theatre and cultural nights", "#b4501f"));
		Category sports = categories.save(new Category("Sports & Wellness", "Tournaments, fitness and wellbeing sessions", "#2d7a3e"));
		Category community = categories.save(new Category("Community", "Volunteering, clean-ups and charity drives", "#8a6a00"));

		// ---------- users ----------
		String hash = passwordEncoder.encode(DEMO_PASSWORD);
		User admin = user("Dr. Amira Hassan", "admin@campuspulse.edu", hash, Role.ADMIN, "Student Affairs", true, 120);
		User omar = user("Omar Farouk", "organizer@campuspulse.edu", hash, Role.ORGANIZER, "Student Activities", true, 100);
		User layla = user("Layla Mansour", "layla.m@campuspulse.edu", hash, Role.ORGANIZER, "Career Services", true, 95);
		User sara = user("Sara Ahmed", "student@campuspulse.edu", hash, Role.STUDENT, "Computer Science", true, 60);
		User youssef = user("Youssef Nabil", "youssef@campuspulse.edu", hash, Role.STUDENT, "Engineering", true, 55);
		User mariam = user("Mariam Khaled", "mariam@campuspulse.edu", hash, Role.STUDENT, "Business", true, 50);
		User karim = user("Karim Adel", "karim@campuspulse.edu", hash, Role.STUDENT, "Architecture", true, 45);
		User nour = user("Nour El-Din", "nour@campuspulse.edu", hash, Role.STUDENT, "Pharmacy", true, 40);
		User hana = user("Hana Mostafa", "hana@campuspulse.edu", hash, Role.STUDENT, "Computer Science", true, 35);
		user("Tarek Salem", "tarek@campuspulse.edu", hash, Role.STUDENT, "Law", false, 30);

		// ---------- events (dates are relative to today, so the demo always has upcoming events) ----------
		Event hackathon = event(omar, tech, admin, "Campus Hackathon 2027",
				"A 24-hour build marathon. Form teams of up to four, pick a campus-life challenge and ship a working prototype. Mentors from industry will be available throughout, and the top three teams win prizes and internship interviews.",
				"Engineering Building, Lab 3", 12, "09:00", "21:00", 80, EventStatus.APPROVED);
		Event careerFair = event(layla, career, admin, "Spring Career Fair",
				"Meet more than 40 employers hiring interns and graduates. Bring printed copies of your CV, dress professionally and join short on-the-spot interview sessions. Includes a CV clinic run by Career Services.",
				"Main Hall", 20, "10:00", "16:00", 300, EventStatus.APPROVED);
		event(omar, academic, admin, "Research Symposium: Sustainable Cities",
				"Graduate and senior students present research on urban planning, renewable energy and water management. Open Q&A with faculty reviewers follows each session.",
				"Auditorium B", 8, "13:00", "17:00", 120, EventStatus.APPROVED);
		Event culturalNight = event(layla, arts, admin, "Cultural Night: Voices of the World",
				"An evening of music, dance, food and stories from our international student community. Come hungry and bring your friends.",
				"Open Air Theatre", 15, "18:00", "22:00", 250, EventStatus.APPROVED);
		Event football = event(omar, sports, admin, "Inter-Faculty Football Cup",
				"Six-a-side knockout tournament between faculties. Register as spectators to cheer your team on; players should contact their faculty sports representative.",
				"University Stadium", 1, "15:00", "19:00", 5, EventStatus.APPROVED);
		Event greenDay = event(layla, community, admin, "Campus Green Day Clean-up",
				"Join fellow students to plant trees and clean the main quad. Gloves, bags and refreshments are provided. Volunteer hours are certified.",
				"Main Quad", 3, "08:30", "12:00", 60, EventStatus.APPROVED);
		event(omar, tech, admin, "Intro to Machine Learning Workshop",
				"A hands-on beginner workshop covering the basics of supervised learning using Python. Bring a laptop with Python 3 installed.",
				"Computer Lab 2", 25, "14:00", "17:00", 40, EventStatus.APPROVED);
		Event studySkills = event(layla, academic, admin, "Study Skills & Exam Prep Masterclass",
				"Evidence-based techniques for planning revision, managing stress and performing well in exams. Includes a free planner template.",
				"Library Seminar Room", -10, "11:00", "13:00", 50, EventStatus.APPROVED);
		event(omar, arts, null, "Student Art Exhibition",
				"Showcase of paintings, photography and digital art created by students across all faculties. Awaiting administrator approval.",
				"Gallery Hall", 30, "10:00", "18:00", 150, EventStatus.PENDING);
		event(layla, career, null, "Startup Pitch Night",
				"Student founders pitch to a panel of investors and alumni entrepreneurs. Awaiting administrator approval.",
				"Innovation Hub", 18, "17:00", "20:00", 100, EventStatus.PENDING);
		event(omar, sports, admin, "Sunrise Yoga & Wellness Morning",
				"Gentle yoga and guided breathing to start the week. Mats provided. This submission was reviewed and declined because the venue was unavailable.",
				"Sports Hall", 10, "07:00", "08:30", 30, EventStatus.REJECTED);

		// ---------- registrations ----------
		reg(sara, hackathon, true, false);
		reg(youssef, hackathon, true, false);
		reg(mariam, hackathon, true, false);
		reg(karim, hackathon, true, false);
		reg(sara, careerFair, true, false);
		reg(mariam, careerFair, true, false);
		reg(nour, careerFair, true, false);
		reg(sara, culturalNight, true, false);
		reg(hana, culturalNight, true, false);
		reg(youssef, football, true, false);
		reg(mariam, football, true, false);
		reg(karim, football, true, false);
		reg(nour, football, true, false);
		reg(hana, football, true, false);
		reg(sara, greenDay, false, false);
		reg(youssef, greenDay, true, false);
		reg(sara, studySkills, true, true);
		reg(youssef, studySkills, true, true);
		reg(mariam, studySkills, true, false);
		reg(karim, studySkills, true, true);
		reg(nour, studySkills, true, true);
		reg(hana, studySkills, false, false);

		// ---------- messages ----------
		messages.save(new Message(sara, MessageType.SUGGESTION, sara.getFullName(), sara.getEmail(), "Add calendar reminders",
				"It would be great to get a reminder the day before an event I registered for."));
		messages.save(new Message(youssef, MessageType.FEEDBACK, youssef.getFullName(), youssef.getEmail(), "Great study masterclass",
				"The exam prep session was really helpful. Please run it every semester."));
		messages.save(new Message(null, MessageType.CONTACT, "Visitor", "visitor@example.com", "Hosting an event",
				"How can an external society propose an event on campus?"));

		log.info("Demo data ready: {} users, {} events, {} registrations", users.count(), events.count(), registrations.count());
	}

	private User user(String name, String email, String hash, Role role, String department, boolean active, int daysAgo) {
		User user = new User(name, email, hash, role, department);
		user.setActive(active);
		user.setCreatedAt(LocalDateTime.now().minusDays(daysAgo));
		users.save(user);
		history(user, ActivityType.ACCOUNT_CREATED, "Account created as " + role.getLabel().toLowerCase(), user.getCreatedAt());
		return user;
	}

	private Event event(User organizer, Category category, User decidedBy, String title, String description,
			String location, int daysFromToday, String start, String end, int capacity, EventStatus status) {
		Event event = new Event();
		event.setOrganizer(organizer);
		event.setCategory(category);
		event.setApprovedBy(decidedBy);
		event.setTitle(title);
		event.setDescription(description);
		event.setLocation(location);
		event.setEventDate(LocalDate.now().plusDays(daysFromToday));
		event.setStartTime(LocalTime.parse(start));
		event.setEndTime(LocalTime.parse(end));
		event.setCapacity(capacity);
		event.setStatus(status);
		event.setCreatedAt(LocalDateTime.now().minusDays(25));
		events.save(event);

		history(organizer, ActivityType.EVENT_CREATED, "Created \"" + title + "\"", event.getCreatedAt());
		if (decidedBy != null) {
			ActivityType type = status == EventStatus.APPROVED ? ActivityType.EVENT_APPROVED : ActivityType.EVENT_REJECTED;
			history(decidedBy, type, status.getLabel() + " \"" + title + "\" by " + organizer.getFullName(),
					event.getCreatedAt().plusDays(1));
		}
		return event;
	}

	private void reg(User student, Event event, boolean active, boolean attended) {
		Registration registration = new Registration(student, event);
		registration.setStatus(active ? RegistrationStatus.REGISTERED : RegistrationStatus.CANCELLED);
		registration.setAttended(attended);
		registration.setRegisteredAt(LocalDateTime.now().minusDays(20));
		registrations.save(registration);
		event.getRegistrations().add(registration);

		history(student, ActivityType.EVENT_REGISTERED, "Registered for \"" + event.getTitle() + "\"", registration.getRegisteredAt());
		if (!active) {
			history(student, ActivityType.EVENT_CANCELLED, "Cancelled registration for \"" + event.getTitle() + "\"",
					registration.getRegisteredAt().plusDays(2));
		}
	}

	private void history(User user, ActivityType type, String details, LocalDateTime when) {
		ActivityLog entry = new ActivityLog(user, type, details);
		entry.setCreatedAt(when);
		activity.save(entry);
	}
}
