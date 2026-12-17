package com.campuspulse.service;

import com.campuspulse.model.EventStatus;
import com.campuspulse.model.Registration;
import com.campuspulse.model.RegistrationStatus;
import com.campuspulse.repository.RegistrationRepository;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * BONUS 4 (multithreading): a background job.
 * Every morning at 08:00 (see app.reminders.cron) Spring's scheduler thread runs this method
 * and emails every student whose event is tomorrow. The emails themselves go out on the
 * "mail-" thread pool, so the scheduler is not blocked either.
 */
@Service
public class ReminderService {

	private static final Logger log = LoggerFactory.getLogger(ReminderService.class);

	private final RegistrationRepository registrationRepository;
	private final NotificationService notificationService;

	public ReminderService(RegistrationRepository registrationRepository, NotificationService notificationService) {
		this.registrationRepository = registrationRepository;
		this.notificationService = notificationService;
	}

	@Scheduled(cron = "${app.reminders.cron:0 0 8 * * *}")
	public void runDailyJob() {
		int sent = sendRemindersForTomorrow();
		log.info("[{}] Daily reminder job finished: {} reminder(s) queued", Thread.currentThread().getName(), sent);
	}

	/** Also called by the admin's "Send reminders now" button. Returns how many were sent. */
	@Transactional
	public int sendRemindersForTomorrow() {
		LocalDate tomorrow = LocalDate.now().plusDays(1);
		List<Registration> due = registrationRepository.findNeedingReminder(tomorrow,
				RegistrationStatus.REGISTERED, EventStatus.APPROVED);
		for (Registration registration : due) {
			notificationService.eventReminder(registration.getStudent(), registration.getEvent());
			registration.setReminderSent(true);
		}
		registrationRepository.saveAll(due);
		return due.size();
	}
}
