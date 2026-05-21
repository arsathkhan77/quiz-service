package com.arsath.quiz_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arsath.quiz_service.model.QuestionWrapper;
import com.arsath.quiz_service.model.QuizDto;
import com.arsath.quiz_service.model.Response;
import com.arsath.quiz_service.service.QuizServices;
import com.arsath.quiz_service.singleton.QuizServiceSingleton;

/**
 * REST Controller for Quiz operations.
 *
 * SINGLETON PATTERN USAGE:
 * - Injects QuizServiceSingleton for direct singleton access (optional)
 * - Primarily uses QuizServices which delegates to the singleton
 * - All requests are handled by the same singleton instance
 */
@RestController
@RequestMapping("quiz")
public class QuizController {

	@Autowired
	QuizServices quizService;

	@Autowired
	private QuizServiceSingleton quizServiceSingleton;

	@PostMapping("create")
	public ResponseEntity<String> addQuestion(@RequestBody QuizDto quizdto) {
		return quizService.createQuiz(quizdto);
	}

	@GetMapping("get/{id}")
	public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(@PathVariable Integer id) {
		return quizService.getQuizQuestionService(id);
	}

	@PostMapping("submit/{id}")
	public ResponseEntity<Integer> addQuestion(@PathVariable Integer id, @RequestBody List<Response> response) {
		return quizService.calculatedResult(id, response);
	}
}
