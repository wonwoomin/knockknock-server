package AISL.KNOCK_KNOCK.controller;

import AISL.KNOCK_KNOCK.dto.request.QuizGradeRequest;
import AISL.KNOCK_KNOCK.dto.request.QuizSessionCreateRequest;
import AISL.KNOCK_KNOCK.dto.response.QuizGradeResponse;
import AISL.KNOCK_KNOCK.dto.response.QuizSessionCreateResponse;
import AISL.KNOCK_KNOCK.dto.response.QuizSessionDetailResponse;
import AISL.KNOCK_KNOCK.security.CustomUserDetails;
import AISL.KNOCK_KNOCK.service.QuizSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/quiz-sessions")
@RequiredArgsConstructor
public class QuizSessionController {

    private final QuizSessionService quizSessionService;

    // 1) 퀴즈 세션 생성
    @PostMapping
    public ResponseEntity<QuizSessionCreateResponse> create(
            @RequestBody QuizSessionCreateRequest req,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        Long userId = principal.getId();
        return ResponseEntity.ok(quizSessionService.createSession(userId, req));
    }

    // 2) 세션 상세 조회
    @GetMapping("/{sessionId}")
    public ResponseEntity<QuizSessionDetailResponse> detail(
            @PathVariable Long sessionId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        Long userId = principal.getId();
        return ResponseEntity.ok(quizSessionService.getSessionDetail(userId, sessionId));
    }

    /**
     * 일괄 채점 (grade 버튼)
     * POST /quiz-sessions/{sessionId}/grade
     */
    @PostMapping("/{sessionId}/grade")
    public ResponseEntity<QuizGradeResponse> gradeSession(
            @PathVariable Long sessionId,
            @RequestBody QuizGradeRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        // TODO: 실제 구현에서는 SecurityContext에서 userId를 꺼내야 함
        Long currentUserId = principal.getId();

        QuizGradeResponse response =
                quizSessionService.gradeSession(currentUserId, sessionId, request);

        return ResponseEntity.ok(response);
    }
}