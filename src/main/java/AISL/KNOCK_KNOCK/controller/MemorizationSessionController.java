package AISL.KNOCK_KNOCK.controller;

import AISL.KNOCK_KNOCK.dto.memorization.MemorizationSessionCreateRequest;
import AISL.KNOCK_KNOCK.dto.memorization.MemorizationSessionResponse;
import AISL.KNOCK_KNOCK.entity.MemorizationSession;
import AISL.KNOCK_KNOCK.entity.User;
import AISL.KNOCK_KNOCK.service.MemorizationSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/memorization-sessions")
public class MemorizationSessionController {

    private final MemorizationSessionService memorizationSessionService;

    /* 생성 */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemorizationSessionResponse create(
            @RequestBody @Valid MemorizationSessionCreateRequest request,
            @AuthenticationPrincipal User user
    ) {
        MemorizationSession session =
                memorizationSessionService.create(request.getNoteId(), user);

        return MemorizationSessionResponse.from(session);
    }

    /* 이어하기 조회 */
    @GetMapping("/{sessionId}")
    public MemorizationSessionResponse get(
            @PathVariable Long sessionId,
            @AuthenticationPrincipal User user
    ) {
        MemorizationSession session =
                memorizationSessionService.getSession(sessionId, user);

        return MemorizationSessionResponse.from(session);
    }
}
