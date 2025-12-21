package AISL.KNOCK_KNOCK.dto.request;

import lombok.Getter;


@Getter
public class QuizSessionCreateRequest {
    private Long noteId;
    private String mode; // ALL_TRY / PART_TRY
}
