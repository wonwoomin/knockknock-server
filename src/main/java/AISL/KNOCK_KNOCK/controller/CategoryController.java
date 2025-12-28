package AISL.KNOCK_KNOCK.controller;

import AISL.KNOCK_KNOCK.dto.category.CategoryCreateRequest;
import AISL.KNOCK_KNOCK.dto.category.CategoryDeleteResponse;
import AISL.KNOCK_KNOCK.dto.category.CategoryListResponseDto;
import AISL.KNOCK_KNOCK.dto.category.CategoryReorderRequest;
import AISL.KNOCK_KNOCK.dto.category.CategoryReorderResponse;
import AISL.KNOCK_KNOCK.dto.category.CategoryResponseDto;
import AISL.KNOCK_KNOCK.dto.category.CategoryUpdateRequest;
import AISL.KNOCK_KNOCK.security.CustomUserDetails;
import AISL.KNOCK_KNOCK.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    // 카테고리 전체 조회
    @GetMapping("/categories")
    public CategoryListResponseDto getCategories(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        Long userId = principal.getId();
        List<CategoryResponseDto> categoryDtos = categoryService.getCategories(userId);
        return new CategoryListResponseDto(categoryDtos);
    }

    // 카테고리 생성
    @PostMapping("/categories")
    public CategoryResponseDto createCategory(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody CategoryCreateRequest request
    ) {
        Long userId = principal.getId();
        return categoryService.createCategory(userId, request);
    }

    // 카테고리 이름 수정
    @PatchMapping("/categories/{categoryId}")
    public CategoryResponseDto updateCategory(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long categoryId,
            @Valid @RequestBody CategoryUpdateRequest request
    ) {
        Long userId = principal.getId();
        return categoryService.updateCategoryName(userId, categoryId, request);
    }

    // 카테고리 순서 변경
    @PatchMapping("/categories/reorder")
    public CategoryReorderResponse reorderCategories(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody List<CategoryReorderRequest> requests
    ) {
        Long userId = principal.getId();
        return categoryService.reorderCategories(userId, requests);
    }

    // 카테고리 삭제
    @DeleteMapping("/categories/{categoryId}")
    public CategoryDeleteResponse deleteCategory(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long categoryId
    ) {
        Long userId = principal.getId();
        return categoryService.deleteCategory(userId, categoryId);
    }
}
