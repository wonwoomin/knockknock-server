package AISL.KNOCK_KNOCK.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;


@Getter
@Setter
public class QuizGradeRequest {

    private List<AnswerDto> answers;

    @Getter
    @Setter
    public static class AnswerDto {
        private Long questionId;
        private String userAnswer;
    }
}