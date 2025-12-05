package AISL.KNOCK_KNOCK.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class NoteFileResponse {

    private Long id;              // 파일 ID
    private Long noteId;          // 노트 ID
    private String originalName;  // 원본 파일명
    private String storedPath;    // 서버에 저장된 경로 또는 URL (예: /uploads/uuid.png)
    private Long fileSize;        // 파일 크기(byte)
    private LocalDateTime createdAt;
}
