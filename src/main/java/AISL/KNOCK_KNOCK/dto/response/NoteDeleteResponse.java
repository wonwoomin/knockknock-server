package AISL.KNOCK_KNOCK.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NoteDeleteResponse {

    private Long noteId;   // 삭제된 노트 ID
    private String message; // 응답 메시지 (예: "노트가 삭제되었습니다.")
}
