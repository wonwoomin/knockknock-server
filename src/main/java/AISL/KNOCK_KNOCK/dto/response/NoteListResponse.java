package AISL.KNOCK_KNOCK.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NoteListResponse {

    private Long id;               // 노트 ID
    private String title;          // 노트 제목
    private Long categoryId;       // 카테고리 ID (미분류면 null)
//    private LocalDateTime updatedAt; // 마지막 수정 시각
}
