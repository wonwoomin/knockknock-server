package AISL.KNOCK_KNOCK.controller;

import AISL.KNOCK_KNOCK.dto.request.MemorizationSessionCreateRequest;
import AISL.KNOCK_KNOCK.dto.request.MemorizationSessionUpdateRequest;
// ✅ [추가] PATCH 요청용 DTO

import AISL.KNOCK_KNOCK.dto.response.MemorizationSessionResponse;
import AISL.KNOCK_KNOCK.entity.MemorizationSession;
import AISL.KNOCK_KNOCK.security.CustomUserDetails;
// ✅ [수정] 실제 principal 타입으로 통일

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

    /* =========================
     * 암기 세션 생성
     * POST /memorization-sessions
     * ========================= */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemorizationSessionResponse create(
            @RequestBody @Valid MemorizationSessionCreateRequest request,

            // ✅ [수정]
            // 기존: @AuthenticationPrincipal User user
            // 변경: CustomUserDetails로 통일
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        // ✅ [수정]
        // user 엔티티 대신 userId 기반으로 서비스 호출
        MemorizationSession session =
                memorizationSessionService.create(
                        request.getNoteId(),
                        principal.getId()
                );

        return MemorizationSessionResponse.from(session);
    }

    /* =========================
     * 암기 세션 이어하기 조회
     * GET /memorization-sessions/{sessionId}
     * ========================= */
    @GetMapping("/{sessionId}")
    public MemorizationSessionResponse get(
            @PathVariable Long sessionId,

            // ✅ [수정]
            // principal 타입 통일
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        MemorizationSession session =
                memorizationSessionService.getSession(
                        sessionId,
                        principal.getId() // userId 기반 권한 체크
                );

        return MemorizationSessionResponse.from(session);
    }

    /* =========================
     * 암기 세션 자동 저장 / 부분 수정
     * PATCH /memorization-sessions/{sessionId}
     * ========================= */
    @PatchMapping("/{sessionId}")
    public MemorizationSessionResponse update(
            @PathVariable Long sessionId,

            // ✅ [추가]
            // 프론트 자동저장용 PATCH 요청 DTO
            @RequestBody @Valid MemorizationSessionUpdateRequest request,

            // ✅ [추가]
            // 다른 API들과 동일하게 CustomUserDetails 사용
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        // ✅ [추가]
        // Service의 기존 updateSession 메서드 호출
        // userId 기준으로 권한 체크 수행
        MemorizationSession session =
                memorizationSessionService.updateSession(
                        sessionId,
                        request,
                        principal.getId()
                );

        return MemorizationSessionResponse.from(session);
    }
}
