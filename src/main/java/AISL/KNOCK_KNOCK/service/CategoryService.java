package AISL.KNOCK_KNOCK.service;

import java.util.Map;
import java.util.stream.Collectors;
import AISL.KNOCK_KNOCK.dto.category.CategoryCreateRequest;
import AISL.KNOCK_KNOCK.dto.category.CategoryResponseDto;
import AISL.KNOCK_KNOCK.dto.category.CategoryUpdateRequest;
import AISL.KNOCK_KNOCK.dto.category.CategoryReorderRequest;
import AISL.KNOCK_KNOCK.dto.category.CategoryReorderResponse;
import AISL.KNOCK_KNOCK.dto.category.CategoryDeleteResponse;
import AISL.KNOCK_KNOCK.entity.Category;
import AISL.KNOCK_KNOCK.entity.User;
import AISL.KNOCK_KNOCK.repository.CategoryRepository;
import AISL.KNOCK_KNOCK.repository.UserRepository;
import AISL.KNOCK_KNOCK.exception.ApiException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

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

    // 카테고리 전체 조회
    @Transactional(readOnly = true)
    public List<CategoryResponseDto> getCategories(Long userId) {
        List<Category> categories =
                categoryRepository.findByUserIdOrderBySortOrderAsc(userId);

        return categories.stream()
                .map(CategoryResponseDto::from)
                .toList();
    }

    // 카테고리 생성
    @Transactional
    public CategoryResponseDto createCategory(Long userId, @Valid CategoryCreateRequest request) {

        // 1. 유저 조회
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다. userId=" + userId));

        // 2. 현재 카테고리 중 가장 큰 sortOrder 조회 → 다음 순번 계산
        int nextSortOrder = categoryRepository
                .findTopByUserIdOrderBySortOrderDesc(userId)
                .map(Category::getSortOrder)
                .map(max -> max + 1)
                .orElse(0);

        // 3. 새 카테고리 생성
        LocalDateTime now = LocalDateTime.now();
        Category category = Category.builder()
                .user(user)
                .name(request.getName())
                .sortOrder(nextSortOrder)
                .createdAt(now)
                .updatedAt(now)
                .build();

        // 4. 저장 후 DTO 변환
        Category saved = categoryRepository.save(category);
        return CategoryResponseDto.from(saved);
    }

    // 카테고리 이름 수정
    @Transactional
    public CategoryResponseDto updateCategoryName(
            Long userId,
            Long categoryId,
            @Valid CategoryUpdateRequest request   // ← @Valid 붙여서 시그니처 완전히 일치
    ) {
        // 1. 카테고리 조회
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 카테고리입니다. id=" + categoryId));

        // 2. 사용자 소유 여부 확인
        if (!category.getUser().getId().equals(userId)) {
            throw new IllegalStateException("본인의 카테고리만 수정할 수 있습니다.");
        }

        // 3. 이름 변경
        category.setName(request.getName());
        category.setUpdatedAt(LocalDateTime.now());

        // 4. 저장 후 DTO 변환
        Category saved = categoryRepository.save(category);
        return CategoryResponseDto.from(saved);
    }

    // 카테고리 순서변경
    @Transactional
    public CategoryReorderResponse reorderCategories(Long userId, List<CategoryReorderRequest> requests) {

        if (requests == null || requests.isEmpty()) {
            return new CategoryReorderResponse(true, 0);
        }

        // 1. ID 목록 추출
        List<Long> ids = requests.stream()
                .map(CategoryReorderRequest::getId)
                .toList();

        // 2. 해당 유저의 카테고리들만 조회 (소유 검증 겸용)
        List<Category> categories = categoryRepository.findByUserIdAndIdIn(userId, ids);

        if (categories.size() != ids.size()) {
            throw new IllegalArgumentException("요청한 카테고리 중 일부는 존재하지 않거나 해당 사용자의 소유가 아닙니다.");
        }

        // 3. id → Category 매핑
        Map<Long, Category> categoryMap = categories.stream()
                .collect(Collectors.toMap(Category::getId, c -> c));

        int updatedCount = 0;
        LocalDateTime now = LocalDateTime.now();

        // 4. 요청 순서대로 sortOrder 업데이트
        for (CategoryReorderRequest req : requests) {
            Category category = categoryMap.get(req.getId());
            if (category == null) {
                throw new IllegalArgumentException("존재하지 않는 카테고리입니다. id=" + req.getId());
            }

            category.setSortOrder(req.getSortOrder());
            category.setUpdatedAt(now);
            updatedCount++;
        }

        // JPA dirty checking 으로 자동 UPDATE
        return new CategoryReorderResponse(true, updatedCount);
    }

    // 카테고리 삭제
    @Transactional
    public CategoryDeleteResponse deleteCategory(Long userId, Long categoryId) {

        // 1. 카테고리 조회
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 카테고리입니다. id=" + categoryId));

        // 2. 사용자 소유 여부 확인
        if (!category.getUser().getId().equals(userId)) {
            throw new IllegalStateException("본인의 카테고리만 삭제할 수 있습니다.");
        }

        // 3. 카테고리 삭제 → CascadeType.REMOVE 덕분에 노트도 자동 삭제
        categoryRepository.delete(category);

        return new CategoryDeleteResponse("카테고리와 해당 카테고리의 모든 노트가 삭제되었습니다.");
    }
}
