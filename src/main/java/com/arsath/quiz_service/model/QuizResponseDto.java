package com.arsath.quiz_service.model;

import java.util.List;

public class QuizResponseDto {

	private String title;

	private List<Integer> questionIds;

	public List<Integer> getQuestionIds() {
		return questionIds;
	}

	public void setQuestionIds(List<Integer> questionIds) {
		this.questionIds = questionIds;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

}
