package AISL.KNOCK_KNOCK.controller;

import AISL.KNOCK_KNOCK.dto.note.WrongKeywordResponse;
import AISL.KNOCK_KNOCK.dto.note.KeywordDeleteResponse;
import AISL.KNOCK_KNOCK.dto.note.NoteKeywordResponse;
import AISL.KNOCK_KNOCK.dto.note.KeywordCreateRequest;
import AISL.KNOCK_KNOCK.dto.note.KeywordCreateResponse;
import AISL.KNOCK_KNOCK.service.NoteKeywordService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notes")
public class NoteKeywordController {

    private final NoteKeywordService keywordService;

    // =========================================
    // ⭐ GET /notes/{noteId}/keywords
    // 키워드 전체 조회
    // =========================================
    @GetMapping("/{noteId}/keywords")
    public List<NoteKeywordResponse> getKeywords(
            @PathVariable Long noteId,
            @RequestHeader("X-USER-ID") Long userId)
    {
        return keywordService.getKeywords(noteId, userId)
                .stream()
                .map(NoteKeywordResponse::from)
                .toList();
    }

    // =========================================
    // ⭐ POST /notes/{noteId}/keywords
    // 키워드 생성
    // =========================================
    @PostMapping("/{noteId}/keywords")
    @ResponseStatus(HttpStatus.CREATED)
    public KeywordCreateResponse createKeyword(
            @PathVariable Long noteId,
            @RequestHeader("X-USER-ID") Long userId,
            @RequestBody KeywordCreateRequest request
    ) {
        return KeywordCreateResponse.from(
                keywordService.createKeyword(noteId, userId, request)
        );
    }

    // =========================================
    // ⭐ DELETE /notes/{noteId}/keywords/{keywordId}
    // 키워드 삭제
    // =========================================
    @DeleteMapping("/{noteId}/keywords/{keywordId}")
    public KeywordDeleteResponse deleteKeyword(
            @PathVariable Long noteId,
            @PathVariable Long keywordId,
            @RequestHeader("X-USER-ID") Long userId
    ) {
        keywordService.deleteKeyword(noteId, keywordId, userId);
        return KeywordDeleteResponse.of(keywordId);
    }

    // =========================================
    // ⭐ GET /notes/wrong-keywords?noteId=15
    // 자주 틀린 단어 조회
    // =========================================
    @GetMapping("/wrong-keywords")
    public List<WrongKeywordResponse> getWrongKeywords(
            @RequestParam Long noteId,
            @RequestHeader("X-USER-ID") Long userId
    ) {
        return keywordService.getWrongKeywords(noteId, userId);
    }
//    wrongCount 증가시키는 API 만들기 (엔티티 변경 없음)
//📌 Controller 추가

}
