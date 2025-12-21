package AISL.KNOCK_KNOCK.repository;

import AISL.KNOCK_KNOCK.entity.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;


public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {

    List<QuizQuestion> findByQuizSessionId(Long quizSessionId);
}
