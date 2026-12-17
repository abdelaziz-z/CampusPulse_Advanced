package com.campuspulse.repository;

import com.campuspulse.model.Event;
import com.campuspulse.model.EventStatus;
import com.campuspulse.model.User;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventRepository extends JpaRepository<Event, Long> {

	/** Public event list with optional search text and category filter. */
	@Query("""
			select e from Event e
			where e.status = :status and e.eventDate >= :today
			  and (:q is null or lower(e.title) like lower(concat('%', :q, '%')))
			  and (:categoryId is null or e.category.id = :categoryId)
			order by e.eventDate, e.startTime
			""")
	List<Event> searchUpcoming(@Param("status") EventStatus status, @Param("today") LocalDate today,
			@Param("q") String q, @Param("categoryId") Long categoryId);

	List<Event> findByOrganizerOrderByEventDateDesc(User organizer);

	Optional<Event> findByIdAndOrganizer(Long id, User organizer);

	List<Event> findByStatusOrderByCreatedAtDesc(EventStatus status);

	List<Event> findAllByOrderByCreatedAtDesc();

	List<Event> findTop5ByStatusOrderByCreatedAtDesc(EventStatus status);

	List<Event> findByStatus(EventStatus status);

	List<Event> findByIdInAndStatus(List<Long> ids, EventStatus status);

	long countByStatus(EventStatus status);

	long countByOrganizer(User organizer);

	long countByOrganizerAndStatus(User organizer, EventStatus status);

	long countByOrganizerAndStatusAndEventDateGreaterThanEqual(User organizer, EventStatus status, LocalDate date);

	long countByApprovedBy(User admin);

	/**
	 * Loads the event AND locks its row until our transaction ends (SELECT ... FOR UPDATE).
	 * Two students clicking "Register" at the same moment are handled one after the other,
	 * so the event can never get more students than its capacity.
	 * (Plain SQL is used here because it works on both MySQL and MariaDB / XAMPP.)
	 */
	@Query(value = "SELECT * FROM events WHERE id = :id FOR UPDATE", nativeQuery = true)
	Optional<Event> findByIdForUpdate(@Param("id") Long id);
}
