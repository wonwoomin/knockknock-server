package AISL.KNOCK_KNOCK.dto.memorization;

import AISL.KNOCK_KNOCK.entity.MemorizationSession;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class MemorizationSessionResponse {

    private Long id;
    private Long noteId;
    private String status;
    private Integer progressLine;
    private String lastTypedText;
    private Integer totalLines;
    private LocalDateTime updatedAt;

    public static MemorizationSessionResponse from(MemorizationSession session) {
        return MemorizationSessionResponse.builder()
                .id(session.getId())
                .noteId(session.getNote().getId())
                .status(session.getStatus())
                .progressLine(session.getProgressLine())
                .lastTypedText(session.getLastTypedText())
                .totalLines(session.getTotalLines())
                .updatedAt(session.getUpdatedAt())
                .build();
    }
}
