package com.campuspulse.repository;

import com.campuspulse.model.Message;
import com.campuspulse.model.MessageType;
import com.campuspulse.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Long> {

	List<Message> findTop5ByOrderBySentAtDesc();

	List<Message> findTop5ByUserAndTypeNotOrderBySentAtDesc(User user, MessageType type);
}
