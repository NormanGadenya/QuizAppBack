package com.neuralbit.quizapp.quiz;

import com.neuralbit.quizapp.quiz.api.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;

    private final SessionRepository sessionRepository;

    private final OptionRepository optionRepository;

    private final QuestionRepository questionRepository;


    public Quiz createQuiz(CreateQuizPayload payload) {

        var quiz = new Quiz();
        if (payload.getQuizCode() != null) {
            quiz.setUid(payload.getQuizCode());
        }
        quiz.setTitle(payload.getTitle());
        quiz.setDescription(payload.getDescription());
        quiz.setPointsPerQuestion(payload.getPointsPerQuestion());
        quiz.setSecondsPerQuestion(payload.getSecondsPerQuestion());


        var savedQuestions = new ArrayList<Question>();
        payload.getQuestions().forEach(q -> {

            var savedOptions = new ArrayList<Option>();
            q.getOptions().forEach(o -> {
                var option = new Option();
                option.setDescription(o.getDescription());
                option.setNumberOrder(o.getNumberOrder());
                option.setAnswer(o.isAnswer());
                var savedOpt = optionRepository.save(option);
                savedOptions.add(savedOpt);
            });


            var question = new Question();
            question.setOptions(savedOptions);
            question.setDescription(q.getDescription());
            question.setPage(q.getPage());
            var savedQuestion = questionRepository.save(question);
            savedQuestions.add(savedQuestion);
        });
        quiz.setQuestions(savedQuestions);
        var savedQuiz = quizRepository.save(quiz);

        return savedQuiz;
    }

    public List<Question> getQuizQuestions(String quizId) {
        var quiz = quizRepository.findById(quizId).orElseThrow(() -> new RuntimeException("Quiz not found"));
        var questions = quiz.getQuestions();
        questions.sort(Comparator.comparingInt(Question::getPage));
        return quiz.getQuestions();
    }


    public ApiResponse createSession(CreateSessionPayload payload) {
        var quiz = quizRepository.findById(payload.getQuizId()).orElseThrow(() -> new RuntimeException("Quiz not found"));
        var session = new Session();
        session.setQuiz(quiz);
        session.setEmail(payload.getEmail());
        session.setName(payload.getName());
        var savedSession = sessionRepository.save(session);
        return new ApiResponse(200, "Session created", savedSession.getUid());
    }

    public QuizDetails getQuizDetails(String sessionIdOrQuizId) {
        var session = sessionRepository.findById(sessionIdOrQuizId).orElse(null);
        Quiz quiz = null;
        if (session == null) {
            quiz = quizRepository.findById(sessionIdOrQuizId).orElse(null);
            if (quiz == null) {
                throw new RuntimeException("Session/Quiz not found");
            }
        }else{
            quiz = session.getQuiz();
        }

        var details = new QuizDetails();
        details.setDescription(quiz.getDescription());
        details.setPointsPerQuestion(quiz.getPointsPerQuestion());
        details.setSecondsPerQuestion(quiz.getSecondsPerQuestion());
        details.setQuizId(quiz.getUid());
        details.setTitle(quiz.getTitle());
        return details;
    }

    public Question getCurrentQuestion(String sessionId) {
        var session = sessionRepository.findById(sessionId).orElseThrow(() -> new RuntimeException("Session not found"));
        var quiz = session.getQuiz();
        return quiz.getCurrentQuestion();
    }

    public ApiResponse proceedToNextQuestion(String quizId) {
        var response = new ApiResponse();
        var quiz = quizRepository.findById(quizId).orElseThrow(() -> new RuntimeException("Quiz not found"));
        var currentQuestion = quiz.getCurrentQuestion();
        if (currentQuestion == null) {
            var firstQuestion = quiz.getQuestions().stream().min(Comparator.comparingInt(Question::getPage)).orElse(null);
            quiz.setCurrentQuestion(firstQuestion);
            quizRepository.save(quiz);
            response.setStatus(200);
            response.setData(firstQuestion);
            response.setMessage("Question loaded");
            return response;
        } else {
            var nextQuestion = quiz.getQuestions().stream()
                    .filter(q -> (q.getPage() > currentQuestion.getPage()) && !q.isAnswered())
                    .min(Comparator.comparingInt(Question::getPage))
                    .orElse(null);

            quiz.setCurrentQuestion(nextQuestion);
            quiz.setQuizEnded(true);
            if (nextQuestion == null) {
                response.setStatus(400);
                quiz.setQuizEnded(true);
                response.setMessage("No more questions available");
            }else{
                quiz.setCurrentQuestion(null);
                response.setStatus(200);
                response.setData(nextQuestion);
                response.setMessage("Question loaded");
            }
            quizRepository.save(quiz);
            return response;
        }
    }

    public ApiResponse answerQuestion(AnswerQuestionPayload payload) {
        var session = sessionRepository.findById(payload.getSessionId()).orElseThrow(() -> new RuntimeException("Session not found"));
        var quiz = session.getQuiz();
        var question = questionRepository.findById(payload.getQuestionId()).orElseThrow(() -> new RuntimeException("Question not found"));
        if (!question.getUid().equals(quiz.getCurrentQuestion().getUid())){
            return new ApiResponse(400, "Question is not active", null);
        }
        question.setAnswered(true);
        questionRepository.save(question);

        var selectedOption = optionRepository.findById(payload.getSelectedOptionId()).orElseThrow(() -> new RuntimeException("Option not found"));
        var numberOfSelections = selectedOption.getNumberOfSelections();
        selectedOption.setNumberOfSelections(numberOfSelections+1);
        optionRepository.save(selectedOption);
        if (selectedOption.isAnswer()){
            session.setPoints(session.getPoints() + quiz.getPointsPerQuestion());
            sessionRepository.save(session);
            return new ApiResponse(200, "Correct answer", selectedOption);
        }else{
            var correctOpt = question.getOptions().stream().filter(option -> option.isAnswer()).toList();
            return new ApiResponse(400, "Wrong answer", correctOpt.getFirst());
        }
    }

    public int getSessionPoints(String sessionId) {
        var session = sessionRepository.findById(sessionId).orElseThrow(() -> new RuntimeException("Session not found"));
        return session.getPoints();
    }

    public List<Session> getQuizSessions(String quizId) {
        var quiz = quizRepository.findById(quizId).orElseThrow(() -> new RuntimeException("Quiz not found"));
        return sessionRepository.findByQuiz_UidOrderByPointsDesc(quizId);
    }


    public List<QuizListResponse> getAllQuizzes() {
        var quizzes =  quizRepository.findAll();
        return quizzes.stream().map( q -> {
            var resp = new QuizListResponse(q.getUid(),q.getTitle(), q.getDescription());
            return resp;
        }).toList();
    }

    public ApiResponse showAnswerStats(String quizId) {
        var quiz = quizRepository.findById(quizId).orElseThrow(() -> new RuntimeException("Quiz not found"));
        var currentQuestion = quiz.getCurrentQuestion();

        if (currentQuestion == null){
            return new ApiResponse(400, "No active question", null);
        }
        currentQuestion.setShowAnswer(true);
        currentQuestion.setAnswered(true);
        questionRepository.saveAndFlush(currentQuestion);
        return new ApiResponse(200, "Stats generated", currentQuestion);
    }

    public ApiResponse revealAnswer(String questionUid){
        var question = questionRepository.findById(questionUid).orElseThrow(() -> new RuntimeException("Question not found"));
        var response = new ApiResponse();
        if (question.isShowAnswer()){
            response.setStatus(200);
            response.setData(question);
        }else{
            response.setStatus(400);
            response.setMessage("Answer not revealed yet");
        }
        return response;
    }
}
