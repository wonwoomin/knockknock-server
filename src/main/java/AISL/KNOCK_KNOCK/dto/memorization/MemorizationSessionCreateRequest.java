package AISL.KNOCK_KNOCK.dto.memorization;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class MemorizationSessionCreateRequest {

    @NotNull(message = "노트 ID를 입력하세요.")
    private Long noteId;
}
