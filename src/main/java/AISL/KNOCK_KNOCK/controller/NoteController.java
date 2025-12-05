package AISL.KNOCK_KNOCK.controller;

import AISL.KNOCK_KNOCK.dto.request.NoteCreateRequest;
import AISL.KNOCK_KNOCK.dto.request.NoteMoveRequest;
import AISL.KNOCK_KNOCK.dto.request.NoteReorderRequest;
import AISL.KNOCK_KNOCK.dto.request.NoteUpdateRequest;
import AISL.KNOCK_KNOCK.dto.response.*;
import AISL.KNOCK_KNOCK.service.NoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
//@Validated
public class NoteController {

    private final NoteService noteService;

    // 노트 목록 조회
    @GetMapping("/notes")
    public List<NoteListResponse> getNotes(
            @RequestParam(required = false) Long categoryId
    ) {
        return noteService.getNotes(categoryId);
    }

    // 노트 상세 조회
    @GetMapping("/notes/{noteId}")
    public NoteDetailResponse getNoteDetail(@PathVariable Long noteId) {
        return noteService.getNoteDetail(noteId);
    }

    // 노트 생성
    @PostMapping("/notes")
    public NoteCreateResponse createNote(
           @Valid @RequestBody NoteCreateRequest request
    ) {
        return noteService.createNote(request);
    }
    // 노트 제목, 본문 수정
    @PatchMapping("/notes/{noteId}")
    public NoteUpdateResponse updateNote(
            @PathVariable Long noteId,
            @RequestBody NoteUpdateRequest request
    ) {
        return noteService.updateNote(noteId, request);
    }
    // 노트 이동
    @PatchMapping("/notes/move")
    public NoteMoveResponse moveNotes(@Valid @RequestBody NoteMoveRequest request) {
        return noteService.moveNotes(request);
    }
    // 노트 순서 재정렬
    @PatchMapping("/notes/reorder")
    public NoteReorderResponse reorderNotes(@Valid @RequestBody NoteReorderRequest request) {
        return noteService.reorderNotes(request);
    }
    // 노트 삭제
    @DeleteMapping("/notes/{noteId}")
    public ResponseEntity<NoteDeleteResponse> deleteNote(@PathVariable Long noteId) {
        NoteDeleteResponse response = noteService.deleteNote(noteId);
        return ResponseEntity.ok(response);
    }
}
