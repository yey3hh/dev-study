# Mood Archive

> 나만의 취향과 감성을 이미지로 기록하는 아카이빙 서비스

## 1. Project Overview

Mood Archive는 Pinterest의 이미지 보드에서 영감을 받아 제작한
이미지 기반 게시글 관리 웹 애플리케이션입니다.

사용자는 이미지와 함께 제목, 내용, 출처를 기록하고,
Masonry 레이아웃을 통해 다양한 이미지를 탐색할 수 있습니다.

### 개발 목적

- Spring Boot와 React를 활용한 풀스택 웹 개발 경험
- REST API 설계 및 프론트엔드·백엔드 연동
- 이미지 업로드 및 파일과 데이터베이스 간 정합성 관리
- 페이지네이션 및 무한 스크롤 구현
- 예외 처리, 사용자 경험 개선 및 통합 테스트 경험

## 2. Tech Stack

### Backend

| 기술 | 사용 목적 |
|---|---|
| Java 21 | 백엔드 애플리케이션 개발 |
| Spring Boot | REST API 및 서버 구축 |
| Spring Data JPA | 데이터베이스 접근 및 ORM |
| Hibernate | Entity 매핑 및 영속성 관리 |
| MySQL 8 | 관계형 데이터베이스 |
| Gradle | 의존성 관리 및 빌드 |
| Lombok | 반복적인 Java 코드 최소화 |
| Jakarta Validation | 요청 데이터 유효성 검증 |

### Frontend

| 기술 | 사용 목적 |
|---|---|
| React | 컴포넌트 기반 UI 구현 |
| JavaScript (ES6+) | 화면 및 이벤트 로직 구현 |
| Vite | 프론트엔드 개발 환경 및 빌드 |
| React Router | 페이지 라우팅 및 공통 레이아웃 |
| Axios | REST API 통신 |
| CSS3 | Masonry 레이아웃 및 반응형 디자인 |
| Lucide React | UI 아이콘 |

### Development Tools

- IntelliJ IDEA
- Visual Studio Code
- MySQL Workbench
- Postman
- Git / GitHub / SourceTree
- Notion

## 3. Main Features

### 게시글 관리

- 이미지 기반 게시글 목록 및 상세 조회
- 이미지, 제목, 내용, 출처 URL 등록
- 게시글 정보 수정 및 선택적 이미지 교체
- 논리 삭제(Soft Delete)를 통한 데이터 보존

### 이미지 관리

- JPG, JPEG, PNG 이미지 업로드 지원
- 파일 형식, 용량 및 이미지 해상도 검증
- UUID 기반 저장 파일명 생성
- 트랜잭션 결과에 따른 이미지 파일 정리
- 이미지 미리보기 및 Fallback 이미지 처리

### 목록 조회 및 탐색

- CSS Columns 기반 Masonry 레이아웃
- 서버 사이드 페이지네이션
- IntersectionObserver 기반 무한 스크롤
- 추가 조회 중복 요청 방지
- 추가 조회 실패 시 재시도 기능

### UI / UX

- 공통 Sidebar 및 중첩 라우팅
- 화면 크기에 따른 반응형 레이아웃
- 로딩, 오류 및 빈 목록 상태 처리
- 등록·수정·삭제 요청 중 중복 제출 방지
- 커스텀 이미지 파일 선택 UI
- 키보드를 활용한 이미지 파일 선택 지원

## 4. Screenshots

### 게시글 목록 (Main Page)

![Main Page](./docs/screenshots/main-page.png)

### 게시글 상세 (Detail Page)

![Detail Page](./docs/screenshots/detail-page.png)

### 게시글 등록 (Create Page)

![Create Page](./docs/screenshots/create-page.png)

### 게시글 수정 (Edit Page)

![Edit Page](./docs/screenshots/edit-page.png)

### 반응형 화면 (Responsive UI)

<p align="center">
  <img src="./docs/screenshots/mobile-main.png" width="280" alt="Mobile Main Page" />
  <img src="./docs/screenshots/mobile-detail.png" width="280" alt="Mobile Detail Page" />
</p>

## 5. Project Structure

```text
week01-mood-archive/
├── backend/
│   ├── src/main/
│   │   ├── java/com/moodarchive/backend/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       └── application.properties
│   ├── build.gradle
│   └── gradlew.bat
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── api/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── styles/
│   │   ├── utils/
│   │   ├── App.jsx
│   │   ├── index.css
│   │   └── main.jsx
│   ├── .env.example
│   └── package.json
│
└── README.md
```

### Backend Architecture

