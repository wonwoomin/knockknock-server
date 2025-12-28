package AISL.KNOCK_KNOCK.repository;

import AISL.KNOCK_KNOCK.entity.NoteKeyword;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteKeywordRepository extends JpaRepository<NoteKeyword, Long> {

    // ✅ 기존 (QuizSessionService에서 사용)
    List<NoteKeyword> findAllByNote_Id(Long noteId);

    // ✅ 추가 (키워드 조회 / wrong-keywords 조회에서 사용)
    List<NoteKeyword> findAllByNote_IdOrderByStartOffsetAsc(Long noteId);
}
