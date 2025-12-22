package AISL.KNOCK_KNOCK.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class NoteReorderRequest {

    // 정렬 대상 카테고리 ID (미분류 정렬까지 쓰고 싶으면 null 허용)
    private Long categoryId;

    // 드래그 후 최종 순서대로 들어온 노트 ID 리스트
    @NotEmpty(message = "정렬할 노트 목록이 없습니다.")
    private List<@Valid NoteOrderItem> notes;

    @Getter
    @Setter
    @NoArgsConstructor
    public static class NoteOrderItem {

        @NotNull(message = "노트 ID(id)는 필수입니다.")
        private Long id;        // 노트 ID만 전달
    }
}
