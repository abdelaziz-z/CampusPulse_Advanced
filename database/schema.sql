-- CampusPulse (Spring Boot) - database schema for MySQL
-- Tables are created automatically by Hibernate (spring.jpa.hibernate.ddl-auto=update).
-- This file is the same schema written as SQL, for the report / to create it by hand.

CREATE DATABASE IF NOT EXISTS campus_pulse_spring CHARACTER SET utf8mb4;
USE campus_pulse_spring;
SET FOREIGN_KEY_CHECKS = 0;


CREATE TABLE `activity_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `action` enum('ACCOUNT_CREATED','ATTENDANCE_MARKED','ATTENDANCE_REMOVED','CONTACT_SENT','EVENT_APPROVED','EVENT_CANCELLED','EVENT_CREATED','EVENT_DELETED','EVENT_REGISTERED','EVENT_REJECTED','EVENT_RESET','EVENT_UPDATED','FEEDBACK_SENT','LOGIN','LOGIN_FAILED','LOGOUT','PASSWORD_CHANGED','PROFILE_UPDATED','REMINDERS_SENT','USER_ACTIVATED','USER_DEACTIVATED','USER_UPDATED') NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `details` varchar(500) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_activity_user_time` (`user_id`,`created_at`),
  CONSTRAINT `FK634sb3dvk7nyxjcjcem7m282a` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE `categories` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `color` varchar(7) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `name` varchar(80) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKt8o6pivur7nn124jehx7cygw5` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE `events` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `capacity` int(11) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` text NOT NULL,
  `end_time` time NOT NULL,
  `event_date` date NOT NULL,
  `image` varchar(255) DEFAULT NULL,
  `location` varchar(160) NOT NULL,
  `start_time` time NOT NULL,
  `status` enum('APPROVED','PENDING','REJECTED') NOT NULL,
  `title` varchar(160) NOT NULL,
  `approved_by` bigint(20) DEFAULT NULL,
  `category_id` bigint(20) NOT NULL,
  `organizer_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKf2njtobo2jrxkb1eexf5wh56g` (`approved_by`),
  KEY `FKo6mla8j1p5bokt4dxrlmgwc28` (`category_id`),
  KEY `FKdocju8m76a3f8o6ljh2jrn2ra` (`organizer_id`),
  CONSTRAINT `FKdocju8m76a3f8o6ljh2jrn2ra` FOREIGN KEY (`organizer_id`) REFERENCES `users` (`id`),
  CONSTRAINT `FKf2njtobo2jrxkb1eexf5wh56g` FOREIGN KEY (`approved_by`) REFERENCES `users` (`id`),
  CONSTRAINT `FKo6mla8j1p5bokt4dxrlmgwc28` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE `messages` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `email` varchar(150) NOT NULL,
  `message` text NOT NULL,
  `name` varchar(120) NOT NULL,
  `sent_at` datetime(6) NOT NULL,
  `subject` varchar(200) NOT NULL,
  `type` enum('COMPLAINT','CONTACT','FEEDBACK','SUGGESTION') NOT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKpsmh6clh3csorw43eaodlqvkn` (`user_id`),
  CONSTRAINT `FKpsmh6clh3csorw43eaodlqvkn` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE `registrations` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `attended` bit(1) NOT NULL,
  `registered_at` datetime(6) NOT NULL,
  `reminder_sent` bit(1) NOT NULL,
  `status` enum('CANCELLED','REGISTERED') NOT NULL,
  `event_id` bigint(20) NOT NULL,
  `student_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_student_event` (`student_id`,`event_id`),
  KEY `FK8mi58jt1s8fxmi56jnau0cxqw` (`event_id`),
  CONSTRAINT `FK8mi58jt1s8fxmi56jnau0cxqw` FOREIGN KEY (`event_id`) REFERENCES `events` (`id`),
  CONSTRAINT `FK9i0q5cwttb80ao05glfqr0805` FOREIGN KEY (`student_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE `users` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `department` varchar(120) DEFAULT NULL,
  `email` varchar(150) NOT NULL,
  `full_name` varchar(120) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role` enum('ADMIN','ORGANIZER','STUDENT') NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


SET FOREIGN_KEY_CHECKS = 1;
