package com.campuspulse.service;

import com.campuspulse.model.ActivityLog;
import com.campuspulse.model.ActivityType;
import com.campuspulse.model.User;
import com.campuspulse.repository.ActivityLogRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Saves and reads the operations history (requirement 5). */
@Service
public class ActivityService {

	public static final int PAGE_SIZE = 15;

	private final ActivityLogRepository activityLogRepository;

	public ActivityService(ActivityLogRepository activityLogRepository) {
		this.activityLogRepository = activityLogRepository;
	}

	/** Call this whenever a user does something worth remembering. */
	@Transactional
	public void log(User user, ActivityType action, String details) {
		String text = details.length() > 500 ? details.substring(0, 497) + "..." : details;
		activityLogRepository.save(new ActivityLog(user, action, text));
	}

	public Page<ActivityLog> historyOf(User user, int page) {
		return activityLogRepository.findByUserOrderByCreatedAtDesc(user, PageRequest.of(Math.max(page, 0), PAGE_SIZE));
	}

	public List<ActivityLog> latestOf(User user) {
		return activityLogRepository.findTop5ByUserOrderByCreatedAtDesc(user);
	}

	public List<ActivityLog> latestForEveryone() {
		return activityLogRepository.findTop6ByOrderByCreatedAtDesc();
	}

	public long countFor(User user) {
		return activityLogRepository.countByUser(user);
	}

	/** Admin search over everybody's history. */
	public Page<ActivityLog> search(ActivityType type, String q, int page) {
		String text = (q == null || q.isBlank()) ? null : q.trim();
		return activityLogRepository.search(type, text, PageRequest.of(Math.max(page, 0), PAGE_SIZE));
	}
}
