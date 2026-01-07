package AISL.KNOCK_KNOCK.repository;

import AISL.KNOCK_KNOCK.entity.NoteFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface NoteFileRepository extends JpaRepository<NoteFile, Long> {
//    List<NoteFile> findByNoteIdOrderByCreatedAtAsc(Long noteId);
    @Query("select nf.storedPath from NoteFile nf where nf.note.user.id = :userId")
    List<String> findAllStoredPathsByUserId(@Param("userId") Long userId);
}