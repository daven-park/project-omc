# 방탈출 예약 및 리뷰 웹앱 — 구현 플랜

**작성일**: 2026-04-15
**버전**: 1.0
**스택**: React + Spring Boot (Java) + PostgreSQL

---

## 1. Requirements Summary

### 핵심 기능
1. **지역별 테마 탐색** — 서울/경기 기준 방탈출 업체 및 테마 목록 조회
2. **테마 상세 페이지** — 평점, 리뷰 목록, 예약 버튼
3. **예약 연결** — 날짜 선택 후 해당 업체 예약 페이지로 직접 이동 (딥링크)
4. **가용성 크롤링** — 업체별 Naver 예약 / 개별 사이트 크롤링으로 잔여 시간대 표시
5. **회원 기능** — 이메일+비밀번호 / 구글·카카오 OAuth
6. **동반자 태그**
   - 리뷰 작성 시 `@닉네임` 태그 → 태그된 회원에게 알림
   - 방문 기록 등록 시 동반자 선택 → 마이페이지에서 함께 한 기록 조회

### 서비스 범위 (MVP)
- 지역: 서울(홍대·혼대·신나도 등), 경기(수원·성남 등)
- 크롤링 대상: 네이버 예약 연동 업체 위주 + 개별 업체 사이트

---

## 2. Acceptance Criteria

### 2-1. 테마 탐색
- [ ] `/themes?region=서울&district=홍대` 요청 시 200ms 이내 결과 반환
- [ ] 결과에 테마명, 업체명, 평균 평점(소수점 1자리), 리뷰 수, 대표 이미지 URL 포함
- [ ] 지역 필터 변경 시 목록 즉시 갱신 (클라이언트 상태)

### 2-2. 테마 상세 / 예약
- [ ] 테마 상세 페이지에서 날짜 + 시간대 선택 가능
- [ ] "예약하기" 버튼 클릭 시 선택 날짜가 파라미터로 포함된 업체 예약 URL로 새 탭 이동
- [ ] 잔여석이 없는 시간대는 비활성화로 표시 (크롤링 결과 기반)

### 2-3. 크롤링
- [ ] 크롤링 스케줄러는 매 30분마다 등록된 테마의 예약 가용성을 갱신
- [ ] 크롤링 실패 시 마지막 성공 데이터 + "정보 갱신 중" 라벨 표시
- [ ] Naver 예약 페이지에서 날짜별 잔여 시간대 파싱 성공률 ≥ 80%

### 2-4. 회원 / 인증
- [ ] 이메일+비밀번호 회원가입: 이메일 중복 체크, 비밀번호 8자 이상
- [ ] 구글/카카오 OAuth 로그인 후 자동 회원 연동
- [ ] JWT access token(15분) + refresh token(7일) 발급 및 자동 갱신

### 2-5. 리뷰 & 동반자
- [ ] 리뷰 작성 폼에서 `@` 입력 시 회원 닉네임 자동완성 드롭다운 표시
- [ ] 태그된 회원에게 인앱 알림 + (옵션) 이메일 알림 발송
- [ ] 방문 기록 생성 시 동반자 선택 → 각 동반자의 마이페이지에서 해당 기록 확인 가능
- [ ] 마이페이지 `/mypage/history`에서 본인이 참여한 모든 방문 기록 조회

---

## 3. System Architecture

```
[React SPA]
  └── Vite + React 18 + TypeScript
  └── React Query (서버 상태)
  └── Zustand (클라이언트 상태)
  └── Tailwind CSS + shadcn/ui

[Spring Boot API]  ← REST/JSON
  └── Spring Security (JWT + OAuth2)
  └── Spring Data JPA (PostgreSQL)
  └── Spring Scheduler (크롤링)
  └── Jsoup + Playwright (크롤링)

[PostgreSQL]
  └── 업체/테마/리뷰/회원/방문기록 데이터

[외부]
  └── 구글 OAuth2, 카카오 OAuth2
  └── 업체 예약 사이트 (크롤링 대상)
```

---

## 4. Database Schema

### 4-1. 핵심 테이블

