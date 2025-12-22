package AISL.KNOCK_KNOCK.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class NoteCreateResponse {

    private Long id;
    private String title;
    private Long categoryId;      // null이면 미분류
    private String contentHtml;   // 기본값 ""
    private LocalDateTime createdAt;
}