- Controller: HTTP 요청 처리 및 응답 반환
- Service: 비즈니스 로직 및 트랜잭션 관리
- Repository: 데이터베이스 접근
- Entity: 데이터베이스 테이블 매핑
- DTO: 요청 및 응답 데이터 분리
- Exception: 공통 예외 처리
- Config: CORS 및 정적 리소스 설정

### Frontend Architecture

- api: Axios 설정 및 REST API 요청 관리
- components: 공통 레이아웃 및 Sidebar
- pages: 게시글 목록, 상세, 등록, 수정 화면
- styles: 페이지별 스타일 및 반응형 레이아웃
- utils: 공통 유틸리티 함수

## 6. ERD

```mermaid
erDiagram
    USERS ||--o{ POSTS : writes
    POSTS ||--o| IMAGES : contains

    USERS {
        BIGINT no PK
        VARCHAR id UK
        VARCHAR pwd
        VARCHAR nickname UK
        BOOLEAN is_deleted
        DATETIME created_at
    }

    POSTS {
        BIGINT no PK
        VARCHAR title
        TEXT content
        BIGINT user_no FK
        VARCHAR source_url
        BOOLEAN is_deleted
        DATETIME created_at
        DATETIME updated_at
    }

    IMAGES {
        BIGINT no PK
        VARCHAR original_name
        VARCHAR stored_name UK
        VARCHAR path
        BIGINT post_no FK,UK
        DATETIME created_at
    }
```

### 데이터베이스 설계 특징

- User와 Post의 1:N 관계
- Post와 Image의 1:0..1 관계
- 외래 키 및 UNIQUE 제약조건을 통한 데이터 무결성 관리
- 논리 삭제를 통한 게시글 데이터 보존
- 이미지 메타데이터는 DB에 저장하고 실제 파일은 서버에 저장
- 게시글 수정 시 기존 이미지 레코드를 유지하며 이미지 정보 갱신

현재 게시글 등록 시 이미지는 필수이며,
회원 인증 기능은 구현 범위에서 제외하여 테스트 회원을 사용합니다.

## 7. API Specification

Base URL: `http://localhost:8080/api`

| Method | Endpoint | Description | Status |
|---|---|---|---|
| GET | /posts | 게시글 목록 조회 | 200 OK |
| GET | /posts/{postNo} | 게시글 상세 조회 | 200 OK |
| POST | /posts | 게시글 등록 | 201 Created |
| PUT | /posts/{postNo} | 게시글 수정 | 200 OK |
| DELETE | /posts/{postNo} | 게시글 논리 삭제 | 200 OK |

### API 설계 특징

- REST 기반의 게시글 CRUD API 설계
- Pageable을 활용한 서버 사이드 페이지네이션
- 기본 페이지 크기 12개, 최신 등록순 정렬
- multipart/form-data를 활용한 JSON 데이터 및 이미지 전송
- 게시글 등록 시 이미지 필수, 수정 시 이미지 선택
- ApiResponseDto를 활용한 공통 응답 구조
- GlobalExceptionHandler를 활용한 공통 예외 처리

### 공통 응답 구조

| Field | Type | Description |
|---|---|---|
| success | Boolean | 요청 성공 여부 |
| message | String | 응답 메시지 |
| data | Generic (T) | 응답 데이터 |
| code | String | 오류 코드 |
| timestamp | LocalDateTime | 응답 생성 시간 |

### 주요 오류 응답

| Status | Description |
|---|---|
| 400 Bad Request | 요청 데이터 또는 이미지 유효성 검증 실패 |
| 404 Not Found | 존재하지 않거나 삭제된 게시글 |
| 405 Method Not Allowed | 지원하지 않는 HTTP 메서드 |
| 413 Content Too Large | 업로드 허용 용량 초과 |
| 500 Internal Server Error | 예상하지 못한 서버 오류 |

## 8. Technical Highlights

### 8.1 이미지 일괄 조회를 통한 반복 쿼리 감소

**문제**

게시글 목록을 조회할 때 각 게시글의 이미지를 개별적으로 조회하면
게시글 수에 비례하여 추가 쿼리가 발생할 수 있습니다.

**해결 방법**

- Pageable을 활용하여 게시글 목록 조회
- 조회된 게시글의 PK를 List로 추출
- IN 조건을 활용하여 관련 이미지 일괄 조회
- Map을 활용하여 게시글 번호와 이미지 매핑
- 추가 이미지 조회 없이 목록 응답 DTO 생성

**결과**

- 게시글별 반복적인 이미지 조회 방지
- 페이지 단위의 이미지 조회 처리
- 게시글과 이미지의 효율적인 매핑
- 목록 조회에 필요한 데이터만 DTO로 반환


