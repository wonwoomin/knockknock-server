package AISL.KNOCK_KNOCK.controller;

import AISL.KNOCK_KNOCK.dto.category.CategoryCreateRequest;
import AISL.KNOCK_KNOCK.dto.category.CategoryListResponseDto;
import AISL.KNOCK_KNOCK.dto.category.CategoryResponseDto;
import AISL.KNOCK_KNOCK.dto.category.CategoryUpdateRequest;
import AISL.KNOCK_KNOCK.dto.category.CategoryReorderRequest;
import AISL.KNOCK_KNOCK.dto.category.CategoryReorderResponse;
import AISL.KNOCK_KNOCK.dto.category.CategoryDeleteResponse;
import AISL.KNOCK_KNOCK.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    // 카테고리 전체 조회
    @GetMapping("/categories")
    public CategoryListResponseDto getCategories() {
        Long testUserId = 1L; // TODO: 나중에 세션/로그인 붙일 때 userId 교체
        List<CategoryResponseDto> categoryDtos =
                categoryService.getCategories(testUserId);
        return new CategoryListResponseDto(categoryDtos);
    }

    // 카테고리 생성
    @PostMapping("/categories")
    public CategoryResponseDto createCategory(
            @Valid @RequestBody CategoryCreateRequest request
    ) {
        Long testUserId = 1L;  // TODO: 세션 userId 로 교체
        return categoryService.createCategory(testUserId, request);
    }

    // 카테고리 이름 수정
    @PatchMapping("/categories/{categoryId}")
    public CategoryResponseDto updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody CategoryUpdateRequest request
    ) {
        Long testUserId = 1L;  // TODO: 세션 userId 로 교체
        return categoryService.updateCategoryName(testUserId, categoryId, request);
    }

    // 카테고리 순서 변경
    @PatchMapping("/categories/reorder")
    public CategoryReorderResponse reorderCategories(
            @RequestBody List<CategoryReorderRequest> requests
    ) {
        Long testUserId = 1L;  // TODO: 나중에 세션 userId 로 교체
        return categoryService.reorderCategories(testUserId, requests);
    }

    // 카테고리 삭제
    @DeleteMapping("/categories/{categoryId}")
    public CategoryDeleteResponse deleteCategory(
            @PathVariable Long categoryId
    ) {
        Long testUserId = 1L;  // TODO: 세션 userId 로 변경
        return categoryService.deleteCategory(testUserId, categoryId);
    }

}
