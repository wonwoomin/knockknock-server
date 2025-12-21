package AISL.KNOCK_KNOCK.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class QuizSessionCreateResponse {

    private Long sessionId;
    private Long noteId;
    private String mode;
    private List<QuestionDto> questions;

    @Getter
    @Builder
    public static class QuestionDto {
        private Long questionId;
        private Long keywordId;
        private String keywordText;
        private Integer startOffset;
        private Integer endOffset;
    }
}
