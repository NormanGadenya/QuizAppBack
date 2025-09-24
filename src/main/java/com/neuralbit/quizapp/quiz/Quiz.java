package com.neuralbit.quizapp.quiz;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Data
public class Quiz {

    @Id
    private String uid = UUID.randomUUID().toString();

    @Column
    private int secondsPerQuestion;

    @Column
    private int pointsPerQuestion;


    @Column
    private String title;

    @Column
    private boolean quizEnded;

    @Column
    private String description;

    @OneToMany
    private List<Question> questions = new ArrayList<>();

    @OneToOne
    private Question currentQuestion;
}