```sql
-- 업체
CREATE TABLE stores (
  id          BIGSERIAL PRIMARY KEY,
  name        VARCHAR(100) NOT NULL,
  region      VARCHAR(50)  NOT NULL,  -- '서울', '경기'
  district    VARCHAR(50)  NOT NULL,  -- '홍대', '수원'
  address     VARCHAR(200),
  booking_url VARCHAR(500) NOT NULL,  -- 예약 베이스 URL
  booking_type VARCHAR(30) DEFAULT 'naver', -- 'naver'|'custom'
  created_at  TIMESTAMPTZ DEFAULT NOW()
);

-- 테마
CREATE TABLE themes (
  id          BIGSERIAL PRIMARY KEY,
  store_id    BIGINT REFERENCES stores(id),
  name        VARCHAR(100) NOT NULL,
  genre       VARCHAR(50),
  difficulty  SMALLINT CHECK(difficulty BETWEEN 1 AND 5),
  min_players SMALLINT,
  max_players SMALLINT,
  duration_min SMALLINT,
  image_url   VARCHAR(500),
  description TEXT,
  created_at  TIMESTAMPTZ DEFAULT NOW()
);

-- 회원
CREATE TABLE users (
  id          BIGSERIAL PRIMARY KEY,
  email       VARCHAR(200) UNIQUE NOT NULL,
  password    VARCHAR(200),         -- 소셜 전용 계정은 NULL 가능
  nickname    VARCHAR(50) UNIQUE NOT NULL,
  provider    VARCHAR(20) DEFAULT 'local', -- 'local'|'google'|'kakao'
  provider_id VARCHAR(200),
  created_at  TIMESTAMPTZ DEFAULT NOW()
);

-- 리뷰
CREATE TABLE reviews (
  id          BIGSERIAL PRIMARY KEY,
  theme_id    BIGINT REFERENCES themes(id),
  user_id     BIGINT REFERENCES users(id),
  rating      SMALLINT CHECK(rating BETWEEN 1 AND 5),
  content     TEXT,
  is_spoiler  BOOLEAN DEFAULT FALSE,
  created_at  TIMESTAMPTZ DEFAULT NOW()
);

-- 리뷰 태그 (동반자 @태그)
CREATE TABLE review_tags (
  id          BIGSERIAL PRIMARY KEY,
  review_id   BIGINT REFERENCES reviews(id) ON DELETE CASCADE,
  tagged_user_id BIGINT REFERENCES users(id),
  UNIQUE(review_id, tagged_user_id)
);

-- 방문 기록
CREATE TABLE visit_records (
  id          BIGSERIAL PRIMARY KEY,
  theme_id    BIGINT REFERENCES themes(id),
  owner_id    BIGINT REFERENCES users(id),  -- 기록 작성자
  visited_at  DATE NOT NULL,
  is_cleared  BOOLEAN,
  created_at  TIMESTAMPTZ DEFAULT NOW()
);

-- 방문 기록 동반자
CREATE TABLE visit_companions (
  visit_record_id BIGINT REFERENCES visit_records(id) ON DELETE CASCADE,
  user_id         BIGINT REFERENCES users(id),
  PRIMARY KEY (visit_record_id, user_id)
);

-- 예약 가용성 (크롤링 결과)
CREATE TABLE availability_slots (
  id          BIGSERIAL PRIMARY KEY,
  theme_id    BIGINT REFERENCES themes(id),
  slot_date   DATE NOT NULL,
  slot_time   TIME NOT NULL,
  available   BOOLEAN NOT NULL,
  crawled_at  TIMESTAMPTZ DEFAULT NOW(),
  UNIQUE(theme_id, slot_date, slot_time)
);
```

---

## 5. Implementation Steps

### Phase 1 — 프로젝트 뼈대 (1~2일)

**Backend**
1. Spring Initializr로 프로젝트 생성
   - 의존성: `spring-web`, `spring-data-jpa`, `spring-security`, `postgresql`, `lombok`, `jsoup`
   - `src/main/resources/application.yml` — DB/JWT 설정
2. 엔티티 클래스 작성 (`Store`, `Theme`, `User`, `Review`, `ReviewTag`, `VisitRecord`, `VisitCompanion`, `AvailabilitySlot`)
3. `FlywayMigration` 또는 `ddl-auto: validate` + 마이그레이션 SQL 작성 (`src/main/resources/db/migration/V1__init.sql`)

