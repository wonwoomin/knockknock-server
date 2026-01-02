package AISL.KNOCK_KNOCK.repository;

import AISL.KNOCK_KNOCK.entity.Category;
import AISL.KNOCK_KNOCK.entity.Note;
import AISL.KNOCK_KNOCK.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {

    List<Note> findByUserOrderByLastViewedAtDesc(User user, Pageable pageable);

//     * ✅ 열람 시 lastViewedAt만 갱신
//     * - MySQL의 ON UPDATE CURRENT_TIMESTAMP 때문에 updatedAt이 같이 바뀌는 걸 방지하려면 이 방식 권장
//     * - updated_at = updated_at 을 명시해서 자동 갱신을 최대한 막는다
//     */
    @Modifying(flushAutomatically = true) // clearAutomatically 제거
    @Query(value = """
        UPDATE note
        SET last_viewed_at = :now,
            updated_at = updated_at
        WHERE id = :noteId
          AND user_id = :userId
    """, nativeQuery = true)
    int touchLastViewedAt(@Param("userId") Long userId,
                          @Param("noteId") Long noteId,
                          @Param("now") LocalDateTime now);

    // 특정 유저 + 특정 카테고리
    List<Note> findByUserAndCategoryOrderBySortOrderAscUpdatedAtDesc(User user, Category category);

    // 특정 유저 + 미분류
    List<Note> findByUserAndCategoryIsNullOrderBySortOrderAscUpdatedAtDesc(User user);

    @Query("select coalesce(max(n.sortOrder), 0) from Note n where n.user = :user and n.category = :category")
    int findMaxSortOrderByUserAndCategory(@Param("user") User user, @Param("category") Category category);

    @Query("select coalesce(max(n.sortOrder), 0) from Note n where n.user = :user and n.category is null")
    int findMaxSortOrderByUserAndUncategorized(@Param("user") User user);


}
