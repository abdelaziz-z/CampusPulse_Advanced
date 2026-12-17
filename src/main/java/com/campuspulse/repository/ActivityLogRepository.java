package com.campuspulse.repository;

import com.campuspulse.model.ActivityLog;
import com.campuspulse.model.ActivityType;
import com.campuspulse.model.User;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

	/** One page of a user's own history, newest first. */
	Page<ActivityLog> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

	List<ActivityLog> findTop5ByUserOrderByCreatedAtDesc(User user);

	List<ActivityLog> findTop6ByOrderByCreatedAtDesc();

	long countByUser(User user);

	/** Admin view: everyone's history with optional filters. */
	@Query("""
			select a from ActivityLog a
			where (:type is null or a.action = :type)
			  and (:q is null or lower(a.user.fullName) like lower(concat('%', :q, '%'))
			                  or lower(a.user.email) like lower(concat('%', :q, '%')))
			order by a.createdAt desc
			""")
	Page<ActivityLog> search(@Param("type") ActivityType type, @Param("q") String q, Pageable pageable);
}
