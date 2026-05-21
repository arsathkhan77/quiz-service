package com.arsath.quiz_service.singleton;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Singleton Kafka Configuration class.
 * Manages Kafka topic creation as a singleton instance.
 *
 * Ensures:
 * - Only one configuration instance exists
 * - Consistent topic configuration across the application
 * - Thread-safe operations
 */
@Configuration
public class KafkaConfigurationSingleton {

	private static KafkaConfigurationSingleton instance;

	// Private constructor to prevent multiple instantiation
	private KafkaConfigurationSingleton() {
	}

	/**
	 * Get the singleton instance of KafkaConfigurationSingleton
	 * Uses synchronized block for thread-safety
	 *
	 * @return The unique instance of KafkaConfigurationSingleton
	 */
	public static synchronized KafkaConfigurationSingleton getInstance() {
		if (instance == null) {
			instance = new KafkaConfigurationSingleton();
		}
		return instance;
	}

	/**
	 * Configure and create quiz-request-topic
	 * This bean ensures the topic is created during application startup
	 *
	 * @return NewTopic instance for quiz-request-topic
	 */
	@Bean
	public NewTopic quizRequestTopic() {
		return TopicBuilder.name("quiz-request-topic")
				.partitions(3)
				.replicas(1)
				.build();
	}

	/**
	 * Configure and create quiz-response-topic
	 * This bean ensures the topic is created during application startup
	 *
	 * @return NewTopic instance for quiz-response-topic
	 */
	@Bean
	public NewTopic quizResponseTopic() {
		return TopicBuilder.name("quiz-response-topic")
				.partitions(3)
				.replicas(1)
				.build();
	}
}

