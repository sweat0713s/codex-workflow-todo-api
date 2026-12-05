# 프로젝트 확정 요구사항

## 1. 명시된 요구사항

- 회원가입, 로그인, 내 정보 조회 기능을 제공합니다.
- TODO 생성, 목록 조회, 단건 조회, 수정, 삭제 기능을 제공합니다.
- TODO는 로그인한 사용자 본인의 TODO만 다룹니다.
- 로그인에 성공하면 다음 형식으로 토큰을 반환합니다.
  ```json
  { "access_token": "..." }
  ```
- 인증이 필요한 요청은 `Authorization: Bearer <token>` 헤더를 사용합니다.
- 토큰 만료 시간은 자유롭게 정할 수 있습니다. 예: 1시간.
- Refresh Token은 구현하지 않아도 됩니다.

## 2. 기술 제약

- Spring Boot
- Java 17 이상
- Gradle
- JPA
- SQLite3
- JUnit5

### SQLite 설정

- 다음 의존성을 추가합니다.
  - `org.xerial:sqlite-jdbc`
  - `org.hibernate.orm:hibernate-community-dialects`
- dialect는 `org.hibernate.community.dialect.SQLiteDialect`로 설정합니다.
- `ddl-auto: update`로 설정합니다.

## 3. API

총 13개 API를 구현합니다.

### 사용자

| Method | Path | 설명 | 인증 |
| --- | --- | --- | --- |
| POST | `/users/signup` | 회원가입 | - |
| POST | `/users/login` | 로그인, `access_token` 반환 | - |
| GET | `/users/me` | 내 정보 조회 | 필요 |
| POST | `/users/me/verify-password` | 현재 비밀번호 확인 | 필요 |
| PUT | `/users/me` | 비밀번호를 제외한 회원정보 수정 | 필요 |
| PUT | `/users/me/password` | 비밀번호 변경 | 필요 |
| DELETE | `/users/me` | 회원 탈퇴 | 필요 |

### TODO

로그인한 사용자 본인의 TODO만 다룹니다.

| Method | Path | 설명 | 인증 |
| --- | --- | --- | --- |
| POST | `/todos` | 생성 | 필요 |
| GET | `/todos` | 내 목록 조회 | 필요 |
| GET | `/todos/search?keyword=` | 제목으로 검색 | 필요 |
| GET | `/todos/{id}` | 단건 조회 | 필요 |
| PUT | `/todos/{id}` | 수정 | 필요 |
| DELETE | `/todos/{id}` | 삭제 | 필요 |

## 4. 테스트 시나리오

아래 시나리오를 테스트 코드로 작성합니다. 단위 테스트 또는 통합 테스트 등 방식은 자유이며, 커버리지 수치는 평가하지 않습니다.

1. 회원가입 → 로그인 → 발급받은 토큰으로 `/users/me` 조회 성공
2. TODO 생성 → 목록 조회 → 수정 → 삭제
3. 토큰 없이 인증이 필요한 API를 요청하면 401
4. 존재하지 않는 TODO ID로 요청하면 404
5. 제목으로 TODO를 검색하면 로그인한 사용자 본인의 TODO만 조회
6. 현재 비밀번호를 확인한 뒤 회원정보를 수정하고 변경 결과 조회
7. 현재 비밀번호와 새 비밀번호 확인값을 검증받아 비밀번호 변경
8. 회원 탈퇴 후 기존 토큰으로 인증 필수 API를 요청하면 401

## 5. 실행 조건

- README에 적힌 명령어만으로 테이블이 생성되어야 합니다.
- SQL을 직접 실행해야 하는 방식은 허용하지 않습니다.
- 테스트는 아래 명령어 중 하나로 실행되어야 합니다.
  ```bash
  ./gradlew test
  ```

  또는
  ```bash
  ./mvnw test
  ```
