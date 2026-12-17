package com.campuspulse.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * BONUS 1 (email) + BONUS 4 (multithreading).
 *
 * @Async means: when someone calls send(...), Spring runs it on a separate
 * background thread from the "mailExecutor" pool. The user's page loads immediately
 * instead of waiting several seconds for the mail server.
 *
 * If email is turned off (app.mail.enabled=false) the email is printed in the console instead,
 * so the project still works without a real mail account.
 */
@Service
public class EmailService {

	private static final Logger log = LoggerFactory.getLogger(EmailService.class);

	private final ObjectProvider<JavaMailSender> mailSender;
	private final boolean enabled;
	private final String from;

	public EmailService(ObjectProvider<JavaMailSender> mailSender,
			@Value("${app.mail.enabled:false}") boolean enabled,
			@Value("${app.mail.from:no-reply@campuspulse.local}") String from) {
		this.mailSender = mailSender;
		this.enabled = enabled;
		this.from = from;
	}

	@Async("mailExecutor")
	public void send(String to, String subject, String body) {
		String thread = Thread.currentThread().getName();
		JavaMailSender sender = mailSender.getIfAvailable();

		if (!enabled || sender == null) {
			log.info("""
					[{}] EMAIL (sending is turned off, printing it instead)
					  To:      {}
					  Subject: {}
					{}""", thread, to, subject, body);
			return;
		}

		try {
			SimpleMailMessage message = new SimpleMailMessage();
			message.setFrom(from);
			message.setTo(to);
			message.setSubject(subject);
			message.setText(body);
			sender.send(message);
			log.info("[{}] Email \"{}\" sent to {}", thread, subject, to);
		} catch (MailException ex) {
			log.warn("[{}] Could not send email to {}: {}", thread, to, ex.getMessage());
		}
	}
}
