package com.neuralbit.quizapp.quiz.api;

import lombok.Data;

@Data
public class QuizDetails{

    private String title;

    private String description;

    private int pointsPerQuestion;

    private int secondsPerQuestion;

    private String quizId;

}
