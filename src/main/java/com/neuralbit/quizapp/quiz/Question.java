package com.neuralbit.quizapp.quiz;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Data
public class Question {

    @Id
    private String uid = UUID.randomUUID().toString();


    private int page;

    @OneToMany
    private List<Option> options = new ArrayList<>();

    private boolean active = false;

    private String description;

    private boolean answered;

    private boolean showAnswer;
}
