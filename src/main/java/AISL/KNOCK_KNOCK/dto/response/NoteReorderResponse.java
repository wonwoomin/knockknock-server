package AISL.KNOCK_KNOCK.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class NoteReorderResponse {

    private boolean success;   // 항상 true
    private int updatedCount;  // 업데이트된 노트 개수
}
