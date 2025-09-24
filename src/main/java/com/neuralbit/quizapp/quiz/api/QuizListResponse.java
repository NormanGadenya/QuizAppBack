package com.neuralbit.quizapp.quiz.api;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class QuizListResponse {

    private String quizId;

    private String title;

    private String description;
}
