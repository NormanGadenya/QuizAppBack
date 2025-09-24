package com.neuralbit.quizapp.quiz.api;

import lombok.Data;

@Data
public class AnswerQuestionPayload {


    private String sessionId;

    private String questionId;

    private String selectedOptionId;
}
