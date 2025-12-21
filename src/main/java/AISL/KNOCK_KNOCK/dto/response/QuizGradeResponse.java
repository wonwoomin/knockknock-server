package AISL.KNOCK_KNOCK.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class QuizGradeResponse {

    private Long sessionId;
    private Long noteId;
    private Integer correctCount;
    private Integer incorrectCount;
    private Double accuracy;
    private String status;          // 항상 "GRADED"
    private LocalDateTime finishedAt;
}
