package AISL.KNOCK_KNOCK.dto.category;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class CategoryListResponseDto {

    private List<CategoryResponseDto> categories;
}
