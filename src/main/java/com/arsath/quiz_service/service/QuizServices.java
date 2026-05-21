package com.arsath.quiz_service.service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.arsath.quiz_service.model.QuestionWrapper;
import com.arsath.quiz_service.model.Quiz;
import com.arsath.quiz_service.model.QuizDto;
import com.arsath.quiz_service.model.QuizRequestDto;
import com.arsath.quiz_service.model.QuizResponseDto;
import com.arsath.quiz_service.model.Response;
import com.arsath.quiz_service.repositry.QuizRepo;
import com.arsath.quiz_service.singleton.QuizServiceSingleton;


/**
 * Service class for Quiz operations.
 * Acts as a wrapper/delegator for the QuizServiceSingleton.
 * This class follows the Adapter pattern to work with Spring's dependency injection
 * while maintaining the singleton pattern for business logic.
 *
 * SINGLETON PATTERN IMPLEMENTATION:
 * - The actual business logic is delegated to QuizServiceSingleton
 * - Only one instance of QuizServiceSingleton exists in the entire application
 * - All requests go through this service which accesses the singleton
 */
@Service
public class QuizServices {
	@Autowired
	QuizRepo quizrepo;

	@Autowired
	private KafkaTemplate<String, QuizDto> kafkaTemplate;

	@Autowired
	private QuizServiceSingleton quizServiceSingleton;

	public ResponseEntity<String> createQuiz(QuizDto dto) {
		// Delegate to singleton instance
		return quizServiceSingleton.createQuiz(dto);
	}

	@KafkaListener(topics = "quiz-response-topic", groupId = "quiz-group")
	public void consume(QuizResponseDto quizResponseDto) {
		// Delegate to singleton instance for consumption
		quizServiceSingleton.consumeQuizResponse(quizResponseDto);
	}

	public ResponseEntity<List<QuestionWrapper>> getQuizQuestionService(Integer id) {
		// Delegate to singleton instance
		return quizServiceSingleton.getQuizQuestionService(id);
	}

	public ResponseEntity<Integer> calculatedResult(Integer id, List<Response> response) {
		// Delegate to singleton instance
		return quizServiceSingleton.calculatedResult(id, response);
	}

}
