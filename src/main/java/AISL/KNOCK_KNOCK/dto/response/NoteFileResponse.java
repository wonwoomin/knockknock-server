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
    private String storedPath;    // URL로 내려줌
    private Long fileSize;        // 파일 크기(byte)
    private LocalDateTime createdAt;
}
