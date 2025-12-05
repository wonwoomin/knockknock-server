package AISL.KNOCK_KNOCK.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class NoteUpdateResponse {

    private Long id;             // 노트 ID
    private String title;        // 최신 제목
    private LocalDateTime updatedAt; // 마지막 수정 시각
}
