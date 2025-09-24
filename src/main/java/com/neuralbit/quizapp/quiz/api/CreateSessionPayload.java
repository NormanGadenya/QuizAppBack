package com.neuralbit.quizapp.quiz.api;

import lombok.Data;

@Data
public class CreateSessionPayload {

    private String quizId;

    private String email;

    private String name;
}
