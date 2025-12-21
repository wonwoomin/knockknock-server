package AISL.KNOCK_KNOCK.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class QuizSessionDetailResponse {

    private Long sessionId;
    private Long noteId;
    private String mode;
    private String status; // IN_PROGRESS / GRADED
    private List<QuizQuestionResponse> questions;
}
