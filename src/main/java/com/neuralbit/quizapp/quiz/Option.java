package com.neuralbit.quizapp.quiz;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
@Table(name = "quiz_option")
public class Option {

    @Id
    private String uid = UUID.randomUUID().toString();

    @Column
    private String description;

    @Column
    private int numberOrder;

    @Column
    private boolean answer;

    @Column
    private int numberOfSelections;
}
