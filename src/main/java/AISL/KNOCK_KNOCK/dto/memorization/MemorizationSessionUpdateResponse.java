package AISL.KNOCK_KNOCK.dto.memorization;

import AISL.KNOCK_KNOCK.entity.MemorizationSession;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class MemorizationSessionUpdateResponse {

    private Long id;
    private String status;
    private Integer progressLine;
    private LocalDateTime updatedAt;

    public static MemorizationSessionUpdateResponse from(MemorizationSession session) {
        return MemorizationSessionUpdateResponse.builder()
                .id(session.getId())
                .status(session.getStatus())
                .progressLine(session.getProgressLine())
                .updatedAt(session.getUpdatedAt())
                .build();
    }
}
