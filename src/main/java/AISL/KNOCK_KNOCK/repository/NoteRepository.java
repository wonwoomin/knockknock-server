package AISL.KNOCK_KNOCK.repository;

import AISL.KNOCK_KNOCK.entity.Category;
import AISL.KNOCK_KNOCK.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {

    // 특정 카테고리의 노트 목록 (sortOrder → updatedAt 순으로)
    List<Note> findByCategoryOrderBySortOrderAscUpdatedAtDesc(Category category);

    List<Note> findByCategoryIsNullOrderBySortOrderAscUpdatedAtDesc();

    // 1) 특정 카테고리 안에서 최대 sortOrder 조회
    @Query("select coalesce(max(n.sortOrder), 0) from Note n where n.category = :category")
    int findMaxSortOrderByCategory(@Param("category") Category category);

    // 2) 미분류(카테고리 null) 노트들 중 최대 sortOrder 조회
    @Query("select coalesce(max(n.sortOrder), 0) from Note n where n.category is null")
    int findMaxSortOrderForUncategorized();
}
