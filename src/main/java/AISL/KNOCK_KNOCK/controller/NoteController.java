package AISL.KNOCK_KNOCK.controller;

import AISL.KNOCK_KNOCK.dto.request.NoteCreateRequest;
import AISL.KNOCK_KNOCK.dto.request.NoteMoveRequest;
import AISL.KNOCK_KNOCK.dto.request.NoteReorderRequest;
import AISL.KNOCK_KNOCK.dto.request.NoteUpdateRequest;
import AISL.KNOCK_KNOCK.dto.response.*;
import AISL.KNOCK_KNOCK.security.CustomUserDetails;
import AISL.KNOCK_KNOCK.service.NoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    // 노트 목록 조회 (로그인 유저 기준)
    @GetMapping("/notes")
    public List<NoteListResponse> getNotes(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam(required = false) Long categoryId
    ) {
        Long userId = principal.getId();
        return noteService.getNotes(userId, categoryId);
    }

    // 노트 상세 조회
    @GetMapping("/notes/{noteId}")
    public NoteDetailResponse getNoteDetail(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long noteId
    ) {
        Long userId = principal.getId();
        return noteService.getNoteDetail(userId, noteId);
    }

    // ✅ 최근 사용 노트 목록 조회 (로그인 유저 기준, 최근 노트 2개 조회)
    @GetMapping("/notes/recent")
    public List<NoteListResponse> getRecentNotes(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        Long userId = principal.getId();
        return noteService.getRecentNotes(userId);
    }

    // 노트 생성
    @PostMapping("/notes")
    public NoteCreateResponse createNote(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody NoteCreateRequest request
    ) {
        Long userId = principal.getId();
        return noteService.createNote(userId, request);
    }

    // 노트 제목, 본문 수정
    @PatchMapping("/notes/{noteId}")
    public NoteUpdateResponse updateNote(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long noteId,
            @RequestBody NoteUpdateRequest request
    ) {
        Long userId = principal.getId();
        return noteService.updateNote(userId, noteId, request);
    }

    // 노트 이동
    @PatchMapping("/notes/move")
    public NoteMoveResponse moveNotes(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody NoteMoveRequest request
    ) {
        Long userId = principal.getId();
        return noteService.moveNotes(userId, request);
    }

    // 노트 순서 재정렬
    @PatchMapping("/notes/reorder")
    public NoteReorderResponse reorderNotes(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody NoteReorderRequest request
    ) {
        Long userId = principal.getId();
        return noteService.reorderNotes(userId, request);
    }

    // 노트 삭제
    @DeleteMapping("/notes/{noteId}")
    public ResponseEntity<NoteDeleteResponse> deleteNote(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long noteId
    ) {
        Long userId = principal.getId();
        NoteDeleteResponse response = noteService.deleteNote(userId, noteId);
        return ResponseEntity.ok(response);
    }
}
