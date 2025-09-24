package com.neuralbit.quizapp.quiz.api;

import com.neuralbit.quizapp.quiz.Question;
import jakarta.persistence.Column;
import jakarta.persistence.OneToMany;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CreateQuizPayload {

    @Column
    private int secondsPerQuestion;


    private String quizCode;

    @Column
    private int pointsPerQuestion;


    @Column
    private String title;

    @Column
    private String description;

    @OneToMany
    private List<Question> questions = new ArrayList<>();



}
