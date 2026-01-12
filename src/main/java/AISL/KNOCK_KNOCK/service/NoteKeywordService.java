package AISL.KNOCK_KNOCK.service;

import AISL.KNOCK_KNOCK.dto.request.KeywordCreateRequest;
import AISL.KNOCK_KNOCK.dto.response.WrongKeywordResponse;
import AISL.KNOCK_KNOCK.entity.Note;
import AISL.KNOCK_KNOCK.entity.NoteKeyword;
import AISL.KNOCK_KNOCK.repository.NoteKeywordRepository;
import AISL.KNOCK_KNOCK.repository.NoteRepository;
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

    /**
     * 1. 키워드 생성
     * 사용자의 노트 소유권을 확인한 후 새로운 키워드를 생성합니다.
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
     * 특정 노트에 등록된 모든 키워드를 시작 위치(offset) 순으로 정렬하여 반환합니다.
     */
    @Transactional(readOnly = true)
    public List<NoteKeyword> getKeywords(Long noteId, Long userId) {
        validateNoteOwner(noteId, userId);
        // Repository에서 오프셋 순 정렬 조회 메서드 호출
        return keywordRepository.findAllByNote_IdOrderByStartOffsetAsc(noteId);
    }

    /**
     * 3. 키워드 삭제
     * 키워드 존재 여부와 권한을 확인한 후 삭제를 수행합니다.
     */
    @Transactional
    public void deleteKeyword(Long noteId, Long keywordId, Long userId) {
        // 1. 키워드 존재 확인
        NoteKeyword keyword = keywordRepository.findById(keywordId)
                .orElseThrow(() -> new RuntimeException("키워드를 찾을 수 없습니다."));

        // 2. 권한 확인 (노트 작성자와 요청자가 같은지 검증)
        if (!keyword.getNote().getUser().getId().equals(userId)) {
            throw new RuntimeException("삭제 권한이 없습니다.");
        }

        keywordRepository.delete(keyword);
    }

    /**
     * 4. 자주 틀린 단어 리스트 조회 (API 요구사항 반영)
     * 특정 노트의 키워드들과 연관된 모든 오답 리스트를 응답 규격에 맞게 조회합니다.
     */
    @Transactional(readOnly = true)
    public List<WrongKeywordResponse> getWrongKeywords(Long noteId, Long userId) {
        // 권한 검증
        validateNoteOwner(noteId, userId);

        // 해당 노트의 모든 키워드 조회
        List<NoteKeyword> keywords = keywordRepository.findAllByNote_IdOrderByStartOffsetAsc(noteId);

        // 각 키워드에 속한 WrongKeyword 리스트를 펴서(flatMap) DTO로 변환
        return keywords.stream()
                .flatMap(k -> k.getWrongKeywords().stream())
                .map(fw -> WrongKeywordResponse.of(
                        fw.getKeyword().getId(),        // 오답의 원본 키워드 ID
                        fw.getKeyword().getKeywordText(), // 키워드 텍스트
                        fw.getWrongCount(),              // 틀린 횟수
                        fw.getIsActive()                // 활성 상태
                ))
                .toList();
    }

    /**
     * [공통] 노트 소유권 검증 메서드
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