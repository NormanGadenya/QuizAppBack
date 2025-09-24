package com.neuralbit.quizapp.quiz;

import com.neuralbit.quizapp.quiz.api.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
@CrossOrigin
public class QuizController {

    private final QuizService quizService;

    @PostMapping("/create-quiz")
    public Quiz createQuiz(@RequestBody CreateQuizPayload quiz) {
        return quizService.createQuiz(quiz);
    }

    @GetMapping("/get-all-quizzes")
    public List<QuizListResponse> getAllQuizzes() {
        return quizService.getAllQuizzes();
    }

    @GetMapping("/get-quiz-details/{sessionIdOrQuizId}")
    public QuizDetails getQuizDetails(@PathVariable String sessionIdOrQuizId) {
        return quizService.getQuizDetails(sessionIdOrQuizId);
    }


    @PostMapping("/create-session")
    public ApiResponse createSession(@RequestBody CreateSessionPayload payload) {
        return quizService.createSession(payload);
    }

    @GetMapping("/get-current-question/{sessionId}")
    public ResponseEntity<Question> getCurrentQuestion(@PathVariable("sessionId") String sessionId) {
        return ResponseEntity.ok(quizService.getCurrentQuestion(sessionId));
    }

    @GetMapping("/proceed-to-next-question/{quizId}")
    public ResponseEntity<ApiResponse> proceedToNextQuestion(@PathVariable("quizId") String quizId) {
        return ResponseEntity.ok(quizService.proceedToNextQuestion(quizId));
    }

    @GetMapping("/show-answer-stats/{quizId}")
    public ResponseEntity<ApiResponse> showAnswerStats(@PathVariable("quizId") String quizId) {
        return ResponseEntity.ok(quizService.showAnswerStats(quizId));
    }


    @GetMapping("/reveal-answer/{questionId}")
    public ResponseEntity<ApiResponse> revealAnswer(@PathVariable("questionId") String questionId) {
        return ResponseEntity.ok(quizService.revealAnswer(questionId));
    }


    @PostMapping("/answerQuestion")
    public ApiResponse answerQuestion(@RequestBody AnswerQuestionPayload payload) {
        return quizService.answerQuestion(payload);
    }

    @GetMapping("/get-current-score/{sessionId}")
    public int getCurrentScore(@PathVariable("sessionId") String sessionId) {
        return quizService.getSessionPoints(sessionId);
    }

    @GetMapping("/get-leader-board/{quizId}")
    public List<Session> getLeaderBoard(@PathVariable String quizId) {
        return quizService.getQuizSessions(quizId);
    }


}
