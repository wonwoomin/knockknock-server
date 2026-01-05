package AISL.KNOCK_KNOCK.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class NoteFileDeleteResponse {
    private String message;
    private Long fileId;
}
