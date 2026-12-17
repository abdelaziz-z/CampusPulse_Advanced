package com.campuspulse.repository;

import com.campuspulse.model.Event;
import com.campuspulse.model.EventStatus;
import com.campuspulse.model.Registration;
import com.campuspulse.model.RegistrationStatus;
import com.campuspulse.model.User;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

	Optional<Registration> findByStudentAndEvent(User student, Event event);

	long countByEventAndStatus(Event event, RegistrationStatus status);

	long countByStatus(RegistrationStatus status);

	long countByStatusAndAttendedTrue(RegistrationStatus status);

	long countByStudentAndStatus(User student, RegistrationStatus status);

	long countByStudentAndStatusAndAttendedTrue(User student, RegistrationStatus status);

	@Query("select r from Registration r where r.student = :student order by r.event.eventDate desc, r.event.startTime desc")
	List<Registration> findAllForStudent(@Param("student") User student);

	@Query("""
			select r from Registration r
			where r.student = :student and r.status = :status and r.event.eventDate >= :today
			order by r.event.eventDate, r.event.startTime
			""")
	List<Registration> findUpcomingForStudent(@Param("student") User student,
			@Param("status") RegistrationStatus status, @Param("today") LocalDate today);

	@Query("select r from Registration r where r.event = :event order by r.student.fullName")
	List<Registration> findAllForEvent(@Param("event") Event event);

	@Query("select count(r) from Registration r where r.event.organizer = :organizer and r.status = :status")
	long countForOrganizer(@Param("organizer") User organizer, @Param("status") RegistrationStatus status);

	@Query("select count(r) from Registration r where r.event.organizer = :organizer and r.status = :status and r.attended = true")
	long countAttendedForOrganizer(@Param("organizer") User organizer, @Param("status") RegistrationStatus status);

	/** Registrations for events on a given day that have not been reminded yet (used by the scheduler). */
	@Query("""
			select r from Registration r
			where r.status = :status and r.reminderSent = false
			  and r.event.eventDate = :date and r.event.status = :eventStatus
			""")
	List<Registration> findNeedingReminder(@Param("date") LocalDate date,
			@Param("status") RegistrationStatus status, @Param("eventStatus") EventStatus eventStatus);

	@Modifying
	@Query("update Registration r set r.attended = true where r.event = :event and r.status = :status")
	int markAllAttended(@Param("event") Event event, @Param("status") RegistrationStatus status);

	@Modifying
	@Query("delete from Registration r where r.event = :event")
	int deleteByEvent(@Param("event") Event event);
}
