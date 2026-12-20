# Community API

Spring Boot와 PostgreSQL 기반으로 개발한 커뮤니티 REST API 프로젝트입니다.

회원가입 및 로그인, JWT 기반 인증·인가, 게시글과 댓글 CRUD, 사용자 정보 관리 기능을 제공합니다.

실제 클라우드 환경에 배포하여 API 동작을 검증했으며, Docker를 이용한 컨테이너 기반 배포 환경을 구성했습니다.

<br>

## 배포 및 API 문서

- **Base URL:** `https://community-api-zdhe.onrender.com/`
- **Swagger UI:** `https://community-api-zdhe.onrender.com/swagger-ui/index.html`
- **API 문서:** Swagger UI에서 전체 API 명세 확인 가능

<br>

## 기술 스택

| 구분 | 기술 |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2.0 |
| Build Tool | Gradle |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| Database Migration | Flyway |
| Authentication | Spring Security, JWT |
| API Documentation | Springdoc OpenAPI, Swagger UI |
| Validation | Jakarta Bean Validation |
| Deployment | Docker, Render |
| Database Hosting | Neon PostgreSQL |
| Version Control | Git, GitHub |

<br>

## 주요 기능

### 1. 인증 및 사용자 관리

- 회원가입 및 로그인
- BCrypt 기반 비밀번호 암호화
- JWT Access Token 발급 및 검증
- JWT 기반 인증 및 권한 관리
- 내 정보 조회 및 수정
- 회원 탈퇴 (Soft Delete)
- 관리자 사용자 조회
- 사용자 정지 및 활성화
- 정지되거나 탈퇴한 계정의 인증 제한

### 2. 게시글

- 게시글 작성
- 게시글 목록 조회
- 게시글 상세 조회
- 게시글 수정 및 삭제
- 페이지네이션
- 작성자 본인 여부에 따른 수정 및 삭제 권한 검증

### 3. 댓글

- 댓글 작성
- 게시글별 댓글 목록 조회
- 댓글 수정 및 삭제
- 작성자 본인 여부에 따른 권한 검증

### 4. 예외 및 유효성 검사

- 요청 DTO 기반 입력값 검증
- 공통 예외 처리
- 비즈니스 예외 코드 관리
- 일관된 오류 응답 구조 제공

<br>

## 데이터베이스 ERD

```mermaid
erDiagram
    users ||--o{ posts : writes
    users ||--o{ comments : writes
    posts ||--o{ comments : contains

    users {
        BIGINT id PK
        VARCHAR email UK
        VARCHAR password
        VARCHAR nickname UK
        VARCHAR role
        VARCHAR status
        TIMESTAMPTZ created_at
        TIMESTAMPTZ updated_at
    }

    posts {
        BIGINT id PK
        VARCHAR title
        TEXT content
        BIGINT user_id FK
        TIMESTAMPTZ created_at
        TIMESTAMPTZ updated_at
    }

    comments {
        BIGINT id PK
        TEXT content
        BIGINT user_id FK
        BIGINT post_id FK
        TIMESTAMPTZ created_at
        TIMESTAMPTZ updated_at
    }
```

<br>

## API 주요 엔드포인트

| Method | Endpoint | Description | 인증 |
|---|---|---|---|
| POST | `/api/v1/auth/signup` | 회원가입 | 불필요 |
| POST | `/api/v1/auth/login` | 로그인 | 불필요 |
| GET | `/api/v1/users/me` | 내 정보 조회 | 필요 |
| PATCH | `/api/v1/users/me` | 내 정보 수정 | 필요 |
| DELETE | `/api/v1/users/me` | 회원 탈퇴 | 필요 |
| GET | `/api/v1/users/admin` | 전체 사용자 조회 | 관리자 |
| PATCH | `/api/v1/users/{userId}/suspend` | 사용자 정지 | 관리자 |
| PATCH | `/api/v1/users/{userId}/activate` | 사용자 활성화 | 관리자 |
| POST | `/api/v1/posts` | 게시글 작성 | 필요 |
| GET | `/api/v1/posts` | 게시글 목록 조회 | 불필요 |
| GET | `/api/v1/posts/{postId}` | 게시글 상세 조회 | 불필요 |
| PUT | `/api/v1/posts/{postId}` | 게시글 수정 | 필요 |
| DELETE | `/api/v1/posts/{postId}` | 게시글 삭제 | 필요 |
| POST | `/api/v1/posts/{postId}/comments` | 댓글 작성 | 필요 |
| GET | `/api/v1/posts/{postId}/comments` | 댓글 목록 조회 | 불필요 |
| PUT | `/api/v1/comments/{commentId}` | 댓글 수정 | 필요 |
| DELETE | `/api/v1/comments/{commentId}` | 댓글 삭제 | 필요 |

