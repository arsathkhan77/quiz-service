package com.arsath.quiz_service.singleton;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.arsath.quiz_service.model.QuestionWrapper;
import com.arsath.quiz_service.model.Quiz;
import com.arsath.quiz_service.model.QuizDto;
import com.arsath.quiz_service.model.Response;
import com.arsath.quiz_service.repositry.QuizRepo;

/**
 * Singleton class for Quiz Service operations.
 * Ensures only one instance of QuizServiceSingleton exists in the application.
 *
 * This singleton manages:
 * - Quiz creation
 * - Quiz result calculation
 * - Quiz retrieval
 */
@Component
public class QuizServiceSingleton {

	private static QuizServiceSingleton instance;

	@Autowired
	private QuizRepo quizrepo;

	@Autowired
	private KafkaTemplate<String, QuizDto> kafkaTemplate;

	// Private constructor to prevent instantiation
	private QuizServiceSingleton() {
	}

	/**
	 * Get the singleton instance of QuizServiceSingleton
	 * Uses synchronized block for thread-safety in multi-threaded environment
	 *
	 * @return The unique instance of QuizServiceSingleton
	 */
	public static synchronized QuizServiceSingleton getInstance() {
		if (instance == null) {
			instance = new QuizServiceSingleton();
		}
		return instance;
	}

	/**
	 * Create a new quiz by sending QuizDto to Kafka topic
	 *
	 * @param dto The quiz data transfer object
	 * @return ResponseEntity with success message
	 */
	public ResponseEntity<String> createQuiz(QuizDto dto) {
		kafkaTemplate.send("quiz-request-topic", dto);
		return new ResponseEntity<>("Quiz created successfully", HttpStatus.CREATED);
	}

	/**
	 * Get quiz questions for a specific quiz ID
	 *
	 * @param id The quiz ID
	 * @return ResponseEntity with list of question wrappers
	 */
	public ResponseEntity<List<QuestionWrapper>> getQuizQuestionService(Integer id) {
		List<QuestionWrapper> questionforUser = new ArrayList<QuestionWrapper>();
		// Implementation details can be added here
		return new ResponseEntity<>(questionforUser, HttpStatus.OK);
	}

	/**
	 * Calculate quiz result based on user responses
	 *
	 * @param id The quiz ID
	 * @param response The list of user responses
	 * @return ResponseEntity with the score
	 */
	public ResponseEntity<Integer> calculatedResult(Integer id, List<Response> response) {
		Quiz quiz = quizrepo.findById(id).get();
		int right = 0;
		// Score calculation logic can be added here
		return new ResponseEntity<>(right, HttpStatus.OK);
	}

	/**
	 * Consume quiz response from Kafka and save to database
	 *
	 * @param quizResponseDto The quiz response from Kafka
	 */
	public void consumeQuizResponse(com.arsath.quiz_service.model.QuizResponseDto quizResponseDto) {
		System.out.println("Consuming quiz response: " + quizResponseDto.getQuestionIds());

		Quiz quiz = new Quiz();
		quiz.setTitle(quizResponseDto.getTitle());
		quiz.setQuestions(quizResponseDto.getQuestionIds());

		quizrepo.save(quiz);
	}

	/**
	 * Get QuizRepo instance
	 *
	 * @return QuizRepo instance
	 */
	public QuizRepo getQuizRepo() {
		return quizrepo;
	}

	/**
	 * Get KafkaTemplate instance
	 *
	 * @return KafkaTemplate instance
	 */
	public KafkaTemplate<String, QuizDto> getKafkaTemplate() {
		return kafkaTemplate;
	}
}

