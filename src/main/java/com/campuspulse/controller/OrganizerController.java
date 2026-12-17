package com.campuspulse.controller;

import com.campuspulse.dto.EventForm;
import com.campuspulse.exception.BusinessException;
import com.campuspulse.exception.NotFoundException;
import com.campuspulse.model.Event;
import com.campuspulse.model.EventStatus;
import com.campuspulse.model.Registration;
import com.campuspulse.model.User;
import com.campuspulse.security.CurrentUser;
import com.campuspulse.service.EventService;
import com.campuspulse.service.RegistrationService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Pages only ORGANIZERS can open (every URL starts with /organizer). */
@Controller
@RequestMapping("/organizer")
public class OrganizerController {

	private final EventService eventService;
	private final RegistrationService registrationService;
	private final CurrentUser currentUser;

	public OrganizerController(EventService eventService, RegistrationService registrationService,
			CurrentUser currentUser) {
		this.eventService = eventService;
		this.registrationService = registrationService;
		this.currentUser = currentUser;
	}

	/** The organizer's home page. */
	@GetMapping("/dashboard")
	public String dashboard(Model model) {
		User me = currentUser.get();
		long registrations = registrationService.countForOrganizer(me);
		model.addAttribute("totalEvents", eventService.countOf(me));
		model.addAttribute("upcomingEvents", eventService.countUpcomingOf(me));
		model.addAttribute("pendingEvents", eventService.countOf(me, EventStatus.PENDING));
		model.addAttribute("totalRegistrations", registrations);
		model.addAttribute("attendanceRate",
				RegistrationService.percent(registrationService.countAttendedForOrganizer(me), registrations));
		model.addAttribute("events", eventService.ofOrganizer(me).stream().limit(8).toList());
		return "organizer/dashboard";
	}

	@GetMapping("/events")
	public String myEvents(Model model) {
		model.addAttribute("events", eventService.ofOrganizer(currentUser.get()));
		return "organizer/events";
	}

	// ---------------- create ----------------

	@GetMapping("/events/new")
	public String newEvent(Model model) {
		model.addAttribute("eventForm", new EventForm());
		return showForm(model, null);
	}

	@PostMapping("/events/new")
	public String create(@Valid @ModelAttribute("eventForm") EventForm form, BindingResult result,
			Model model, RedirectAttributes redirect) {
		checkCategory(form, result);
		if (form.getEventDate() != null && form.getEventDate().isBefore(LocalDate.now())) {
			result.rejectValue("eventDate", "past", "The event date cannot be in the past.");
		}
		if (result.hasErrors()) {
			return showForm(model, null);
		}
		try {
			eventService.create(currentUser.get(), form);
		} catch (BusinessException ex) {
			result.rejectValue("image", "image", ex.getMessage());
			return showForm(model, null);
		}
		redirect.addFlashAttribute("success", "Event submitted! Students will see it once an administrator approves it.");
		return "redirect:/organizer/events";
	}

	// ---------------- edit ----------------

	@GetMapping("/events/{id}/edit")
	public String editEvent(@PathVariable("id") Long id, Model model) {
		Event event = eventService.getOwned(id, currentUser.get());
		model.addAttribute("eventForm", EventForm.from(event));
		return showForm(model, event);
	}

	@PostMapping("/events/{id}/edit")
	public String update(@PathVariable("id") Long id, @Valid @ModelAttribute("eventForm") EventForm form,
			BindingResult result, Model model, RedirectAttributes redirect) {
		User me = currentUser.get();
		Event event = eventService.getOwned(id, me);
		checkCategory(form, result);
		long taken = eventService.takenSeats(event);
		if (form.getCapacity() != null && form.getCapacity() < taken) {
			result.rejectValue("capacity", "tooSmall",
					"Capacity cannot be lower than the " + taken + " students already registered.");
		}
		if (result.hasErrors()) {
			return showForm(model, event);
		}
		try {
			eventService.update(event, me, form);
		} catch (BusinessException ex) {
			result.rejectValue("image", "image", ex.getMessage());
			return showForm(model, event);
		}
		redirect.addFlashAttribute("success", "Event updated. It has been sent back to administrators for approval.");
		return "redirect:/organizer/events";
	}

	/** The chosen category must really exist in the database. */
	private void checkCategory(EventForm form, BindingResult result) {
		if (form.getCategoryId() != null && !eventService.categoryExists(form.getCategoryId())) {
			result.rejectValue("categoryId", "invalid", "Please choose a category.");
		}
	}

	private String showForm(Model model, Event existing) {
		model.addAttribute("existing", existing);
		model.addAttribute("categories", eventService.categories());
		model.addAttribute("today", LocalDate.now());
		return "organizer/event-form";
	}

	// ---------------- delete ----------------

	@PostMapping("/events/{id}/delete")
	public String delete(@PathVariable("id") Long id, RedirectAttributes redirect) {
		try {
			eventService.delete(currentUser.get(), id);
			redirect.addFlashAttribute("success", "The event was deleted.");
		} catch (NotFoundException ex) {
			redirect.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/organizer/events";
	}

	// ---------------- attendance ----------------

	@GetMapping("/attendance")
	public String attendance(@RequestParam(name = "eventId", required = false) Long eventId, Model model) {
		User me = currentUser.get();
		List<Event> myEvents = eventService.ofOrganizer(me);
		model.addAttribute("myEvents", myEvents);
		if (myEvents.isEmpty()) {
			return "organizer/attendance";
		}

		Event event = (eventId == null) ? myEvents.get(0) : eventService.getOwned(eventId, me);
		List<Registration> rows = registrationService.ofEvent(event);
		long registered = rows.stream().filter(Registration::isActive).count();
		long attended = rows.stream().filter(r -> r.isActive() && r.isAttended()).count();

		model.addAttribute("event", event);
		model.addAttribute("rows", rows);
		model.addAttribute("registered", registered);
		model.addAttribute("attended", attended);
		model.addAttribute("rate", RegistrationService.percent(attended, registered));
		return "organizer/attendance";
	}

	@PostMapping("/attendance/{registrationId}")
	public String toggleAttendance(@PathVariable("registrationId") Long registrationId,
			@RequestParam("eventId") Long eventId,
			@RequestParam("attended") boolean attended,
			RedirectAttributes redirect) {
		try {
			boolean now = registrationService.setAttendance(currentUser.get(), registrationId, attended);
			redirect.addFlashAttribute("success", now ? "Marked as attended." : "Attendance removed.");
		} catch (BusinessException | NotFoundException ex) {
			redirect.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/organizer/attendance?eventId=" + eventId;
	}

	@PostMapping("/events/{id}/attendance/all")
	public String markAll(@PathVariable("id") Long id, RedirectAttributes redirect) {
		Event event = eventService.getOwned(id, currentUser.get());
		int changed = registrationService.markAllAttended(currentUser.get(), event);
		redirect.addFlashAttribute("success", "All " + changed + " registered students were marked as attended.");
		return "redirect:/organizer/attendance?eventId=" + id;
	}
}
