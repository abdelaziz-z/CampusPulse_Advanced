package com.campuspulse.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * BONUS 4: Multithreading.
 * @EnableAsync    -> methods marked @Async run on another thread
 * @EnableScheduling -> methods marked @Scheduled run automatically on a timer
 */
@Configuration
@EnableAsync
@EnableScheduling
public class AsyncConfig {

	/** A pool of worker threads (named mail-1, mail-2, ...) used to send emails in the background. */
	@Bean(name = "mailExecutor")
	public ThreadPoolTaskExecutor mailExecutor() {
		ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
		executor.setCorePoolSize(2);   // 2 threads always ready
		executor.setMaxPoolSize(4);    // up to 4 when busy
		executor.setQueueCapacity(100); // jobs wait here when all threads are busy
		executor.setThreadNamePrefix("mail-");
		executor.initialize();
		return executor;
	}
}
