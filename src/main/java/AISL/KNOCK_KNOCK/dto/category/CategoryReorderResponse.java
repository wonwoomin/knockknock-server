package AISL.KNOCK_KNOCK.dto.category;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CategoryReorderResponse {
    private boolean success;
    private int updatedCount;
}