**Frontend**
4. `npm create vite@latest escape-room-front -- --template react-ts`
5. `tailwind.config.js` + `shadcn/ui` 초기화
6. React Query, Zustand, React Router v6 설치 및 Provider 구성
7. Axios 인스턴스 (`src/lib/api.ts`) — JWT 헤더 자동 주입 + refresh 인터셉터

---

### Phase 2 — 인증 (2~3일)

**Backend**
8. `JwtTokenProvider` — access/refresh 토큰 생성·검증 (`src/main/java/.../security/JwtTokenProvider.java`)
9. `UserDetailsServiceImpl`, `SecurityConfig` — BCrypt 패스워드, 화이트리스트 경로
10. `AuthController` (`/api/auth/signup`, `/api/auth/login`, `/api/auth/refresh`)
11. OAuth2 설정 — `application.yml` google/kakao client-id/secret, `OAuth2SuccessHandler` (JWT 발급 후 프론트 콜백 리다이렉트)

**Frontend**
12. 로그인/회원가입 페이지 (`src/pages/AuthPage.tsx`)
13. 구글/카카오 소셜 로그인 버튼 → OAuth2 리다이렉트
14. `useAuthStore` (Zustand) — token 저장, 자동 갱신 로직

---

### Phase 3 — 테마 탐색 & 상세 (3~4일)

**Backend**
15. `StoreRepository`, `ThemeRepository` (JPA)
16. `ThemeController` (`/api/themes?region=&district=&page=`)
17. `ThemeDetailController` (`/api/themes/{id}`) — 테마 + 평균 평점 + 리뷰 목록
18. 관리자용 업체/테마 등록 API (`/api/admin/stores`, `/api/admin/themes`)

**Frontend**
19. 메인 페이지 — 지역/구 필터 셀렉트 + 테마 카드 그리드 (`src/pages/HomePage.tsx`)
20. 테마 상세 페이지 — 이미지, 난이도/인원/시간, 평점, 리뷰 목록 (`src/pages/ThemePage.tsx`)
21. 날짜 선택 캘린더 컴포넌트 (`src/components/DatePicker.tsx`) — 시간대 버튼 연동

---

### Phase 4 — 크롤링 (3~4일)

**Backend**
22. `CrawlerService` 인터페이스 + `NaverBookingCrawler` 구현체 (`src/main/java/.../crawler/`)
    - Jsoup으로 네이버 예약 페이지 파싱
    - JavaScript 렌더링 필요 시 Playwright Java 바인딩 사용
23. `AvailabilityScheduler` — `@Scheduled(fixedDelay = 30 * 60 * 1000)` (30분 주기)
24. `AvailabilityRepository` — `UPSERT` (slot_date + slot_time 기준 중복 제거)
25. `/api/themes/{id}/availability?date=2026-04-20` API — 해당 날짜 가용 시간대 반환

**Frontend**
26. 상세 페이지 날짜 선택 시 `useQuery(['availability', themeId, date])` 호출
27. 잔여 시간대 버튼 — 가용: 클릭 가능, 마감: 회색 비활성화
28. "예약하기" 버튼 → `window.open(bookingUrl + '?date=' + selectedDate + '&time=' + selectedTime)`

---

### Phase 5 — 리뷰 & 동반자 태그 (2~3일)

**Backend**
29. `ReviewController` (`POST /api/themes/{id}/reviews`) — rating, content, taggedUserIds[]
30. `ReviewTagService` — review 저장 후 태그된 유저에게 `Notification` 엔티티 생성
31. `NotificationController` (`GET /api/notifications`) — 읽지 않은 알림 목록
32. `VisitRecordController` (`POST /api/visit-records`) — themeId, visitedAt, isCleared, companionIds[]
33. `GET /api/mypage/history` — 본인이 owner이거나 companion인 모든 방문 기록

**Frontend**
34. 리뷰 작성 폼 (`src/components/ReviewForm.tsx`)
    - `@` 입력 시 `GET /api/users/search?nickname=` 호출 → 드롭다운
    - 선택된 닉네임은 태그 칩으로 표시
35. 방문 기록 폼 (`src/components/VisitRecordForm.tsx`) — 테마 선택, 날짜, 동반자 검색
36. 마이페이지 (`src/pages/MyPage.tsx`) — 탭: 내 리뷰 / 방문 기록 / 알림