### 8.2 트랜잭션 기반 이미지 파일 정합성 관리

**문제**

데이터베이스 트랜잭션이 롤백되더라도
파일 시스템에 저장된 이미지는 자동으로 롤백되지 않습니다.

또한 이미지 수정 과정에서 기존 파일을 먼저 삭제하면
트랜잭션 실패 시 기존 이미지를 복구하기 어렵습니다.

**해결 방법**

- TransactionSynchronization을 활용한 트랜잭션 완료 시점 감지
- 신규 이미지 저장 후 롤백 발생 시 신규 파일 삭제
- 이미지 교체 성공 및 커밋 완료 후 기존 파일 삭제
- 이미지 교체 실패 시 기존 이미지 유지
- 기존 이미지 레코드를 유지하며 메타데이터 갱신

**결과**

- 트랜잭션 실패로 인한 불필요한 신규 파일 생성 방지
- 이미지 교체 실패 시 기존 파일 보존
- 데이터베이스와 파일 시스템 간 정합성 관리 강화


### 8.3 IntersectionObserver 기반 무한 스크롤

**문제**

전체 게시글을 한 번에 조회하면 데이터가 증가할수록
초기 로딩 부담이 커질 수 있습니다.

스크롤 감지 과정에서 동일한 페이지에 대한
중복 API 요청이 발생할 가능성도 있습니다.

**해결 방법**

- Spring Data JPA의 Pageable을 활용한 페이지네이션
- IntersectionObserver를 활용한 목록 하단 감지
- useRef를 활용한 추가 조회 중복 요청 방지
- useCallback을 활용한 추가 조회 함수 관리
- 마지막 페이지 도달 시 추가 조회 중단
- 추가 조회 실패 시 기존 목록 유지 및 재시도 제공
- Cleanup을 활용한 Observer 연결 해제

**결과**

- 필요한 페이지 단위로 게시글 조회
- 추가 조회 과정에서 기존 목록 유지
- 중복 API 요청 방지
- 네트워크 오류 발생 시 재시도 가능


### 8.4 Object URL을 활용한 이미지 미리보기 및 리소스 관리

**문제**

이미지 미리보기를 위해 생성한 Object URL을 해제하지 않으면
불필요한 브라우저 리소스가 유지될 수 있습니다.

또한 useEffect 내부에서 미리보기 상태를 직접 변경하는 방식에서
ESLint 오류가 발생했습니다.

**해결 방법**

- 파일 선택 이벤트에서 URL.createObjectURL() 호출
- 생성된 Object URL을 상태로 관리
- useEffect의 Cleanup에서 URL.revokeObjectURL() 호출
- 이미지 변경 및 컴포넌트 제거 시 기존 Object URL 해제
- 수정 화면에서 신규 이미지 미선택 시 기존 이미지 유지

**결과**

- 이벤트 처리와 리소스 정리 역할 분리
- 불필요한 Object URL 유지 방지
- 이미지 재선택 및 미리보기 정상 동작
- ESLint 검사 통과


### 8.5 이미지 파일 유효성 검증

**문제**

파일 확장자만 검증하는 경우 이미지가 아닌 파일을
이미지 확장자로 변경하여 업로드할 수 있습니다.

**해결 방법**

- 파일 존재 여부 및 확장자 검증
- MIME Type 검증
- ImageIO를 활용한 실제 이미지 형식 확인
- 확장자, MIME Type, 실제 이미지 형식 일치 여부 검증
- 이미지 디코딩을 통한 유효성 확인
- 이미지 해상도 및 전체 픽셀 수 제한
- 서버의 Multipart 업로드 용량 제한

**결과**

- 지원하지 않는 이미지 형식의 업로드 제한
- 이미지로 위장한 파일의 업로드 차단
- 과도하게 큰 이미지 처리에 따른 서버 부담 완화
- 공통 예외 응답을 통한 오류 메시지 제공

## 9. Troubleshooting

### 9.1 환경변수 누락으로 인한 Gradle 빌드 실패

**발생 현상**

IntelliJ IDEA에서 서버는 정상적으로 실행되었으나,
터미널에서 Gradle 빌드를 실행했을 때
contextLoads() 테스트가 실패했습니다.

**원인**

- IntelliJ 실행 환경에 DB_PASSWORD 환경변수가 설정되어 있었음
- 터미널 실행 환경에는 해당 환경변수가 설정되어 있지 않았음
- 데이터베이스 연결 실패로 Spring Context 초기화 실패

**해결 방법**

