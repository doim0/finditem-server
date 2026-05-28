# FindItem Server

분실물과 습득물 게시글을 관리하는 Spring Boot REST API 서버입니다. JWT 기반 인증, JPA, H2 인메모리 DB, Docker 실행 환경을 포함합니다.

## 기술 스택

- Java 21
- Spring Boot
- Spring Web MVC
- Spring Security + JWT
- Spring Data JPA
- H2 Database
- Gradle
- Docker / Docker Compose

## 실행 방법

```bash
./gradlew bootRun
```

Docker로 실행:

```bash
docker compose up --build
```

서버 주소:

```text
http://localhost:8080
```

H2 콘솔:

```text
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:finditem
username: sa
password: 비워둠
```

## 테스트 계정

애플리케이션 실행 시 `CommandLineRunner`로 테스트 데이터가 자동 생성됩니다.

| email | password | role |
| --- | --- | --- |
| demo@finditem.com | password123 | ROLE_USER |
| manager@finditem.com | password123 | ROLE_ADMIN |

## 인증 API

### 회원가입

```http
POST /auth/signup
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123",
  "nickname": "사용자"
}
```

### 로그인

```http
POST /auth/login
Content-Type: application/json

{
  "email": "demo@finditem.com",
  "password": "password123"
}
```

응답의 `accessToken`을 인증이 필요한 요청에 사용합니다.

```http
Authorization: Bearer {accessToken}
```

### 토큰 재발급

```http
POST /auth/refresh
Content-Type: application/json

{
  "refreshToken": "{refreshToken}"
}
```

## 분실물 API

| Method | URL | 설명 | 인증 |
| --- | --- | --- | --- |
| GET | `/lost-items` | 분실물 목록 및 검색 | 불필요 |
| GET | `/lost-items/{id}` | 분실물 상세 조회 | 불필요 |
| GET | `/lost-items/my` | 내 분실물 목록 | 필요 |
| POST | `/lost-items` | 분실물 등록 | 필요 |
| PUT | `/lost-items/{id}` | 분실물 수정 | 필요 |
| DELETE | `/lost-items/{id}` | 분실물 삭제 | 필요 |

검색 파라미터:

```text
/lost-items?keyword=지갑&location=급식실&status=OPEN
```

등록 예시:

```http
POST /lost-items
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "title": "검은색 지갑 분실",
  "description": "학생증이 들어 있습니다.",
  "imageUrl": "https://example.com/wallet.jpg",
  "lostLocation": "급식실",
  "lostAt": "2026-05-28"
}
```

## 습득물 API

| Method | URL | 설명 | 인증 |
| --- | --- | --- | --- |
| GET | `/found-items` | 습득물 목록 및 검색 | 불필요 |
| GET | `/found-items/{id}` | 습득물 상세 조회 | 불필요 |
| GET | `/found-items/my` | 내 습득물 목록 | 필요 |
| POST | `/found-items` | 습득물 등록 | 필요 |
| PUT | `/found-items/{id}` | 습득물 수정 | 필요 |
| DELETE | `/found-items/{id}` | 습득물 삭제 | 필요 |

검색 파라미터:

```text
/found-items?keyword=우산&location=교무실&status=OPEN
```

등록 예시:

```http
POST /found-items
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "title": "파란색 우산 습득",
  "description": "본관에서 발견했습니다.",
  "imageUrl": "https://example.com/umbrella.jpg",
  "foundLocation": "본관 1층",
  "storageLocation": "교무실",
  "foundAt": "2026-05-28"
}
```

## 예외 응답 형식

```json
{
  "timestamp": "2026-05-28T12:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "분실물 게시글을 찾을 수 없습니다.",
  "path": "/lost-items/999"
}
```

## AI 활용 기록 안내

프로젝트 보고서에는 AI를 사용한 부분을 숨기지 말고, 사용한 도구와 프롬프트, 적용 내용을 구체적으로 기록해야 합니다.