※ 세부 요청 파라미터, 응답 DTO, 상태 코드는 Swagger UI를 참고해 주세요.

<br>

## 프로젝트 구조

```text
src/
├── main/
│   ├── java/com/example/community_api/
│   │   ├── domain/
│   │   │   ├── auth/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   └── service/
│   │   │   ├── user/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── entity/
│   │   │   │   ├── repository/
│   │   │   │   └── service/
│   │   │   ├── post/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── entity/
│   │   │   │   ├── repository/
│   │   │   │   └── service/
│   │   │   └── comment/
│   │   │       ├── controller/
│   │   │       ├── dto/
│   │   │       ├── entity/
│   │   │       ├── repository/
│   │   │       └── service/
│   │   ├── global/
│   │   │   ├── common/
│   │   │   ├── config/
│   │   │   ├── exception/
│   │   │   └── security/
│   │   └── CommunityApiApplication.java
│   └── resources/
│       ├── db/migration/
│       ├── application.yml
│       ├── application-dev.yml
│       └── application-prod.yml
└── test/
    ├── java/
    └── resources/
```

<br>

## 실행 방법

### 요구 사항

- JDK 21
- PostgreSQL
- Git

### 1. 프로젝트 복제

```bash
git clone https://github.com/MoveHwan/community-api.git
cd community-api
```

### 2. 환경 변수 설정

애플리케이션 실행에 필요한 환경 변수입니다.

| 변수 | 설명 |
|---|---|
| `SPRING_PROFILES_ACTIVE` | 실행 프로파일 (`dev`, `prod`) |
| `DB_URL` | 운영 환경의 PostgreSQL JDBC URL |
| `DB_USERNAME` | 데이터베이스 사용자 |
| `DB_PASSWORD` | 데이터베이스 비밀번호 |
| `JWT_SECRET` | JWT 서명 비밀키 |

개발 환경에서는 `application-dev.yml`의 DB 주소와 환경 변수를 확인해 주세요.

PowerShell 예시:

```powershell
$env:DB_USERNAME = "your_username"
$env:DB_PASSWORD = "your_password"
$env:JWT_SECRET = "your_secret_key"
$env:SPRING_PROFILES_ACTIVE = "dev"
```

### 3. 애플리케이션 실행

```powershell
.\gradlew bootRun
```

기본 포트는 `8080`입니다.

### 4. 테스트 실행

```powershell
.\gradlew test
```

### 5. 빌드

```powershell
.\gradlew build
```

<br>

## Docker 실행

프로젝트 루트에서 Docker 이미지를 빌드합니다.

```powershell
docker build -t community-api .
```

환경 변수를 설정한 후 컨테이너를 실행합니다.

```powershell
docker run --name community-api `
    -p 8080:8080 `
    -e SPRING_PROFILES_ACTIVE=prod `
    -e DB_URL `
    -e DB_USERNAME `
    -e DB_PASSWORD `
    -e JWT_SECRET `
    community-api
```
<br>

## 데이터베이스 관리

- PostgreSQL을 데이터베이스로 사용합니다.
- Flyway를 통해 데이터베이스 스키마 변경을 관리합니다.
- Hibernate의 `ddl-auto`는 `validate`로 설정하여 엔티티와 실제 스키마의 일치 여부를 검증합니다.
- 운영 데이터베이스는 Neon PostgreSQL을 사용합니다.

<br>

## 배포 환경

| 항목 | 서비스 |
|---|---|
| Application Hosting | Render |
| Database Hosting | Neon PostgreSQL |
| Container | Docker |
| Source Code | GitHub |

운영 환경에서는 Render 환경 변수를 통해 데이터베이스 접속 정보와 JWT 비밀키를 관리합니다.

<br>

## 테스트

- 서비스 계층 단위 테스트
- 컨트롤러 테스트
- Spring Security 인증 및 인가 테스트
- 요청 데이터 유효성 검사 테스트
- 전체 애플리케이션 컨텍스트 테스트
- 실제 배포 환경에서 회원가입, 로그인, 인증, 게시글 작성 API 검증

<br>

## 개발 목적

Spring Boot 기반 REST API의 설계와 구현부터 테스트, 데이터베이스 마이그레이션, 인증 및 인가, Docker 컨테이너화, 클라우드 배포까지 백엔드 개발의 전체 과정을 경험하고 실무적인 프로젝트 구조를 학습하기 위해 개발했습니다.