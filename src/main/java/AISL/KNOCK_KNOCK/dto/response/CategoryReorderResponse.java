package AISL.KNOCK_KNOCK.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CategoryReorderResponse {
    private boolean success;
    private int updatedCount;
}
