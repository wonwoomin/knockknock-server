package AISL.KNOCK_KNOCK.repository;
//키워드 정보를 처리하기 위한 레포지토리 키워드 조회/저장
//노트에 속한 모든 키워드를 조회
//
//        키워드 새로 저장
//
//        ✦ 키워드 기능의 핵심 레포지토리
import AISL.KNOCK_KNOCK.entity.NoteKeyword;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteKeywordRepository extends JpaRepository<NoteKeyword, Long> {

    // noteId로 키워드 전체 조회,생성할때씀
    List<NoteKeyword> findByNoteId(Long noteId);
}
