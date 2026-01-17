package AISL.KNOCK_KNOCK.service;

import AISL.KNOCK_KNOCK.dto.request.KeywordCreateRequest;
import AISL.KNOCK_KNOCK.dto.response.WrongKeywordResponse;
import AISL.KNOCK_KNOCK.entity.Note;
import AISL.KNOCK_KNOCK.entity.NoteKeyword;
import AISL.KNOCK_KNOCK.repository.NoteKeywordRepository;
import AISL.KNOCK_KNOCK.repository.NoteRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NoteKeywordService {

    private final NoteKeywordRepository keywordRepository;
    private final NoteRepository noteRepository;

    // ✅ QuizQuestion과의 연결을 끊기 위해 EntityManager 주입
    @PersistenceContext
    private EntityManager em;

    /**
     * 1. 키워드 생성
     */
    @Transactional
    public NoteKeyword createKeyword(Long noteId, Long userId, KeywordCreateRequest req) {
        Note note = validateNoteOwner(noteId, userId);

        NoteKeyword keyword = NoteKeyword.builder()
                .note(note)
                .keywordText(req.getKeywordText())
                .startOffset(req.getStartOffset())
                .endOffset(req.getEndOffset())
                .createdAt(LocalDateTime.now())
                .build();

        return keywordRepository.save(keyword);
    }

    /**
     * 2. 키워드 전체 조회
     */
    @Transactional(readOnly = true)
    public List<NoteKeyword> getKeywords(Long noteId, Long userId) {
        validateNoteOwner(noteId, userId);
        return keywordRepository.findAllByNote_IdOrderByStartOffsetAsc(noteId);
    }

    /**
     * 3. 키워드 삭제 (수정됨)
     * DELETE /notes/{noteId}/keywords/{keywordId}
     * 분석하신 500 에러(FK 제약)를 해결하기 위해 삭제 전 참조 관계를 NULL로 업데이트합니다.
     */
    @Transactional
    public void deleteKeyword(Long noteId, Long keywordId, Long userId) {
        // 1) 키워드 존재 확인 (실패 시 404 메시지)
        NoteKeyword keyword = keywordRepository.findById(keywordId)
                .orElseThrow(() -> new RuntimeException("키워드를 찾을 수 없습니다."));

        // 2) 권한 확인 (실패 시 403 메시지)
        if (!keyword.getNote().getUser().getId().equals(userId)) {
            throw new RuntimeException("삭제 권한이 없습니다.");
        }

        // 3) ✅ [핵심 수정] FK 제약 조건 해결 및 퀴즈 출제 제외 로직
        // QuizQuestion 테이블에서 이 키워드를 참조하는 레코드들의 keyword_id를 NULL로 변경
        em.createQuery("UPDATE QuizQuestion q SET q.keyword = null WHERE q.keyword.id = :keywordId")
                .setParameter("keywordId", keywordId)
                .executeUpdate();

        // 4) 키워드 실제 삭제
        // NoteKeyword 엔티티의 cascade = CascadeType.REMOVE 설정으로 관련 오답 기록도 함께 삭제됨
        keywordRepository.delete(keyword);
    }

    /**
     * 4. 자주 틀린 단어 리스트 조회
     */
    @Transactional(readOnly = true)
    public List<WrongKeywordResponse> getWrongKeywords(Long noteId, Long userId) {
        validateNoteOwner(noteId, userId);

        List<NoteKeyword> keywords = keywordRepository.findAllByNote_IdOrderByStartOffsetAsc(noteId);

        return keywords.stream()
                .flatMap(k -> k.getWrongKeywords().stream())
                .map(fw -> WrongKeywordResponse.of(
                        fw.getKeyword().getId(),
                        fw.getKeyword().getKeywordText(),
                        fw.getWrongCount(),
                        fw.getIsActive()
                ))
                .toList();
    }

    /**
     * [공통] 노트 소유권 검증 및 예외 처리
     */
    private Note validateNoteOwner(Long noteId, Long userId) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new RuntimeException("노트를 찾을 수 없습니다."));

        if (!note.getUser().getId().equals(userId)) {
            throw new RuntimeException("조회 권한이 없습니다.");
        }
        return note;
    }
}