package AISL.KNOCK_KNOCK.repository;
//노트를 찾기 위한 레포지토리 노트 조회/소유자 확인
//역할:
//
//        노트 존재 여부 확인
//
//        노트 소유자(userId) 확인
//
//        ✦ 키워드 생성/조회에서 반드시 필요한 역할 수행
import AISL.KNOCK_KNOCK.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteRepository extends JpaRepository<Note, Long> {
}
