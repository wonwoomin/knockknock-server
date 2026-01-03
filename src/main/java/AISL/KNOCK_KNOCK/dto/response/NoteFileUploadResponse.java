package AISL.KNOCK_KNOCK.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class NoteFileUploadResponse {
    private Long id;
    private Long noteId;
    private String originalName;
    private String storedPath; // 응답에서는 URL
    private Long fileSize;
    private LocalDateTime createdAt;
}
