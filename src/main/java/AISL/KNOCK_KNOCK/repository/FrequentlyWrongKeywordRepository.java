package AISL.KNOCK_KNOCK.repository;

import AISL.KNOCK_KNOCK.entity.FrequentlyWrongKeyword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FrequentlyWrongKeywordRepository extends JpaRepository<FrequentlyWrongKeyword, Long> {

    Optional<FrequentlyWrongKeyword> findByUserIdAndKeywordId(Long userId, Long keywordId);

    // [해결 단계 2] 키워드 삭제 전, 해당 키워드와 연관된 오답 통계 데이터를 먼저 삭제함 (FK 제약 조건 해결)
    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM FrequentlyWrongKeyword f WHERE f.keyword.id = :keywordId")
    void deleteByKeywordId(@Param("keywordId") Long keywordId);
}