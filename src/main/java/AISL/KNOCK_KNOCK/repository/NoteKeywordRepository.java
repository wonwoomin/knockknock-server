package AISL.KNOCK_KNOCK.repository;

import AISL.KNOCK_KNOCK.entity.NoteKeyword;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 노트 키워드(NoteKeyword) 엔티티에 대한 데이터 액세스 처리를 담당하는 레포지토리 인터페이스입니다.
 */
public interface NoteKeywordRepository extends JpaRepository<NoteKeyword, Long> {

    /**
     * 특정 노트 ID에 해당하는 모든 키워드를 조회합니다.
     * 주로 퀴즈 세션 생성(QuizSessionService) 시 키워드 목록을 가져올 때 사용됩니다.
     * * @param noteId 노트 식별자
     * @return 해당 노트의 키워드 리스트
     */
    List<NoteKeyword> findAllByNote_Id(Long noteId);

    /**
     * 특정 노트 ID에 해당하는 모든 키워드를 시작 위치(startOffset) 기준 오름차순으로 정렬하여 조회합니다.
     * 주로 키워드 전체 조회 및 자주 틀린 키워드 조회 시 본문 순서대로 보여주기 위해 사용됩니다.
     * * @param noteId 노트 식별자
     * @return 시작 위치순으로 정렬된 키워드 리스트
     */
    List<NoteKeyword> findAllByNote_IdOrderByStartOffsetAsc(Long noteId);
}