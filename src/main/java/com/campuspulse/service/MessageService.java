package com.campuspulse.service;

import com.campuspulse.dto.ContactForm;
import com.campuspulse.dto.FeedbackForm;
import com.campuspulse.model.ActivityType;
import com.campuspulse.model.Message;
import com.campuspulse.model.MessageType;
import com.campuspulse.model.User;
import com.campuspulse.repository.MessageRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Contact messages and student feedback. */
@Service
public class MessageService {

	private final MessageRepository messageRepository;
	private final ActivityService activityService;

	public MessageService(MessageRepository messageRepository, ActivityService activityService) {
		this.messageRepository = messageRepository;
		this.activityService = activityService;
	}

	/** user can be null when a visitor (not logged in) sends the message. */
	@Transactional
	public void saveContact(ContactForm form, User user) {
		messageRepository.save(new Message(user, MessageType.CONTACT, form.getName().trim(), form.getEmail().trim(),
				form.getSubject().trim(), form.getMessage().trim()));
		if (user != null) {
			activityService.log(user, ActivityType.CONTACT_SENT, "Sent contact message \"" + form.getSubject().trim() + "\"");
		}
	}

	@Transactional
	public void saveFeedback(User student, FeedbackForm form) {
		messageRepository.save(new Message(student, form.getType(), student.getFullName(), student.getEmail(),
				form.getSubject().trim(), form.getMessage().trim()));
		activityService.log(student, ActivityType.FEEDBACK_SENT,
				"Sent " + form.getType().getLabel().toLowerCase() + " \"" + form.getSubject().trim() + "\"");
	}

	public List<Message> latest() {
		return messageRepository.findTop5ByOrderBySentAtDesc();
	}

	public long countAll() {
		return messageRepository.count();
	}

	public List<Message> recentFeedbackOf(User student) {
		return messageRepository.findTop5ByUserAndTypeNotOrderBySentAtDesc(student, MessageType.CONTACT);
	}
}
