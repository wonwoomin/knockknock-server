package AISL.KNOCK_KNOCK.controller;

import AISL.KNOCK_KNOCK.dto.response.RecentSessionsResponse;
import AISL.KNOCK_KNOCK.dto.response.record.NoteRecordResponse;
import AISL.KNOCK_KNOCK.exception.ApiException;
import AISL.KNOCK_KNOCK.security.CustomUserDetails;
import AISL.KNOCK_KNOCK.service.RecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/records")
public class RecordController {

    private final RecordService recordService;

    @GetMapping("/notes/{noteId}")
    public ResponseEntity<NoteRecordResponse> getNoteRecord(
            @PathVariable("noteId") Long noteId,
            Authentication authentication
    ) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails principal)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }

        NoteRecordResponse response = recordService.getNoteRecord(noteId, principal.getId());
        return ResponseEntity.ok(response);
    }
    @GetMapping("/recent-sessions")
    public ResponseEntity<RecentSessionsResponse> getRecentSessions(
            Authentication authentication,
            @RequestParam(required = false, defaultValue = "10") int limit
    ) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails principal)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }

        RecentSessionsResponse response = recordService.getRecentSessions(principal.getId(), limit);
        return ResponseEntity.ok(response);
    }
}
