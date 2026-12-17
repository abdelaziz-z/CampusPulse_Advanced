package com.campuspulse.service;

import com.campuspulse.model.Category;
import com.campuspulse.model.Event;
import com.campuspulse.model.EventStatus;
import com.campuspulse.repository.CategoryRepository;
import com.campuspulse.repository.EventRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Numbers for the admin "Reports" page, calculated with Java streams. */
@Service
@Transactional(readOnly = true)
public class ReportService {

	/** One row of "Registrations by category". Records are small read-only data classes. */
	public record CategoryStat(String name, String color, long events, long registrations, int barPercent) {
	}

	/** One row of the "Event activity" table. */
	public record EventStat(Event event, long registered, long attended, int attendanceRate, boolean held) {
	}

	private final EventRepository eventRepository;
	private final CategoryRepository categoryRepository;

	public ReportService(EventRepository eventRepository, CategoryRepository categoryRepository) {
		this.eventRepository = eventRepository;
		this.categoryRepository = categoryRepository;
	}

	public List<CategoryStat> registrationsByCategory() {
		List<Event> approved = eventRepository.findByStatus(EventStatus.APPROVED);
		Map<Long, List<Event>> byCategory = approved.stream()
				.collect(Collectors.groupingBy(e -> e.getCategory().getId()));

		List<CategoryStat> rows = new ArrayList<>();
		for (Category category : categoryRepository.findAllByOrderByNameAsc()) {
			List<Event> events = byCategory.getOrDefault(category.getId(), List.of());
			long registrations = events.stream().mapToLong(Event::getTakenSeats).sum();
			rows.add(new CategoryStat(category.getName(), category.getColor(), events.size(), registrations, 0));
		}
		long max = Math.max(1, rows.stream().mapToLong(CategoryStat::registrations).max().orElse(1));
		return rows.stream()
				.map(r -> new CategoryStat(r.name(), r.color(), r.events(), r.registrations(),
						RegistrationService.percent(r.registrations(), max)))
				.sorted(Comparator.comparingLong(CategoryStat::registrations).reversed()
						.thenComparing(CategoryStat::name))
				.toList();
	}

	public List<EventStat> perEvent() {
		return eventRepository.findByStatus(EventStatus.APPROVED).stream()
				.map(e -> new EventStat(e, e.getTakenSeats(), e.getAttendedCount(),
						RegistrationService.percent(e.getAttendedCount(), e.getTakenSeats()),
						e.isPast() || e.getAttendedCount() > 0))
				.sorted(Comparator.comparingLong(EventStat::registered).reversed()
						.thenComparing(s -> s.event().getEventDate(), Comparator.reverseOrder()))
				.toList();
	}
}
