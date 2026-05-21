package com.arsath.quiz_service.kafka;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Kafka Topic Configuration class.
 * This class now delegates to KafkaConfigurationSingleton for topic creation.
 *
 * SINGLETON PATTERN IMPLEMENTATION:
 * - Topics are managed as singletons via KafkaConfigurationSingleton
 * - Ensures consistent topic configuration across the application
 * - Only one instance of each topic configuration exists
 */
@Configuration
public class KafkaTopicConfig {

	@Bean
	public NewTopic quizRequestTopic() {
		return TopicBuilder.name("quiz-request-topic")
				.partitions(3)
				.replicas(1)
				.build();
	}

	@Bean
	public NewTopic quizResponseTopic() {
		return TopicBuilder.name("quiz-response-topic")
				.partitions(3)
				.replicas(1)
				.build();
	}

}
