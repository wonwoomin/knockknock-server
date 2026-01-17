package AISL.KNOCK_KNOCK.service;

import AISL.KNOCK_KNOCK.dto.request.KeywordCreateRequest;
import AISL.KNOCK_KNOCK.dto.response.WrongKeywordResponse;
import AISL.KNOCK_KNOCK.entity.Note;
import AISL.KNOCK_KNOCK.entity.NoteKeyword;
import AISL.KNOCK_KNOCK.exception.ApiException;
import AISL.KNOCK_KNOCK.repository.FrequentlyWrongKeywordRepository;
import AISL.KNOCK_KNOCK.repository.NoteKeywordRepository;
import AISL.KNOCK_KNOCK.repository.NoteRepository;
import AISL.KNOCK_KNOCK.repository.QuizQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NoteKeywordService {

    private final NoteKeywordRepository noteKeywordRepository;
    private final NoteRepository noteRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final FrequentlyWrongKeywordRepository frequentlyWrongKeywordRepository;

    /**
     * 1. 키워드 생성
     */
    @Transactional
    public NoteKeyword createKeyword(Long noteId, Long userId, KeywordCreateRequest request) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "해당 노트를 찾을 수 없습니다."));

        if (!note.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "노트에 대한 권한이 없습니다.");
        }

        NoteKeyword noteKeyword = NoteKeyword.builder()
                .note(note)
                .keywordText(request.getKeywordText())
                .startOffset(request.getStartOffset())
                .endOffset(request.getEndOffset())
                .createdAt(LocalDateTime.now())
                .build();

        return noteKeywordRepository.save(noteKeyword);
    }

    /**
     * 2. 키워드 조회
     */
    public List<NoteKeyword> getKeywords(Long noteId, Long userId) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "해당 노트를 찾을 수 없습니다."));

        if (!note.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "조회 권한이 없습니다.");
        }

        return noteKeywordRepository.findAllByNote_IdOrderByStartOffsetAsc(noteId);
    }

    /**
     * 3. 키워드 삭제 (핵심 해결 로직)
     * 제안하신 3단계 삭제 시퀀스를 순차적으로 실행합니다.
     */
    @Transactional
    public void deleteKeyword(Long noteId, Long keywordId, Long userId) {
        // 0. 삭제 전 권한 확인
        NoteKeyword keyword = noteKeywordRepository.findById(keywordId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "해당 키워드를 찾을 수 없습니다."));

        if (!keyword.getNote().getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "삭제 권한이 없습니다.");
        }

        // [해결 단계 1] quiz_question 테이블의 keyword_id를 NULL로 업데이트
        // (Repository에 추가한 벌크 업데이트 메서드 호출)
        quizQuestionRepository.setKeywordNullByKeywordId(keywordId);

        // [해결 단계 2] frequently_wrong_keyword 테이블의 관련 데이터 먼저 삭제
        // (Repository에 추가한 벌크 삭제 메서드 호출)
        frequentlyWrongKeywordRepository.deleteByKeywordId(keywordId);

        // [해결 단계 3] 마지막으로 note_keyword 삭제
        // 자식들이 다 정리되었으므로 FK 충돌 없이 삭제됩니다.
        noteKeywordRepository.delete(keyword);
    }

    /**
     * 4. 자주 틀린 단어 조회
     */
    public List<WrongKeywordResponse> getWrongKeywords(Long noteId, Long userId) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "해당 노트를 찾을 수 없습니다."));

        if (!note.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "권한이 없습니다.");
        }

        List<NoteKeyword> keywords = noteKeywordRepository.findAllByNote_Id(noteId);

        return keywords.stream()
                .map(kw -> frequentlyWrongKeywordRepository.findByUserIdAndKeywordId(userId, kw.getId())
                        .map(fw -> WrongKeywordResponse.of(
                                kw.getId(),
                                kw.getKeywordText(),
                                fw.getWrongCount(),
                                fw.getIsActive()
                        ))
                        .orElseGet(() -> WrongKeywordResponse.of(
                                kw.getId(),
                                kw.getKeywordText(),
                                0,
                                false
                        )))
                .collect(Collectors.toList());
    }
}