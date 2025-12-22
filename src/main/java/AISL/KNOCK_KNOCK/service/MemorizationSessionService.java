package AISL.KNOCK_KNOCK.service;

import AISL.KNOCK_KNOCK.dto.memorization.MemorizationSessionUpdateRequest;
import AISL.KNOCK_KNOCK.entity.MemorizationSession;
import AISL.KNOCK_KNOCK.entity.Note;
import AISL.KNOCK_KNOCK.entity.User;
import AISL.KNOCK_KNOCK.exception.ApiException;
import AISL.KNOCK_KNOCK.repository.MemorizationSessionRepository;
import AISL.KNOCK_KNOCK.repository.NoteRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class MemorizationSessionService {

    private final MemorizationSessionRepository memorizationSessionRepository;
    private final NoteRepository noteRepository;

    /* ==================================================
       POST /memorization-sessions
       암기 세션 시작
       ================================================== */
    public MemorizationSession create(Long noteId, User user) {

        if (noteId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "노트 ID를 입력하세요.");
        }

        Note note = noteRepository.findById(noteId)
                .orElseThrow(() ->
                        new ApiException(HttpStatus.NOT_FOUND, "노트를 찾을 수 없습니다.")
                );

        if (!note.getUser().getId().equals(user.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "시작 권한이 없습니다.");
        }

        String plainText = htmlToPlainText(note.getContentHtml());

        int totalLines = plainText.isBlank()
                ? 0
                : plainText.split("\\R").length;

        MemorizationSession session = MemorizationSession.builder()
                .user(user)
                .note(note)
                .status("IN_PROGRESS")
                .progressLine(0)
                .lastTypedText("")
                .totalLines(totalLines)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return memorizationSessionRepository.save(session);
    }

    /* ==================================================
       GET /memorization-sessions/{sessionId}
       이어하기 조회
       ================================================== */
    public MemorizationSession getSession(Long sessionId, User user) {

        MemorizationSession session = memorizationSessionRepository.findById(sessionId)
                .orElseThrow(() ->
                        new ApiException(HttpStatus.NOT_FOUND, "세션을 찾을 수 없습니다.")
                );

        if (!session.getUser().getId().equals(user.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "조회 권한이 없습니다.");
        }

        return session;
    }

    /* ==================================================
       PATCH /memorization-sessions/{sessionId}
       진행 상황 저장 (자동 저장 포함)
       ================================================== */
    public MemorizationSession updateSession(
            Long sessionId,
            MemorizationSessionUpdateRequest request,
            User user
    ) {
        if (request == null || request.hasNoUpdateField()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "수정할 값이 없습니다.");
        }

        MemorizationSession session = memorizationSessionRepository.findById(sessionId)
                .orElseThrow(() ->
                        new ApiException(HttpStatus.NOT_FOUND, "세션을 찾을 수 없습니다.")
                );

        if (!session.getUser().getId().equals(user.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "수정 권한이 없습니다.");
        }

        // PATCH: 전달된 값만 반영
        if (request.getProgressLine() != null) {
            session.setProgressLine(request.getProgressLine());
        }

        if (request.getLastTypedText() != null) {
            session.setLastTypedText(request.getLastTypedText());
        }

        session.setUpdatedAt(LocalDateTime.now());

        return memorizationSessionRepository.save(session);
    }

    /* ==================================================
       HTML → Plain Text (jsoup 미사용)
       ================================================== */
    private String htmlToPlainText(String html) {
        if (html == null || html.isBlank()) {
            return "";
        }

        return html
                // 줄바꿈 태그 처리
                .replaceAll("(?i)<br\\s*/?>", "\n")
                .replaceAll("(?i)</p>", "\n")
                .replaceAll("(?i)</div>", "\n")
                .replaceAll("(?i)</li>", "\n")

                // 나머지 태그 제거
                .replaceAll("<[^>]+>", "")

                // HTML 엔티티 최소 처리
                .replace("&nbsp;", " ")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&")

                // 연속 줄바꿈 정리
                .replaceAll("\\n{2,}", "\n")
                .trim();
    }
}
