package AISL.KNOCK_KNOCK.service;

import AISL.KNOCK_KNOCK.dto.note.KeywordCreateRequest;
import AISL.KNOCK_KNOCK.dto.note.WrongKeywordResponse;
import AISL.KNOCK_KNOCK.entity.Note;
import AISL.KNOCK_KNOCK.entity.NoteKeyword;
import AISL.KNOCK_KNOCK.repository.NoteKeywordRepository;
import AISL.KNOCK_KNOCK.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NoteKeywordService {

    private final NoteKeywordRepository keywordRepository;
    private final NoteRepository noteRepository;

    // ================================
    // ⭐ GET: 특정 노트의 키워드 전체 조회
    // ================================
    public List<NoteKeyword> getKeywords(Long noteId, Long userId) {

        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new RuntimeException("노트를 찾을 수 없습니다."));

        if (!note.getUser().getId().equals(userId)) {
            throw new RuntimeException("조회 권한이 없습니다.");
        }

        return keywordRepository.findByNoteId(noteId);
    }

    // ================================
    // ⭐ POST: 키워드 생성
    // ================================
    public NoteKeyword createKeyword(Long noteId, Long userId, KeywordCreateRequest req) {

        if (req.getKeywordText() == null || req.getKeywordText().isBlank()) {
            throw new RuntimeException("keywordText를 입력하세요.");
        }

        if (req.getStartOffset() == null || req.getEndOffset() == null) {
            throw new RuntimeException("startOffset/endOffset을 입력하세요.");
        }

        if (req.getStartOffset() < 0 || req.getEndOffset() < req.getStartOffset()) {
            throw new RuntimeException("offset 값이 유효하지 않습니다.");
        }

        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new RuntimeException("노트를 찾을 수 없습니다."));

        if (!note.getUser().getId().equals(userId)) {
            throw new RuntimeException("저장 권한이 없습니다.");
        }

        // ⭐ createdAt 반드시 세팅해야 NOT NULL 오류 해결
        NoteKeyword keyword = NoteKeyword.builder()
                .note(note)
                .keywordText(req.getKeywordText())
                .startOffset(req.getStartOffset())
                .endOffset(req.getEndOffset())
                .createdAt(LocalDateTime.now())
                .build();

        return keywordRepository.save(keyword);
    }

    // ================================
    // ⭐ DELETE: 키워드 삭제
    // ================================
    public void deleteKeyword(Long noteId, Long keywordId, Long userId) {

        NoteKeyword keyword = keywordRepository.findById(keywordId)
                .orElseThrow(() -> new RuntimeException("키워드를 찾을 수 없습니다."));

        if (!keyword.getNote().getId().equals(noteId)) {
            throw new RuntimeException("키워드가 해당 노트에 속하지 않습니다.");
        }

        if (!keyword.getNote().getUser().getId().equals(userId)) {
            throw new RuntimeException("삭제 권한이 없습니다.");
        }

        keywordRepository.delete(keyword);
    }

    // =====================================
    // ⭐ GET /wrong-keywords : 자주 틀린 키워드 조회
    // =====================================
    public List<WrongKeywordResponse> getWrongKeywords(Long noteId, Long userId) {

        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new RuntimeException("노트를 찾을 수 없습니다."));

        if (!note.getUser().getId().equals(userId)) {
            throw new RuntimeException("조회 권한이 없습니다.");
        }

        List<NoteKeyword> keywords = keywordRepository.findByNoteId(noteId);

        return keywords.stream()
                .flatMap(k -> k.getWrongKeywords().stream())
                .map(fw -> new WrongKeywordResponse(
                        fw.getKeyword().getId(),
                        fw.getKeyword().getKeywordText(),
                        fw.getWrongCount(),
                        fw.getIsActive()
                ))
                .toList();
    }

}
