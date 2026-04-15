# 방탈출 예약 & 리뷰 웹앱

지역별 방탈출 테마 탐색, 평점/리뷰, 예약 연결, 회원/동반자 기록 서비스

## 기술 스택

| 영역 | 기술 |
|------|------|
| Frontend | React 18 + TypeScript + Vite + Tailwind CSS |
| Backend | Spring Boot 3 + Java 21 + Spring Security |
| Database | PostgreSQL 16 |
| ORM | Spring Data JPA + Flyway |
| 테스트 | JUnit5 + Testcontainers + ArchUnit / Vitest |

## 로컬 개발 환경 실행

### 1. PostgreSQL 실행

```bash
docker compose up -d
```

### 2. Backend 실행

```bash
cd backend
./gradlew bootRun
# http://localhost:8080
```

### 3. Frontend 실행

```bash
cd frontend
pnpm install
pnpm dev
# http://localhost:3000
```

### 4. Pre-commit 훅 설치 (최초 1회)

```bash
# 루트에서
npm install   # 또는 pnpm install
npx husky     # .husky 훅 활성화
```

## 테스트 실행

```bash
# Backend (unit + arch + integration)
cd backend && ./gradlew test

# Frontend
cd frontend && pnpm test
```

## 코드 스타일

- **Backend**: Google Java Format (Spotless) + Checkstyle
  - `./gradlew spotlessApply` — 자동 포맷
  - `./gradlew spotlessCheck` — 검증
- **Frontend**: Prettier + ESLint
  - `pnpm format` — 자동 포맷
  - `pnpm lint` — 검증
- **커밋 메시지**: Conventional Commits 형식 강제 (`feat:`, `fix:`, `chore:` 등)

## 브랜치 전략

```
main          ← PR 머지만 허용 (CI 통과 필수)
feat/*        ← 기능 개발 (git worktree 사용)
```

## 환경 변수

Backend `application.yml` 기본값:

| 변수 | 기본값 | 설명 |
|------|--------|------|
| `DB_HOST` | localhost | DB 호스트 |
| `DB_PORT` | 5432 | DB 포트 |
| `DB_NAME` | escaperoom | DB 이름 |
| `DB_USERNAME` | escaperoom | DB 유저 |
| `DB_PASSWORD` | escaperoom | DB 비밀번호 |
| `JWT_SECRET` | (변경 필요) | JWT 서명 키 |