- PowerShell 환경에서 DB_PASSWORD 설정 여부 확인
- 현재 터미널 세션에 환경변수 설정
- Gradle clean build 재실행

**결과**

- Spring Context 테스트 통과
- Gradle BUILD SUCCESSFUL 확인
- 최종 빌드 소요 시간 12초

**학습 내용**

IDE 실행 환경과 터미널 실행 환경의 환경변수는
서로 다를 수 있으며, 빌드 및 테스트 환경에서도
필요한 설정이 제공되어야 함을 확인했습니다.


### 9.2 이미지 미리보기 로직의 ESLint 오류

**발생 현상**

게시글 등록 및 수정 화면에서
react-hooks/set-state-in-effect 규칙 위반으로
ESLint 오류 2건이 발생했습니다.

**원인**

파일 변경을 감지하는 useEffect 내부에서
미리보기 URL을 생성하고 상태를 직접 변경하고 있었습니다.

**해결 방법**

- Object URL 생성 로직을 파일 선택 이벤트 핸들러로 이동
- useEffect는 Object URL 해제를 담당하도록 변경
- 이벤트 처리와 리소스 정리 역할 분리

**결과**

- ESLint 오류 2건 해결
- 이미지 재선택 및 미리보기 정상 동작
- 게시글 등록 및 수정 회귀 테스트 통과
- Vite 프로덕션 빌드 성공

**학습 내용**

사용자 행동에 따른 상태 변경은 이벤트 핸들러에서 처리하고,
외부 리소스의 생명주기 관리는 useEffect를 활용하여
역할을 분리할 수 있음을 학습했습니다.


### 9.3 이미지 저장 및 교체 과정의 트랜잭션 문제

**발생 현상**

이미지 저장 또는 교체 과정에서 DB 트랜잭션이 실패할 경우,
데이터베이스와 실제 이미지 파일의 상태가
일치하지 않을 가능성이 있었습니다.

**원인**

데이터베이스 트랜잭션의 롤백은
파일 시스템에 저장된 파일까지 복구하지 않습니다.

**해결 방법**

- TransactionSynchronization을 활용한 트랜잭션 결과 감지
- 롤백 시 신규 이미지 파일 삭제
- 커밋 성공 시 교체 이전 이미지 파일 삭제
- 트랜잭션 실패 상황을 의도적으로 발생시켜 검증

**결과**

- 롤백 테스트에서 신규 이미지 파일 정리 확인
- 이미지 교체 실패 시 기존 이미지 유지 확인
- 이미지 교체 성공 시 기존 파일 삭제 확인

**학습 내용**

DB 트랜잭션과 파일 시스템의 처리 범위가 다르며,
외부 리소스에 대해서는 별도의 정합성 관리가
필요하다는 점을 학습했습니다.


### 9.4 무한 스크롤 추가 조회 실패 처리

**발생 현상**

추가 게시글 조회 중 네트워크 오류가 발생할 경우,
자동 조회가 반복되거나 목록 탐색이 중단될 수 있었습니다.

**해결 방법**

- 초기 조회 오류와 추가 조회 오류 상태 분리
- 추가 조회 실패 시 기존 게시글 목록 유지
- 오류 발생 시 IntersectionObserver 연결 중단
- 다시 시도 버튼을 통한 추가 조회 요청
- useRef를 활용한 추가 조회 중복 요청 방지

**결과**

- 추가 조회 실패 시 기존 목록 유지 확인
- 네트워크 복구 후 재시도 정상 동작
- 느린 네트워크 환경에서 중복 추가 조회 방지 확인

**학습 내용**

비동기 요청에서는 정상적인 응답 처리뿐만 아니라
실패 상태, 중복 요청 및 재시도 흐름까지
고려해야 함을 학습했습니다.

## 10. Getting Started

### 10.1 Prerequisites

프로젝트 실행 전 다음 개발 환경이 필요합니다.

- Java 21
- Node.js 22
- MySQL 8
- Git

Gradle Wrapper를 사용하므로 별도의 Gradle 설치는 필요하지 않습니다.


### 10.2 Clone Repository

```bash
git clone https://github.com/yey3hh/dev-study.git
cd dev-study/week01-mood-archive
```


### 10.3 Database Setup

MySQL에 접속하여 데이터베이스와 전용 계정을 생성합니다.

```sql
CREATE DATABASE mood_archive
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER 'mood_archive'@'localhost'
    IDENTIFIED BY 'YOUR_PASSWORD';

GRANT ALL PRIVILEGES ON mood_archive.*
    TO 'mood_archive'@'localhost';
```