---

### Phase 6 — 마무리 & 배포 (2일)

37. SEO — `react-helmet` 또는 meta 태그 (테마명/지역 포함)
38. 에러 바운더리, 스켈레톤 로딩 UI
39. 백엔드: Docker 이미지 빌드 (`Dockerfile`), `docker-compose.yml` (app + PostgreSQL)
40. 프론트엔드: Vercel 또는 Netlify 배포, 환경변수 설정
41. GitHub Actions CI — 빌드 + Checkstyle + ESLint

---

## 6. API Endpoints Summary

| Method | Path | 설명 |
|--------|------|------|
| POST | `/api/auth/signup` | 이메일 회원가입 |
| POST | `/api/auth/login` | 로그인 → JWT |
| POST | `/api/auth/refresh` | 토큰 갱신 |
| GET | `/api/themes` | 테마 목록 (지역 필터) |
| GET | `/api/themes/{id}` | 테마 상세 |
| GET | `/api/themes/{id}/availability` | 날짜별 가용 시간대 |
| GET | `/api/themes/{id}/reviews` | 리뷰 목록 |
| POST | `/api/themes/{id}/reviews` | 리뷰 작성 |
| POST | `/api/visit-records` | 방문 기록 등록 |
| GET | `/api/mypage/history` | 나의 방문 기록 |
| GET | `/api/notifications` | 알림 목록 |
| GET | `/api/users/search?nickname=` | 동반자/태그 검색 |

---

## 7. Risks and Mitigations

| 위험 | 가능성 | 영향 | 대응 방안 |
|------|--------|------|-----------|
| 네이버 예약 페이지 구조 변경 → 크롤링 깨짐 | 높음 | 높음 | 크롤러 실패 감지 알림 + 마지막 성공 캐시 반환. 구조 변경 시 파서만 교체하도록 `CrawlerService` 인터페이스 추상화 |
| Playwright 서버 메모리 사용량 과다 | 중간 | 중간 | 크롤링 대상 수 제한(초기 30개 이하), 브라우저 인스턴스 풀 관리 |
| OAuth 콜백 URL 미등록 (구글/카카오) | 낮음 | 높음 | 개발/운영 환경 각각 허용 URL 등록 가이드 문서화 |
| 업체 측 예약 URL 구조가 날짜 파라미터 미지원 | 중간 | 낮음 | 파라미터 없이 업체 예약 페이지 루트로 이동. 날짜는 클립보드에 복사 안내 |
| @태그 알림 스팸 | 낮음 | 중간 | 리뷰당 최대 태그 10명 제한, 차단 기능 추가 (후속 기능) |

---

## 8. Verification Steps

1. **통합 테스트** (Spring Boot `@SpringBootTest`)
   - 회원가입 → 로그인 → JWT 발급 → 보호된 API 접근 플로우
   - 리뷰 저장 시 `review_tags` 레코드 및 `notifications` 레코드 생성 확인

2. **크롤링 테스트**
   - `NaverBookingCrawlerTest`: Jsoup을 이용한 HTML fixture 파싱 단위 테스트
   - 실 사이트 대상 수동 smoke test (CI에서는 제외)

3. **프론트엔드 E2E** (Playwright 또는 Cypress)
   - 로그인 → 테마 검색 → 날짜 선택 → 예약 버튼 클릭 → 새 탭 URL 검증
   - 리뷰 작성 → @태그 → 알림 발생 확인

4. **성능 기준**
   - `/api/themes` 목록 응답: p99 < 300ms (인덱스: `themes.store_id`, `stores.region`)
   - 크롤링 스케줄러 단일 실행 시간: < 5분 (30개 테마 기준)

---

## 9. 개발 순서 권장 타임라인

| 주차 | 목표 |
|------|------|
| 1주차 | Phase 1 (뼈대) + Phase 2 (인증) |
| 2주차 | Phase 3 (테마 탐색) + Phase 4 (크롤링 기본) |
| 3주차 | Phase 5 (리뷰·동반자) + Phase 6 일부 |
| 4주차 | 버그 수정, 크롤링 안정화, 배포 |

---

*Plan saved: `.omc/plans/escape-room-webapp.md`*
