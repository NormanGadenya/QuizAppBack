package com.neuralbit.quizapp.quiz;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;
import java.util.UUID;

@Entity
@Data
public class Session {

    @Id
    private String uid = UUID.randomUUID().toString();

    @Column
    private String name;

    @Column
    private String email;


    @Column
    private Date created = new Date();

    @ManyToOne
    private Quiz quiz;

    @Column
    private int points;
}
