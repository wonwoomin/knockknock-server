package AISL.KNOCK_KNOCK.service;

import AISL.KNOCK_KNOCK.dto.request.CategoryCreateRequest;
import AISL.KNOCK_KNOCK.dto.request.CategoryReorderRequest;
import AISL.KNOCK_KNOCK.dto.request.CategoryUpdateRequest;
import AISL.KNOCK_KNOCK.dto.response.CategoryDeleteResponse;
import AISL.KNOCK_KNOCK.dto.response.CategoryReorderResponse;
import AISL.KNOCK_KNOCK.dto.response.CategoryResponseDto;
import AISL.KNOCK_KNOCK.entity.Category;
import AISL.KNOCK_KNOCK.entity.User;
import AISL.KNOCK_KNOCK.exception.ApiException;
import AISL.KNOCK_KNOCK.repository.CategoryRepository;
import AISL.KNOCK_KNOCK.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    private Category getOwnedCategory(Long userId, Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "카테고리를 찾을 수 없습니다. id=" + categoryId));

        if (!category.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "해당 카테고리에 접근할 권한이 없습니다.");
        }
        return category;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponseDto> getCategories(Long userId) {
        return categoryRepository.findByUserIdOrderBySortOrderAsc(userId).stream()
                .map(CategoryResponseDto::from)
                .toList();
    }

    @Transactional
    public CategoryResponseDto createCategory(Long userId, @Valid CategoryCreateRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "존재하지 않는 사용자입니다. userId=" + userId));

        int nextSortOrder = categoryRepository
                .findTopByUserIdOrderBySortOrderDesc(userId)
                .map(Category::getSortOrder)
                .map(max -> max + 1)
                .orElse(0);

        LocalDateTime now = LocalDateTime.now();

        Category category = Category.builder()
                .user(user)
                .name(request.getName())
                .sortOrder(nextSortOrder)
                .createdAt(now)
                .updatedAt(now)
                .build();

        return CategoryResponseDto.from(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponseDto updateCategoryName(Long userId, Long categoryId, @Valid CategoryUpdateRequest request) {
        Category category = getOwnedCategory(userId, categoryId);

        category.setName(request.getName());
        category.setUpdatedAt(LocalDateTime.now());

        return CategoryResponseDto.from(category);
    }

    @Transactional
    public CategoryReorderResponse reorderCategories(Long userId, List<CategoryReorderRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "카테고리 순서 변경 요청이 비어있습니다.");
        }

        List<Long> ids = requests.stream()
                .map(CategoryReorderRequest::getId)
                .toList();

        List<Category> categories = categoryRepository.findByUserIdAndIdIn(userId, ids);

        if (categories.size() != ids.size()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "요청한 카테고리 중 일부가 존재하지 않거나 사용자 소유가 아닙니다.");
        }

        Map<Long, Category> categoryMap = categories.stream()
                .collect(Collectors.toMap(Category::getId, c -> c));

        LocalDateTime now = LocalDateTime.now();
        int updatedCount = 0;

        for (CategoryReorderRequest req : requests) {
            Category c = categoryMap.get(req.getId());
            if (c == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "존재하지 않는 카테고리입니다. id=" + req.getId());
            }
            c.setSortOrder(req.getSortOrder());
            c.setUpdatedAt(now);
            updatedCount++;
        }

        return new CategoryReorderResponse(true, updatedCount);
    }

    @Transactional
    public CategoryDeleteResponse deleteCategory(Long userId, Long categoryId) {
        Category category = getOwnedCategory(userId, categoryId);

        categoryRepository.delete(category);

        return new CategoryDeleteResponse("카테고리와 해당 카테고리의 모든 노트가 삭제되었습니다.");
    }
}
