package AISL.KNOCK_KNOCK.repository;

import AISL.KNOCK_KNOCK.entity.Category;
import AISL.KNOCK_KNOCK.entity.Note;
import AISL.KNOCK_KNOCK.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {


    // 특정 유저 + 특정 카테고리
    List<Note> findByUserAndCategoryOrderBySortOrderAscUpdatedAtDesc(User user, Category category);

    // 특정 유저 + 미분류
    List<Note> findByUserAndCategoryIsNullOrderBySortOrderAscUpdatedAtDesc(User user);

    @Query("select coalesce(max(n.sortOrder), 0) from Note n where n.user = :user and n.category = :category")
    int findMaxSortOrderByUserAndCategory(@Param("user") User user, @Param("category") Category category);

    @Query("select coalesce(max(n.sortOrder), 0) from Note n where n.user = :user and n.category is null")
    int findMaxSortOrderByUserAndUncategorized(@Param("user") User user);


}
