package AISL.KNOCK_KNOCK.repository;

import AISL.KNOCK_KNOCK.entity.QuizSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizSessionRepository extends JpaRepository<QuizSession, Long> {
    List<QuizSession> findByUserIdAndNoteIdAndFinishedAtIsNotNullOrderByFinishedAtAsc(Long userId, Long noteId);
    List<QuizSession> findByUserIdAndFinishedAtIsNotNullOrderByFinishedAtDesc(Long userId);
}

