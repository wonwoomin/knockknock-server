//package AISL.KNOCK_KNOCK;
//
//import AISL.KNOCK_KNOCK.entity.*;
//import AISL.KNOCK_KNOCK.repository.*;
//import lombok.RequiredArgsConstructor;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.context.annotation.Profile;
//import org.springframework.stereotype.Component;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDateTime;
//
//@Component
//@RequiredArgsConstructor
//public class DummyNoteDataInitializer implements CommandLineRunner {
//
//    private final UserRepository userRepository;
//    private final CategoryRepository categoryRepository;
//    private final NoteRepository noteRepository;
//    private final NoteKeywordRepository noteKeywordRepository;
//    private final NoteFileRepository noteFileRepository;
//
//    @Override
//    @Transactional
//    public void run(String... args) {
//
//        // 이미 노트가 있으면 더미 데이터 안 넣음
//        if (noteRepository.count() > 0) {
//            return;
//        }
//
//        LocalDateTime now = LocalDateTime.now();
//
//        // 0) 유저 1명 생성
//        User user = User.builder()
//                .email("test@knock.com")
//                .password("{noop}test1234") // 테스트용, 나중에 BCrypt로 변경
//                .name("테스트 유저")
//                .createdAt(now.minusDays(7))
//                .updatedAt(now.minusDays(7))
//                .build();
//
//        user = userRepository.save(user);
//
//        // 1) 카테고리 2개 생성
//        Category dbCategory = Category.builder()
//                .user(user)
//                .name("데이터베이스")
//                .sortOrder(1)
//                .createdAt(now.minusDays(5))
//                .updatedAt(now.minusDays(5))
//                .build();
//
//        dbCategory = categoryRepository.save(dbCategory);
//
//        Category osCategory = Category.builder()
//                .user(user)
//                .name("운영체제")
//                .sortOrder(2)
//                .createdAt(now.minusDays(4))
//                .updatedAt(now.minusDays(4))
//                .build();
//
//        osCategory = categoryRepository.save(osCategory);
//
//        // 2) 노트 4개 + 미분류 2개 생성
//        Note noteDb1 = Note.builder()
//                .user(user)
//                .category(dbCategory)
//                .title("트랜잭션 정리")
//                .contentHtml("<p>트랜잭션은 ACID 특성을 가진다.</p>")
//                .sortOrder(1)
//                .createdAt(now.minusDays(3))
//                .updatedAt(now.minusDays(1))
//                .build();
//
//        noteDb1 = noteRepository.save(noteDb1);
//
//        Note noteDb2 = Note.builder()
//                .user(user)
//                .category(dbCategory)
//                .title("인덱스 정리")
//                .contentHtml("<p>인덱스는 조회 성능을 향상시키지만, 쓰기 비용이 증가한다.</p>")
//                .sortOrder(2)
//                .createdAt(now.minusDays(2))
//                .updatedAt(now)
//                .build();
//
//        noteDb2 = noteRepository.save(noteDb2);
//
//        Note noteOs1 = Note.builder()
//                .user(user)
//                .category(osCategory)
//                .title("프로세스 vs 스레드")
//                .contentHtml("<p>프로세스는 독립된 메모리 공간을 사용하고, 스레드는 프로세스 내에서 자원을 공유한다.</p>")
//                .sortOrder(1)
//                .createdAt(now.minusDays(4))
//                .updatedAt(now.minusDays(2))
//                .build();
//
//        noteOs1 = noteRepository.save(noteOs1);
//
//        Note noteOs2 = Note.builder()
//                .user(user)
//                .category(osCategory)
//                .title("메모리 관리 기법")
//                .contentHtml("<p>페이징과 세그멘테이션으로 메모리를 효율적으로 관리한다.</p>")
//                .sortOrder(2)
//                .createdAt(now.minusDays(3))
//                .updatedAt(now.minusDays(1))
//                .build();
//
//        noteOs2 = noteRepository.save(noteOs2);
//
//        // 미분류 노트들 (category = null)
//        Note noteNoCat1 = Note.builder()
//                .user(user)
//                .category(null)
//                .title("미분류 노트 1")
//                .contentHtml("<p>아직 카테고리를 정하지 않은 노트입니다.</p>")
//                .sortOrder(1)
//                .createdAt(now.minusDays(1))
//                .updatedAt(now.minusDays(1))
//                .build();
//
//        noteNoCat1 = noteRepository.save(noteNoCat1);
//
//        Note noteNoCat2 = Note.builder()
//                .user(user)
//                .category(null)
//                .title("미분류 노트 2")
//                .contentHtml("<p>두 번째 미분류 노트입니다.</p>")
//                .sortOrder(2)
//                .createdAt(now)
//                .updatedAt(now)
//                .build();
//
//        noteNoCat2 = noteRepository.save(noteNoCat2);
//
//        // 3) 키워드 더미 (노트 상세 조회용)
//        NoteKeyword kw1 = NoteKeyword.builder()
//                .note(noteDb1)
//                .keywordText("트랜잭션")
//                .startOffset(0)
//                .endOffset(4)
//                .createdAt(now.minusDays(3))
//                .build();
//
//        noteKeywordRepository.save(kw1);
//
//        NoteKeyword kw2 = NoteKeyword.builder()
//                .note(noteDb1)
//                .keywordText("ACID")
//                .startOffset(10)
//                .endOffset(14)
//                .createdAt(now.minusDays(3))
//                .build();
//
//        noteKeywordRepository.save(kw2);
//
//        NoteKeyword kw3 = NoteKeyword.builder()
//                .note(noteOs1)
//                .keywordText("프로세스")
//                .startOffset(0)
//                .endOffset(4)
//                .createdAt(now.minusDays(4))
//                .build();
//
//        noteKeywordRepository.save(kw3);
//
//        // 4) 파일 더미 (이미지 첨부만)
//        NoteFile file1 = NoteFile.builder()
//                .note(noteDb1)
//                .originalName("transaction.png")
//                .storedPath("/uploads/notes/" + noteDb1.getId() + "/transaction.png")
//                .fileSize(123456L)
//                .createdAt(now.minusDays(2))
//                .build();
//
//        noteFileRepository.save(file1);
//
//        NoteFile file2 = NoteFile.builder()
//                .note(noteOs1)
//                .originalName("process-thread.png") // ← 이미지로 변경
//                .storedPath("/uploads/notes/" + noteOs1.getId() + "/process-thread.png")
//                .fileSize(987654L)
//                .createdAt(now.minusDays(2))
//                .build();
//
//        noteFileRepository.save(file2);
//    }
//}
