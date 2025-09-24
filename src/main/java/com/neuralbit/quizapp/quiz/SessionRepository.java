package com.neuralbit.quizapp.quiz;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SessionRepository extends JpaRepository<Session, String> {


    List<Session> findByQuiz_UidOrderByPointsDesc(String uid);
}
