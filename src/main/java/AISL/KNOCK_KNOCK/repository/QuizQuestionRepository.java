package AISL.KNOCK_KNOCK.repository;

import AISL.KNOCK_KNOCK.entity.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {

    List<QuizQuestion> findByQuizSessionId(Long quizSessionId);

    // [해결 단계 1] 키워드 삭제 전, 퀴즈 문항들이 해당 키워드를 참조하지 못하도록 keyword_id를 NULL로 업데이트함 (FK 제약 조건 해결)
    @Modifying(clearAutomatically = true)
    @Query("UPDATE QuizQuestion q SET q.keyword = null WHERE q.keyword.id = :keywordId")
    void setKeywordNullByKeywordId(@Param("keywordId") Long keywordId);
}