package AISL.KNOCK_KNOCK.service;

import AISL.KNOCK_KNOCK.dto.request.NoteCreateRequest;
import AISL.KNOCK_KNOCK.dto.request.NoteMoveRequest;
import AISL.KNOCK_KNOCK.dto.request.NoteReorderRequest;
import AISL.KNOCK_KNOCK.dto.response.*;
import AISL.KNOCK_KNOCK.dto.request.NoteUpdateRequest;
import AISL.KNOCK_KNOCK.entity.*;
import AISL.KNOCK_KNOCK.exception.ApiException;
import AISL.KNOCK_KNOCK.repository.CategoryRepository;
import AISL.KNOCK_KNOCK.repository.NoteRepository;
import AISL.KNOCK_KNOCK.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

    // 노트 목록 조회
    @Transactional(readOnly = true)
    public List<NoteListResponse> getNotes(Long categoryId) {

        List<Note> notes;

        if (categoryId != null) {
            // 1) 카테고리 존재 여부 체크
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ApiException(
                            HttpStatus.NOT_FOUND, "카테고리를 찾을 수 없습니다."
                    ));

            // 2) 해당 카테고리 노트 목록 조회
            notes = noteRepository.findByCategoryOrderBySortOrderAscUpdatedAtDesc(category);

        } else {
            // categoryId 없으면 → 미분류 노트 목록
            notes = noteRepository.findByCategoryIsNullOrderBySortOrderAscUpdatedAtDesc();
        }

        // 엔티티 → DTO 변환
        return notes.stream()
                .map(note -> NoteListResponse.builder()
                        .id(note.getId())
                        .title(note.getTitle())
                        .categoryId(
                                note.getCategory() != null ? note.getCategory().getId() : null
                        )
                      //  .updatedAt(note.getUpdatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    // 노트 상세 조회
    @Transactional(readOnly = true)
    public NoteDetailResponse getNoteDetail(Long noteId) {

        // 1) 노트 조회
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "노트를 찾을 수 없습니다."
                ));

        // TODO: 세션 로그인 붙이면 여기서
        // 현재 로그인 유저와 note.getUser() 비교 후
        // 다른 사용자의 노트면 403 "조회 권한이 없습니다." 던지기

        // 2) 키워드 목록 매핑
        List<NoteKeywordResponse> keywordResponses = note.getKeywords().stream()
                .map(this::toKeywordResponse)
                .collect(Collectors.toList());

        // 3) 파일(이미지) 목록 매핑
        List<NoteFileResponse> fileResponses = note.getFiles().stream()
                .map(this::toFileResponse)
                .collect(Collectors.toList());

        // 4) 응답 DTO 조립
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

    private NoteFileResponse toFileResponse(NoteFile file) {
        return NoteFileResponse.builder()
                .id(file.getId())
                .noteId(file.getNote().getId())
                .originalName(file.getOriginalName())
                .storedPath(file.getStoredPath())
                .fileSize(file.getFileSize())
                .createdAt(file.getCreatedAt())
                .build();
    }


    // 노트 생성
    public NoteCreateResponse createNote(NoteCreateRequest request) {

        // 1) 카테고리 조회 (있으면)
        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ApiException(
                            HttpStatus.NOT_FOUND,
                            "카테고리를 찾을 수 없습니다."
                    ));
        }
        User testUser = userRepository.findById(1)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "유저 없음"));

        // 2) sortOrder 자동 증가 계산
        int nextSortOrder;
        if (category != null) {
            // 특정 카테고리 안에서 최대 sortOrder + 1
            int maxSort = noteRepository.findMaxSortOrderByCategory(category);
            nextSortOrder = maxSort + 1;
        } else {
            // 미분류 노트들 중 최대 sortOrder + 1
            int maxSort = noteRepository.findMaxSortOrderForUncategorized();
            nextSortOrder = maxSort + 1;
        }

        LocalDateTime now = LocalDateTime.now();

        // 3) 노트 엔티티 생성
        Note note = Note.builder()
                .user(testUser)   // 지금은 유저 안 쓰는 버전 (나중에 세션 로그인 붙이면 채움)
                .category(category)      // null이면 미분류
                .title(request.getTitle()) // 프론트에서 "제목 없음" 등으로 채워서 보내는 구조
                .contentHtml("")         // 기본값
                .sortOrder(nextSortOrder) // 자동 증가된 정렬값
                .createdAt(now)
                .updatedAt(now)
                .build();

        Note saved = noteRepository.save(note);

        // 4) 응답 DTO로 변환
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
    public NoteUpdateResponse updateNote(Long noteId, NoteUpdateRequest request) {

        // 1. 노트 조회
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "노트를 찾을 수 없습니다."
                ));

        // TODO: 나중에 세션 로그인 붙이면
        // 현재 로그인 유저와 note.getUser() 비교해서
        // 다르면 403 "수정 권한이 없습니다." 던지기

        boolean changed = false;

        // 2. 전달된 필드만 업데이트 (null 아닌 것만 반영)
        if (request.getTitle() != null) {
            note.setTitle(request.getTitle());
            changed = true;
        }

        if (request.getContentHtml() != null) {
            note.setContentHtml(request.getContentHtml());
            changed = true;
        }

        // 3. 실제 변경이 있었을 때만 updatedAt + save
        if (changed) {
            LocalDateTime now = LocalDateTime.now();
            note.setUpdatedAt(now);
            noteRepository.save(note); // 영속 상태라 생략해도 되지만 명시적으로 호출
        }

        // 4. 응답 DTO 리턴 (변경 없었어도 현재 값 그대로 반환)
        return NoteUpdateResponse.builder()
                .id(note.getId())
                .title(note.getTitle())
                .updatedAt(note.getUpdatedAt())
                .build();
    }
    // 노트 이동
    public NoteMoveResponse moveNotes(NoteMoveRequest request) {

        // 1) noteIds 필수 체크
        if (request.getNoteIds() == null || request.getNoteIds().isEmpty()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "noteIds는 필수입니다."
            );
        }

        // 2) categoryId가 있으면 카테고리 조회 (null이면 미분류 이동)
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

        // TODO: 나중에 세션 로그인 붙이면
        // 현재 로그인 유저 ID와 foundNotes 안에 있는 note.getUser().getId() 비교해서
        // 다른 사용자 노트가 하나라도 있으면
        // throw new ApiException(HttpStatus.FORBIDDEN, "이동 권한이 없는 노트가 포함되어 있습니다.");

        // 4) 요청에 들어온 noteIds 순서를 그대로 유지하기 위해
        //    id -> Note 매핑 후, request.getNoteIds() 순서대로 다시 정렬
        Map<Long, Note> noteMap = foundNotes.stream()
                .collect(Collectors.toMap(Note::getId, n -> n));

        List<Note> orderedNotes = request.getNoteIds().stream()
                .map(noteMap::get)
                .collect(Collectors.toList());

        // 5) 대상 카테고리(또는 미분류)의 현재 최대 sortOrder 조회
        int baseSortOrder;
        if (targetCategory != null) {
            // 특정 카테고리 안에서 최대 sortOrder
            baseSortOrder = noteRepository.findMaxSortOrderByCategory(targetCategory);
        } else {
            // 미분류(카테고리 null) 노트들 중 최대 sortOrder
            baseSortOrder = noteRepository.findMaxSortOrderForUncategorized();
        }

        // 6) 이동 + sortOrder 갱신
        //    → 요청 순서대로 baseSortOrder + 1, +2, ... 로 부여
        for (Note note : orderedNotes) {
            baseSortOrder++;
            note.setCategory(targetCategory);   // null이면 "미분류"
            note.setSortOrder(baseSortOrder);   // 새 카테고리의 맨 아래에 붙이기
        }

        // 7) 저장
        noteRepository.saveAll(orderedNotes);

        // 8) 응답 생성
        return NoteMoveResponse.builder()
                .movedCount(orderedNotes.size())
                .categoryId(request.getCategoryId()) // null이면 미분류
                .build();
    }


    // 노트 순서 재정렬 (B안: 백엔드가 sortOrder 자동 재부여 + 카테고리 검증)
    @Transactional
    public NoteReorderResponse reorderNotes(NoteReorderRequest request) {

        Long categoryId = request.getCategoryId();

        // 1) categoryId가 있으면 카테고리 존재 여부만 확인
        if (categoryId != null) {
            categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ApiException(
                            HttpStatus.NOT_FOUND,
                            "카테고리를 찾을 수 없습니다."
                    ));
        }

        // 2) 요청에 포함된 노트 ID들 추출 (순서가 매우 중요!)
        List<Long> orderedNoteIds = request.getNotes().stream()
                .map(NoteReorderRequest.NoteOrderItem::getId)
                .toList();

        // 3) DB에서 해당 노트들 조회
        List<Note> notes = noteRepository.findAllById(orderedNoteIds);

        // 4) 카테고리 일치 여부 검증
        if (categoryId != null) {
            // ➜ 특정 카테고리 안에서 정렬하는 경우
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
            // ➜ 미분류 노트들만 정렬하는 경우 (categoryId == null)
            boolean invalidExist = notes.stream()
                    .anyMatch(note -> note.getCategory() != null);

            if (invalidExist) {
                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "미분류 정렬에는 카테고리가 없는 노트만 포함될 수 있습니다."
                );
            }
        }

        // 5) id -> Note 매핑
        Map<Long, Note> noteMap = notes.stream()
                .collect(Collectors.toMap(Note::getId, n -> n));

        // 6) 전달된 순서대로 sortOrder를 1,2,3,... 으로 강제 재부여
        int sortOrder = 1;
        for (Long id : orderedNoteIds) {
            Note note = noteMap.get(id);
            if (note != null) {
                note.setSortOrder(sortOrder++);
            }
        }

        noteRepository.saveAll(notes);

        // 7) 응답
        return NoteReorderResponse.builder()
                .success(true)
                .updatedCount(notes.size()) // 실제로 업데이트된 노트 개수
                .build();
    }


    // 노트 삭제
    public NoteDeleteResponse deleteNote(Long noteId) {

        // 1) 노트 조회
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "노트를 찾을 수 없습니다."
                ));

        // TODO: 나중에 세션 로그인 붙이면
        // 현재 로그인 유저와 note.getUser() 비교해서
        // 다르면 403 "삭제 권한이 없습니다." 던지기

        // 2) 삭제
        // Note 엔티티에 설정된 cascade = REMOVE 덕분에
        // note_file, note_keyword, memorization_session,
        // quiz_session → quiz_question, frequently_wrong_keyword까지
        // 연쇄 삭제됨.
        noteRepository.delete(note);

        // 3) 응답 DTO 반환
        return NoteDeleteResponse.builder()
                .noteId(noteId)
                .message("노트가 삭제되었습니다.")
                .build();
    }

}
