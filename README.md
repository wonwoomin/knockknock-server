# KnockKnock Server

노트에서 외울 단어를 키워드로 지정하면 그 자리를 빈칸으로 바꿔 퀴즈로 풀 수 있는 학습 노트 서비스의 백엔드 서버입니다.

용인대학교 동아리 AI Service Lab의 **팀 프로젝트**이며, 서버는 4명이 함께 개발했습니다. (2025.12 ~ 2026.01)

이 저장소는 [팀 저장소](https://github.com/YonginUniv-AI-Service-LAB/YIU-AISL-KnockKnock-Server)를 포크해 README를 추가한 것입니다. 팀원들의 커밋 기록도 그대로 있습니다.

## 화면

| 메인 | 노트 작성 |
| :---: | :---: |
| <img src="docs/images/main.png" width="420" alt="메인 화면"> | <img src="docs/images/note.png" width="420" alt="노트에서 외울 단어를 키워드로 지정한 화면"> |
| **퀴즈 채점** | **학습 기록** |
| <img src="docs/images/quiz.png" width="420" alt="빈칸 퀴즈를 채점한 화면"> | <img src="docs/images/record.png" width="420" alt="노트별 정답률과 최근 퀴즈 결과 화면"> |

이 서버와 [프론트엔드](https://github.com/YonginUniv-AI-Service-LAB/YIU-AISL-KnockKnock)를 로컬에서 함께 실행하고 예시 데이터를 넣어 캡처했습니다. 화면은 프론트엔드 팀원들이 만들었습니다.

## 구조

```mermaid
flowchart LR
    U[사용자] --> F["프론트엔드<br/>React"]
    F -->|"REST API, 세션 쿠키"| S
    subgraph S["백엔드 서버 (이 저장소)"]
        direction TB
        A["Spring Security<br/>로그인 확인"] --> C["Controller"] --> V["Service<br/>권한 검사, 퀴즈 채점"] --> R["Repository<br/>Spring Data JPA"]
    end
    R --> D[("MySQL")]
    V -->|"노트 이미지"| O["AWS S3"]
    V -->|"인증번호"| M["Gmail SMTP"]
```

## 주요 기능

| 영역 | 내용 |
| --- | --- |
| 회원 | 이메일 인증번호로 가입과 비밀번호 재설정, 세션 로그인, 탈퇴 |
| 카테고리 | 추가, 수정, 순서 변경, 삭제 |
| 노트 | 작성, 수정, 이동, 순서 변경, 삭제, 최근 본 노트 조회 |
| 이미지 | 노트 이미지를 S3에 올리고 삭제 (PNG, JPEG, WebP, GIF, 최대 10MB) |
| 키워드 | 노트 본문의 위치로 키워드 지정, 자주 틀린 키워드 조회 |
| 퀴즈 | 키워드로 빈칸 문제 생성, 채점 |
| 암기 | 따라 쓰던 위치를 저장하고 이어서 진행 |
| 기록 | 노트별 정답률 변화, 최근 퀴즈 결과 |

키워드를 세 번 이상 틀리면 자주 틀린 키워드로 표시하고, 그 뒤 두 번 연속으로 맞히면 해제합니다.

## 원우민이 맡은 부분

- **노트 API**: 작성, 조회, 수정, 이동, 순서 변경, 삭제, 최근 본 노트
- **S3 이미지**: 업로드와 삭제. DB에는 S3 key만 저장하고 응답할 때 URL로 바꿉니다. 노트를 지우면 S3의 이미지도 함께 지웁니다.
- **회원과 인증**: 이메일 인증, Spring Security 설정, 세션 로그인
- **권한 검사와 예외 처리**: 다른 사용자의 노트에 접근하지 못하게 막고 오류 응답 형식을 맞췄습니다.

## 기술

| 분야 | 사용 기술 |
| --- | --- |
| 언어, 프레임워크 | Java 17, Spring Boot 3.5 |
| 데이터 | Spring Data JPA, MySQL |
| 인증 | Spring Security, 세션, BCrypt |
| 외부 연동 | AWS S3, Gmail SMTP |
| 빌드 | Gradle |

## API

| 경로 | 메서드 | 기능 |
| --- | --- | --- |
| `/emails/verification-code/send`, `/verify` | POST | 인증번호 발송, 확인 |
| `/auth/signup`, `/auth/login`, `/auth/logout` | POST | 가입, 로그인, 로그아웃 |
| `/auth/password/reset` | POST | 비밀번호 재설정 |
| `/auth/user` | DELETE | 회원 탈퇴 |
| `/categories` | GET, POST | 카테고리 목록, 추가 |
| `/categories/{categoryId}` | PATCH, DELETE | 카테고리 수정, 삭제 |
| `/categories/reorder` | PATCH | 카테고리 순서 변경 |
| `/notes` | GET, POST | 노트 목록, 작성 |
| `/notes/{noteId}` | GET, PATCH, DELETE | 노트 조회, 수정, 삭제 |
| `/notes/recent` | GET | 최근 본 노트 |
| `/notes/move`, `/notes/reorder` | PATCH | 노트 이동, 순서 변경 |
| `/notes/{noteId}/files` | POST | 이미지 업로드 |
| `/notes/{noteId}/files/{fileId}` | DELETE | 이미지 삭제 |
| `/notes/{noteId}/keywords` | GET, POST | 키워드 목록, 지정 |
| `/notes/{noteId}/keywords/{keywordId}` | DELETE | 키워드 삭제 |
| `/wrong-keywords?noteId={noteId}` | GET | 자주 틀린 키워드 |
| `/quiz-sessions` | POST | 퀴즈 만들기 |
| `/quiz-sessions/{sessionId}` | GET | 퀴즈 조회 |
| `/quiz-sessions/{sessionId}/grade` | POST | 채점 |
| `/memorization-sessions` | POST | 암기 시작 |
| `/memorization-sessions/{sessionId}` | GET, PATCH | 암기 이어하기, 진행 저장 |
| `/records/notes/{noteId}` | GET | 노트별 기록 |
| `/records/recent-sessions` | GET | 최근 퀴즈 결과 |

가입, 로그인, 비밀번호 재설정, 이메일 인증을 뺀 API는 로그인이 필요합니다.

## 실행

JDK 17과 MySQL이 필요합니다. MySQL에 `knock_knock` 데이터베이스를 만들고 `src/main/resources/application.properties` 파일을 추가합니다. 이 파일은 Git에 올라가지 않습니다.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/knock_knock
spring.datasource.username=
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update

spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=
spring.mail.password=
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

aws.s3.bucket=
aws.s3.region=ap-northeast-2
aws.s3.public-base-url=
aws.s3.members-name=
```

AWS 자격 증명은 환경 변수나 AWS CLI 프로필에서 읽습니다. `members-name`은 S3에 저장할 때 쓰는 폴더 이름입니다.

```bash
./gradlew bootRun
```

서버는 8080 포트에서 실행되고, 프론트엔드는 `http://localhost:5173`에서 오는 요청을 허용합니다.
