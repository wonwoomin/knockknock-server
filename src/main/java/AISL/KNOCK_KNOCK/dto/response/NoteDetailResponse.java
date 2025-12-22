package AISL.KNOCK_KNOCK.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class NoteDetailResponse {

    private Long id;                      // 노트 ID
    private String title;                 // 제목
    private Long categoryId;              // 카테고리 ID (미분류면 null)
    private String contentHtml;           // 본문 HTML 전체
    private List<NoteKeywordResponse> keywords; // 키워드 목록
    private List<NoteFileResponse> files;       // 첨부 이미지/파일 목록
    private LocalDateTime updatedAt;      // 마지막 수정 시각
}
