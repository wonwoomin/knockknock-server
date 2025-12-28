package AISL.KNOCK_KNOCK.dto.category;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CategoryReorderRequest {
    private Long id;        // 카테고리 ID
    private Integer sortOrder; // 새로 적용할 순서 (1부터 시작)
}