YOUR_PASSWORD는 사용할 데이터베이스 비밀번호로 변경합니다.

테이블은 백엔드 최초 실행 시 Hibernate의
ddl-auto=update 설정을 통해 생성됩니다.


### 10.4 Backend Setup

백엔드 디렉터리로 이동합니다.

```powershell
cd backend
```

PowerShell에서 데이터베이스 비밀번호를 환경변수로 설정합니다.

```powershell
$env:DB_PASSWORD = "YOUR_PASSWORD"
```

백엔드 애플리케이션을 실행합니다.

```powershell
.\gradlew.bat bootRun
```

Backend Server: http://localhost:8080

IntelliJ IDEA에서 실행하는 경우 Run Configuration의
Environment Variables에 DB_PASSWORD를 설정합니다.


### 10.5 Test User Setup

현재 프로젝트는 회원 인증 기능을 구현하지 않았으며,
게시글 등록 시 PK가 1인 테스트 회원을 사용합니다.

백엔드 최초 실행으로 테이블이 생성된 이후
MySQL에서 다음 SQL을 실행합니다.

```sql
USE mood_archive;

INSERT INTO users
    (no, id, pwd, nickname, is_deleted, created_at)
VALUES
    (1, 'testuser', 'test-only', 'Mood User', FALSE, NOW());
```

위 데이터는 신규 데이터베이스를 기준으로 한 테스트용 데이터입니다.
이미 PK가 1인 회원이 존재한다면 중복 등록하지 않습니다.

테스트 회원의 비밀번호는 실제 인증에 사용되지 않습니다.


### 10.6 Frontend Setup

새로운 터미널을 열고 프로젝트의 frontend 디렉터리로 이동합니다.

```powershell
cd frontend
npm ci
```

환경변수 예시 파일을 복사합니다.

```powershell
Copy-Item .env.example .env
```

.env 파일의 설정을 확인합니다.

```dotenv
VITE_API_BASE_URL=http://localhost:8080/api
VITE_SERVER_URL=http://localhost:8080
```

프론트엔드 개발 서버를 실행합니다.

```powershell
npm run dev
```

Frontend Server: http://localhost:5173


### 10.7 Build & Test

Backend:

```powershell
.\gradlew.bat clean build
```

Frontend:

```powershell
npm run lint
npm run build
```

백엔드 빌드 및 테스트 실행 시 MySQL 서버가 실행 중이어야 하며,
DB_PASSWORD 환경변수가 설정되어 있어야 합니다.

각 명령어는 해당 backend 또는 frontend 디렉터리에서 실행합니다.


### 10.8 Environment Variables

| Variable | Description |
|---|---|
| DB_PASSWORD | MySQL 접속 비밀번호 |
| VITE_API_BASE_URL | 백엔드 API 기본 주소 |
| VITE_SERVER_URL | 이미지 리소스 접근을 위한 서버 주소 |

실제 환경변수 파일, 업로드 이미지, 의존성 디렉터리 및
빌드 결과물은 Git 추적 대상에서 제외합니다.

프론트엔드 환경 설정 예시는 .env.example을 통해 제공합니다.

## 11. Future Improvements

### Backend

- Spring Security 기반 회원 인증 및 인가
- BCrypt를 활용한 비밀번호 암호화
- 게시글 작성자 기반 수정 및 삭제 권한 검증
- 제목 및 내용 기반 게시글 검색 API
- WebP 등 추가 이미지 형식 지원
- 이미지 리사이징 및 썸네일 생성
- 외부 객체 스토리지를 활용한 이미지 저장
- 이미지 파일 정리 실패에 대한 재처리 기능
- SQL 실행 횟수 및 조회 성능 측정
- 단위 테스트 및 자동화된 통합 테스트 확대

### Frontend

- 검색 UI와 백엔드 검색 API 연동
- 이미지 업로드 전 파일 형식 및 용량 검증
- 잘못된 이미지 선택 시 미리보기 오류 안내
- 비동기 요청 취소 및 응답 경합 처리
- 공통 컴포넌트 및 커스텀 Hook 분리
- Skeleton UI를 활용한 로딩 경험 개선
- 웹 접근성 개선

### Infrastructure

- 개발 환경과 운영 환경 설정 분리
- Docker 기반 실행 환경 구성
- 데이터베이스 스키마 변경 이력 관리
- GitHub Actions 기반 CI/CD 구성
- 클라우드 환경 배포

현재 프로젝트는 풀스택 개발 학습을 목적으로 제작되었으며,
게시글 CRUD, 이미지 관리, 데이터 정합성 및
프론트엔드와 백엔드 간 연동에 집중했습니다.
