package AISL.KNOCK_KNOCK.service;

import AISL.KNOCK_KNOCK.dto.request.NoteCreateRequest;
import AISL.KNOCK_KNOCK.dto.request.NoteMoveRequest;
import AISL.KNOCK_KNOCK.dto.request.NoteReorderRequest;
import AISL.KNOCK_KNOCK.dto.request.NoteUpdateRequest;
import AISL.KNOCK_KNOCK.dto.response.*;
import AISL.KNOCK_KNOCK.entity.*;
import AISL.KNOCK_KNOCK.exception.ApiException;
import AISL.KNOCK_KNOCK.repository.CategoryRepository;
import AISL.KNOCK_KNOCK.repository.NoteRepository;
import AISL.KNOCK_KNOCK.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class NoteService {

    private final CategoryRepository categoryRepository;
    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    private final S3StorageService s3StorageService;

    // 노트 목록 조회 (유저 + 카테고리 기준)
    @Transactional(readOnly = true)
    public List<NoteListResponse> getNotes(Long userId, Long categoryId) {

        // 비즈니스 메서드 안에서 직접 유저 조회
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "사용자를 찾을 수 없습니다."
                ));

        List<Note> notes;

        if (categoryId != null) {
            // 1) 카테고리 존재 체크
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ApiException(
                            HttpStatus.NOT_FOUND, "카테고리를 찾을 수 없습니다."
                    ));

            // 2) 해당 유저 + 카테고리의 노트 목록 조회
            // 레포지토리에서 조건 자체가 where n.user = :user 라서 → 로그인한 유저의 노트만 조회됨.
            notes = noteRepository
                    .findByUserAndCategoryOrderBySortOrderAscUpdatedAtDesc(user, category);

        } else {
            // 3) 해당 유저의 '미분류' 노트 목록 조회
            notes = noteRepository
                    .findByUserAndCategoryIsNullOrderBySortOrderAscUpdatedAtDesc(user);
        }

        // 엔티티 → DTO 변환
        return notes.stream()
                .map(note -> NoteListResponse.builder()
                        .id(note.getId())
                        .title(note.getTitle())
                        .categoryId(
                                note.getCategory() != null ? note.getCategory().getId() : null
                        )
                        .build())
                .collect(Collectors.toList());
    }

    // 노트 상세 조회
    @Transactional
    public NoteDetailResponse getNoteDetail(Long userId, Long noteId) {

        // 1) 노트 조회
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "노트를 찾을 수 없습니다."
                ));

        // 2) 소유자 체크 (User 엔티티 별도 조회 없이 ID만 비교)
        if (!note.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "조회 권한이 없습니다.");
        }
        // ✅ 최근 열람 시간 갱신 (updatedAt 자동변경 방지)
        LocalDateTime now = LocalDateTime.now();
        noteRepository.touchLastViewedAt(userId, noteId, now);

        note.setLastViewedAt(now);

        // 3) 키워드 목록 매핑
        List<NoteKeywordResponse> keywordResponses = note.getKeywords().stream()
                .map(this::toKeywordResponse)
                .collect(Collectors.toList());

        // 4) 파일(이미지) 목록 매핑
        List<NoteFileResponse> fileResponses = note.getFiles().stream()
                .map(this::toFileResponse)
                .collect(Collectors.toList());

        // 5) 응답 DTO 조립
        return NoteDetailResponse.builder()
                .id(note.getId())
                .title(note.getTitle())
                .categoryId(
                        note.getCategory() != null ? note.getCategory().getId() : null
                )
                .contentHtml(note.getContentHtml())
                .keywords(keywordResponses)
                .files(fileResponses)
                .updatedAt(note.getUpdatedAt())
                .build();
    }

    private NoteKeywordResponse toKeywordResponse(NoteKeyword keyword) {
        return NoteKeywordResponse.builder()
                .id(keyword.getId())
                .text(keyword.getKeywordText())
                .startOffset(keyword.getStartOffset())
                .endOffset(keyword.getEndOffset())
                .build();
    }

    // 수정: DB에는 key가 들어있고, 응답에서는 URL로 변환해서 내려줌
    private NoteFileResponse toFileResponse(NoteFile file) {
        String stored = file.getStoredPath();

        String url = (stored != null && (stored.startsWith("http://") || stored.startsWith("https://")))
                ? stored
                : s3StorageService.toUrl(stored);

        return NoteFileResponse.builder()
                .id(file.getId())
                .noteId(file.getNote().getId())
                .originalName(file.getOriginalName())
                .storedPath(url)
                .fileSize(file.getFileSize())
                .createdAt(file.getCreatedAt())
                .build();
    }
    // ✅ 최근 사용한 노트 목록 (무조건 2개만)
    @Transactional(readOnly = true)
    public List<NoteListResponse> getRecentNotes(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "사용자를 찾을 수 없습니다."
                ));

        List<Note> notes = noteRepository.findByUserOrderByLastViewedAtDesc(
                user,
                PageRequest.of(0, 2) // ✅ 고정 2개
        );

        return notes.stream()
                .map(note -> NoteListResponse.builder()
                        .id(note.getId())
                        .title(note.getTitle())
                        .categoryId(note.getCategory() != null ? note.getCategory().getId() : null)
                        .build())
                .collect(Collectors.toList());
    }


    // 노트 생성
    public NoteCreateResponse createNote(Long userId, NoteCreateRequest request) {

        // 1) 유저 조회
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "사용자를 찾을 수 없습니다."
                ));

        // 2) 카테고리 조회 (있으면)
        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ApiException(
                            HttpStatus.NOT_FOUND,
                            "카테고리를 찾을 수 없습니다."
                    ));
        }

        // 3) sortOrder 자동 증가 계산 (유저 + 카테고리 기준)
        int nextSortOrder;
        if (category != null) {
            int maxSort = noteRepository.findMaxSortOrderByUserAndCategory(user, category);
            nextSortOrder = maxSort + 1;
        } else {
            int maxSort = noteRepository.findMaxSortOrderByUserAndUncategorized(user);
            nextSortOrder = maxSort + 1;
        }

        LocalDateTime now = LocalDateTime.now();

        // 4) 노트 엔티티 생성
        Note note = Note.builder()
                .user(user)
                .category(category)     // null이면 미분류
                .title(request.getTitle())
                .contentHtml("")        // 기본값
                .sortOrder(nextSortOrder)
                .lastViewedAt(now)
                .createdAt(now)
                .updatedAt(now)
                .build();

        Note saved = noteRepository.save(note);

        // 5) 응답 DTO로 변환
        return NoteCreateResponse.builder()
                .id(saved.getId())
                .title(saved.getTitle())
                .categoryId(
                        saved.getCategory() != null ? saved.getCategory().getId() : null
                )
                .contentHtml(saved.getContentHtml())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    // 제목이나 노트 본문 내용 변경
    public NoteUpdateResponse updateNote(Long userId, Long noteId, NoteUpdateRequest request) {

        // 1) 노트 조회
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "노트를 찾을 수 없습니다."
                ));

        // 2) 소유자 체크
        if (!note.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "수정 권한이 없습니다.");
        }

        boolean changed = false;

        // 3) 전달된 필드만 업데이트 (null 아닌 것만 반영)
        if (request.getTitle() != null) {
            note.setTitle(request.getTitle());
            changed = true;
        }

        if (request.getContentHtml() != null) {
            note.setContentHtml(request.getContentHtml());
            changed = true;
        }

        // 4) 실제 변경이 있었을 때만 updatedAt + save
        if (changed) {
            LocalDateTime now = LocalDateTime.now();
            note.setUpdatedAt(now);
            noteRepository.save(note); // 명시적으로 호출
        }

        // 5) 응답 DTO 리턴
        return NoteUpdateResponse.builder()
                .id(note.getId())
                .title(note.getTitle())
                .updatedAt(note.getUpdatedAt())
                .build();
    }

    // 노트 이동
    public NoteMoveResponse moveNotes(Long userId, NoteMoveRequest request) {

        // 1) noteIds 필수 체크
        if (request.getNoteIds() == null || request.getNoteIds().isEmpty()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "noteIds는 필수입니다."
            );
        }

        // 2) categoryId가 있으면 카테고리 조회
        Category targetCategory = null;
        if (request.getCategoryId() != null) {
            targetCategory = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ApiException(
                            HttpStatus.NOT_FOUND,
                            "카테고리를 찾을 수 없습니다."
                    ));
        }

        // 3) 이동할 노트들 조회
        List<Note> foundNotes = noteRepository.findAllById(request.getNoteIds());

        // 일부 노트가 존재하지 않는 경우
        if (foundNotes.size() != request.getNoteIds().size()) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "노트를 찾을 수 없습니다."
            );
        }

        // 4) 소유자 체크 (다른 유저 노트 섞인 경우 막기)
        boolean hasOtherOwner = foundNotes.stream()
                .anyMatch(note -> !note.getUser().getId().equals(userId));

        if (hasOtherOwner) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "이동 권한이 없는 노트가 포함되어 있습니다."
            );
        }

        // 5) 유저 조회 (sortOrder 계산에 사용)
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "사용자를 찾을 수 없습니다."
                ));

        // 6) id -> Note 매핑 후, 요청 순서대로 정렬
        Map<Long, Note> noteMap = foundNotes.stream()
                .collect(Collectors.toMap(Note::getId, n -> n));

        List<Note> orderedNotes = request.getNoteIds().stream()
                .map(noteMap::get)
                .collect(Collectors.toList());

        // 7) 대상 카테고리(또는 미분류)의 현재 최대 sortOrder 조회
        int baseSortOrder;
        if (targetCategory != null) {
            baseSortOrder = noteRepository.findMaxSortOrderByUserAndCategory(user, targetCategory);
        } else {
            baseSortOrder = noteRepository.findMaxSortOrderByUserAndUncategorized(user);
        }

        // 8) 이동 + sortOrder 갱신
        for (Note note : orderedNotes) {
            baseSortOrder++;
            note.setCategory(targetCategory);   // null이면 "미분류"
            note.setSortOrder(baseSortOrder);  // 새 카테고리의 맨 아래
        }

        // 9) 저장
        noteRepository.saveAll(orderedNotes);

        // 10) 응답 생성
        return NoteMoveResponse.builder()
                .movedCount(orderedNotes.size())
                .categoryId(request.getCategoryId()) // null이면 미분류
                .build();
    }

    // 노트 순서 재정렬
    @Transactional
    public NoteReorderResponse reorderNotes(Long userId, NoteReorderRequest request) {

        Long categoryId = request.getCategoryId();

        // 1) categoryId가 있으면 카테고리 존재 여부만 확인
        if (categoryId != null) {
            categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ApiException(
                            HttpStatus.NOT_FOUND,
                            "카테고리를 찾을 수 없습니다."
                    ));
        }

        // 2) 요청에 포함된 노트 ID들 추출
        List<Long> orderedNoteIds = request.getNotes().stream()
                .map(NoteReorderRequest.NoteOrderItem::getId)
                .toList();

        // 3) DB에서 해당 노트들 조회
        List<Note> notes = noteRepository.findAllById(orderedNoteIds);

        // 4) 소유자 체크
        boolean hasOtherOwner = notes.stream()
                .anyMatch(note -> !note.getUser().getId().equals(userId));

        if (hasOtherOwner) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "정렬 권한이 없는 노트가 포함되어 있습니다."
            );
        }

        // 5) 카테고리 일치 여부 검증
        if (categoryId != null) {
            boolean invalidExist = notes.stream()
                    .anyMatch(note ->
                            note.getCategory() == null ||
                                    !note.getCategory().getId().equals(categoryId)
                    );

            if (invalidExist) {
                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "다른 카테고리의 노트가 포함되어 있습니다."
                );
            }
        } else {
            boolean invalidExist = notes.stream()
                    .anyMatch(note -> note.getCategory() != null);

            if (invalidExist) {
                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "미분류 정렬에는 카테고리가 없는 노트만 포함될 수 있습니다."
                );
            }
        }

        // 6) id -> Note 매핑
        Map<Long, Note> noteMap = notes.stream()
                .collect(Collectors.toMap(Note::getId, n -> n));

        // 7) 전달된 순서대로 sortOrder를 1,2,3,... 으로 재부여
        int sortOrder = 1;
        for (Long id : orderedNoteIds) {
            Note note = noteMap.get(id);
            if (note != null) {
                note.setSortOrder(sortOrder++);
            }
        }

        noteRepository.saveAll(notes);

        // 8) 응답
        return NoteReorderResponse.builder()
                .success(true)
                .updatedCount(notes.size())
                .build();
    }

    // 노트 삭제
    public NoteDeleteResponse deleteNote(Long userId, Long noteId) {

        // 1) 노트 조회
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "노트를 찾을 수 없습니다."
                ));

        // 2) 소유자 체크
        if (!note.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "삭제 권한이 없습니다.");
        }

        // S3 먼저 정리 (DB storedPath = key 가정, 예전 URL 데이터 혼재 가능성도 방어)
        for (NoteFile f : note.getFiles()) {
            String key = f.getStoredPath();
            if (key != null && !(key.startsWith("http://") || key.startsWith("https://"))) {
                try {
                    s3StorageService.deleteByKey(key);
                } catch (Exception ignored) {
                    // S3 삭제 실패가 노트 삭제를 막지 않게 하려면 무시
                    // 필요하면 여기서 로그 처리
                }
            }
        }
        // 3) 삭제 (cascade = REMOVE로 연쇄 삭제)
        noteRepository.delete(note);

        // 4) 응답 DTO 반환
        return NoteDeleteResponse.builder()
                .noteId(noteId)
                .message("노트가 삭제되었습니다.")
                .build();
    }

}
