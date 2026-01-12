package AISL.KNOCK_KNOCK.controller;

import AISL.KNOCK_KNOCK.dto.request.KeywordCreateRequest;
import AISL.KNOCK_KNOCK.dto.response.*; // 모든 응답 DTO(KeywordCreateResponse 등)를 포함
import AISL.KNOCK_KNOCK.entity.NoteKeyword;
import AISL.KNOCK_KNOCK.security.CustomUserDetails;
import AISL.KNOCK_KNOCK.service.NoteKeywordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class NoteKeywordController {

    private final NoteKeywordService noteKeywordService;

    /**
     * [추가/확인] 키워드 생성
     * POST /notes/{noteId}/keywords
     */
    @PostMapping("/notes/{noteId}/keywords")
    @ResponseStatus(HttpStatus.CREATED)
    public KeywordCreateResponse createKeyword(
            @PathVariable Long noteId,
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody KeywordCreateRequest request
    ) {
        // Service에서 저장 후 Entity 반환
        NoteKeyword savedKeyword = noteKeywordService.createKeyword(noteId, principal.getId(), request);
        // Entity를 Response DTO로 변환하여 반환
        return KeywordCreateResponse.from(savedKeyword);
    }

    /**
     * [추가/확인] 특정 노트의 키워드 전체 조회
     * GET /notes/{noteId}/keywords
     */
    @GetMapping("/notes/{noteId}/keywords")
    public List<KeywordCreateResponse> getKeywords(
            @PathVariable Long noteId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        // Service에서 조회한 Entity 리스트를 DTO 리스트로 변환하여 반환
        return noteKeywordService.getKeywords(noteId, principal.getId())
                .stream()
                .map(KeywordCreateResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 키워드 삭제
     * DELETE /notes/{noteId}/keywords/{keywordId}
     */
    @DeleteMapping("/notes/{noteId}/keywords/{keywordId}")
    public KeywordDeleteResponse deleteKeyword(
            @PathVariable Long noteId,
            @PathVariable Long keywordId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        noteKeywordService.deleteKeyword(noteId, keywordId, principal.getId());
        // 외부 KeywordDeleteResponse.java 파일의 정적 메서드 사용
        return KeywordDeleteResponse.of(keywordId);
    }

    /**
     * 자주 틀린 단어 조회
     * GET /wrong-keywords?noteId=...
     */
    @GetMapping("/wrong-keywords")
    public WrongKeywordListResponse getWrongKeywords(
            @RequestParam Long noteId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        List<WrongKeywordResponse> wrongKeywords = noteKeywordService.getWrongKeywords(noteId, principal.getId());

        // 리스트를 WrongKeywordListResponse로 감싸서 JSON 규격에 맞게 반환
        return WrongKeywordListResponse.of(wrongKeywords);
    }

}