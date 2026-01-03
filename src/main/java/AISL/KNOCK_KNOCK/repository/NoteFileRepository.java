package AISL.KNOCK_KNOCK.repository;

import AISL.KNOCK_KNOCK.entity.NoteFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteFileRepository extends JpaRepository<NoteFile, Long> {
//    List<NoteFile> findByNoteIdOrderByCreatedAtAsc(Long noteId);
}