package AISL.KNOCK_KNOCK.repository;

import AISL.KNOCK_KNOCK.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    // user_id 기준으로 전체 카테고리 정렬 조회
    List<Category> findByUserIdOrderBySortOrderAsc(Long userId);

    // user_id 기준으로 sortOrder가 가장 큰 카테고리 1개 조회
    Optional<Category> findTopByUserIdOrderBySortOrderDesc(Long userId);

    // userId + id 목록으로 카테고리들 조회
    List<Category> findByUserIdAndIdIn(Long userId, List<Long> ids);
}
