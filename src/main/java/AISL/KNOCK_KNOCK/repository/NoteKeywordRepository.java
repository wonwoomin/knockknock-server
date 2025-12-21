package AISL.KNOCK_KNOCK.repository;

import AISL.KNOCK_KNOCK.entity.NoteKeyword;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteKeywordRepository extends JpaRepository<NoteKeyword, Long> {
    List<NoteKeyword> findAllByNote_Id(Long noteId);
}
