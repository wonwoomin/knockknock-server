package AISL.KNOCK_KNOCK.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class QuizQuestionResponse {

    private Long id;
    private Long keywordId;
    private String questionText;
    private String answerText;
    private String userAnswer;
    private Boolean isCorrect;
}
