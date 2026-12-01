# 기술 설계

## 기준과 문서 상태

기준 문서:

- [requirements.md](requirements.md)
- [requirement-decisions.md](requirement-decisions.md)

표기:

- **확정**: 기준 문서와 D01~D07에 명시된 내용
- **채택**: T01~T21의 구현 방법으로, 사용자가 현재 내용대로 채택
- **확정**: JWT 사용과 U01~U06의 구체적인 선택

확정된 기능과 응답 규칙을 유지한다.
채택한 기술 설계는 과제 요구사항의 범위를 넓히지 않는다.

## 1. 프로젝트 구조와 주요 컴포넌트

### 패키지 구성 — 채택

```text
com.example.todo
├── TodoApplication
├── user
│   ├── User
│   ├── UserController
│   ├── UserService
│   ├── UserRepository
│   └── dto
├── todo
│   ├── Todo
│   ├── TodoController
│   ├── TodoService
│   ├── TodoRepository
│   └── dto
├── auth
│   ├── SecurityConfig
│   ├── TokenService
│   └── TokenAuthenticationFilter
└── common
    └── exception
        ├── ErrorResponse
        └── GlobalExceptionHandler
```

### 책임 — 채택

| 구성 요소 | 책임 |
| --- | --- |
| Controller | 요청 수신, 입력 검증, 상태 코드와 DTO 반환 |
| Service | 업무 처리, 소유권 확인, 트랜잭션 관리 |
| Repository | JPA 기반 데이터 조회·저장 |
| Entity | 테이블과 관계 매핑 |
| DTO | 외부에 공개할 요청·응답 형식 정의 |
| TokenService | 토큰 발급·검증 |
| TokenAuthenticationFilter | Bearer 토큰을 인증 정보로 변환 |
| SecurityConfig | 공개·인증 필수 경로와 인증 오류 처리 설정 |
| GlobalExceptionHandler | 입력·업무 예외를 공통 오류 응답으로 변환 |

서비스별 인터페이스나 범용 기반 클래스를 별도로 만들지 않는다.
Entity는 직접 응답하지 않고 DTO로 변환한다.

## 2. 데이터 모델

### 확정된 데이터 범위

- 가입·로그인: username, password
- 사용자 응답: id, username
- TODO 입력: title
- TODO 응답: id, title
- TODO는 한 사용자에게 속하며 본인 데이터만 처리

### users 테이블 — 채택

| 컬럼 | Java 타입 | SQLite 저장 타입 | 제약 |
| --- | --- | --- | --- |
| id | Long | INTEGER | PK, 자동 생성 |
| username | String | TEXT | NOT NULL, UNIQUE |
| password_hash | String | TEXT | NOT NULL |

- password 원문 대신 해시를 저장한다.
- username 중복은 서비스 확인과 DB UNIQUE 제약으로 처리한다.
- 비밀번호와 해시는 API 응답에 포함하지 않는다.

### todos 테이블 — 채택

| 컬럼 | Java 타입 | SQLite 저장 타입 | 제약 |
| --- | --- | --- | --- |
| id | Long | INTEGER | PK, 자동 생성 |
| title | String | TEXT | NOT NULL |
| user_id | Long | INTEGER | NOT NULL, FK → users.id |

관계:

```text
users 1 ───── N todos
```

- Todo에서 User를 참조하는 단방향 다대일 관계를 사용한다.
- User에는 TODO 컬렉션을 두지 않는다.
- 소유자 참조를 통한 사용자 생성·삭제 전파를 설정하지 않는다.
- 소유자는 요청 본문이 아닌 인증 정보로 지정한다.
- 완료 여부, 생성 시각 등의 필드를 추가하지 않는다.
- 사용자·TODO의 `Long id`는 `GenerationType.IDENTITY`로 매핑해 DB가 생성한다 (U05). 별도 ID 관리 테이블은 두지 않는다.

표의 SQLite 타입은 의도한 저장 형태다.
실제 Hibernate 생성 스키마와 PK 자동 생성,
FK·UNIQUE 제약 적용 여부는 구현 시 확인한다.

## 3. SQLite 설정

### 확정

의존성:

- org.xerial:sqlite-jdbc
- org.hibernate.orm:hibernate-community-dialects

설정:

- dialect: org.hibernate.community.dialect.SQLiteDialect
- ddl-auto: update

README의 명령만으로 테이블이 생성되어야 한다.

### 실행 환경과 의존성 — 확정 (U01)

| 항목 | 버전·선택 |
| --- | --- |
| JDK | Amazon Corretto 17 |
| Spring Boot | 3.5.16 |
| Gradle Wrapper | 8.14.3 |
| SQLite JDBC | 3.54.1.0 |
| Hibernate Core·Community Dialects, JUnit5 | Spring Boot가 관리하는 버전 |

현재 사용하는 Corretto 17을 유지하고, Spring Boot가 지원하는 Gradle 버전을 사용한다. Hibernate와 JUnit5의 세부 버전은 Spring Boot 의존성 관리에 맡겨 버전 불일치를 줄인다.

### 연결과 초기화 — 채택

| 항목 | 채택한 내용 |
| --- | --- |
| 실행 DB | 프로젝트 루트 기준 data/todo.db |
| JDBC URL | jdbc:sqlite:./data/todo.db |
| 외래 키 검사 | 모든 연결에서 활성화 |
| 테스트 DB | 별도 임시 SQLite 파일 |

시작 과정:

1. 프로젝트 루트 기준 data 디렉터리가 없으면 애플리케이션이 생성한 뒤 SQLite 파일에 연결한다.
2. 파일이 없으면 생성한다.
3. Hibernate가 Entity 매핑을 기준으로 테이블을 생성한다.
4. HTTP 요청 처리를 시작한다.

HikariCP의 `spring.datasource.hikari.connection-init-sql`에 `PRAGMA foreign_keys=ON`을 지정해 새 연결마다 트랜잭션 시작 전에 외래 키 검사를 활성화한다 (U06). 사용자가 SQL을 직접 실행하는 과정은 없다.

사용자에게 수동 SQL 실행을 요구하지 않는다.
Hibernate와 community-dialects는 호환되는 버전을 사용한다.

## 4. 공통 API 규칙

### 확정

- 인증 헤더: Authorization: Bearer <token>
- 필수 입력값 누락과 빈 값은 거부
- 오류 응답은 message 필드 사용
- 삭제 성공은 본문 없는 204

### 입력 처리 — 채택

- 본문이 있는 요청·응답은 JSON을 사용한다.
- 필수 문자열의 null, 빈 문자열, 공백만 있는 값을 거부한다.
- 잘못된 JSON과 필드 타입은 400으로 처리한다.
- ID를 숫자로 해석할 수 없으면 400으로 처리한다.
- 숫자로 해석되지만 데이터가 없으면 404로 처리한다.
- username은 대소문자를 구분한다.
- 가입과 로그인에서 username의 앞뒤 공백을 제거한 후 필수값 검증, 중복 확인, 저장 및 사용자 조회에 사용한다. 응답에도 정리된 username을 사용한다.
- 앞뒤 공백 제거 후 username이 비어 있으면 400으로 처리한다.
- password는 앞뒤 공백을 제거하거나 변환하지 않고 입력값 그대로 해시 생성·비교에 사용한다. 필수값과 공백만 있는 값에 대한 검증은 유지한다.
- title은 자동 trim이나 변환 없이 처리한다.
- 별도의 길이 제한은 이 예시에서 추가하지 않는다.

NOT NULL 제약만으로 빈 문자열을 막을 수 없으므로
문자열 검증은 애플리케이션에서 수행한다.

### 공통 오류 응답

```json
{
  "message": "오류 설명"
}
```

오류 메시지의 구체적인 문구는 예시이며, 응답 형식은 채택한 설계를 따른다.

## 5. API 상세

경로, 인증 여부, 성공 상태와 응답 필드는 확정 사항이다.
내부 처리 순서는 채택한 설계를 따른다.

### 5.1 POST /users/signup

인증: 불필요

요청:

```json
{
  "username": "user1",
  "password": "example-password"
}
```

성공: 201 Created

```json
{
  "id": 1,
  "username": "user1"
}
```

처리:

1. 입력값 검증
2. username 중복 확인
3. 비밀번호 해시 생성
4. 사용자 저장
5. id와 username 반환

오류:

- 입력 오류: 400
- username 중복: 409

### 5.2 POST /users/login

인증: 불필요

요청:

```json
{
  "username": "user1",
  "password": "example-password"
}
```

성공: 200 OK

```json
{
  "access_token": "<발급된 토큰>"
}
```

처리:

1. 입력값 검증
2. username으로 사용자 조회
3. 비밀번호와 저장된 해시 비교
4. 유효 기간 1시간의 토큰 발급

오류:

- 입력 누락·빈 값·형식 오류: 400
- 사용자명 또는 비밀번호 불일치: 401

채택: 사용자 존재 여부에 따라 로그인 실패 메시지를 구분하지 않는다.

### 5.3 GET /users/me

인증: 필요  
요청 본문: 없음

성공: 200 OK

```json
{
  "id": 1,
  "username": "user1"
}
```

처리:

1. 토큰 검증
2. 인증된 사용자 조회
3. id와 username 반환

오류:

- 인증 오류: 401

### 5.4 POST /todos

인증: 필요

요청:

```json
{
  "title": "요구사항 확인"
}
```

성공: 201 Created

```json
{
  "id": 1,
  "title": "요구사항 확인"
}
```

처리:

1. 인증과 title 검증
2. 인증된 사용자를 소유자로 지정
3. TODO 저장
4. id와 title 반환

오류:

- 입력 오류: 400
- 인증 오류: 401

### 5.5 GET /todos

인증: 필요  
요청 본문: 없음

성공: 200 OK

```json
[
  {
    "id": 1,
    "title": "요구사항 확인"
  },
  {
    "id": 2,
    "title": "테스트 작성"
  }
]
```

빈 결과:

```json
[]
```

처리:

1. 인증 확인
2. 인증된 사용자 ID로 목록 조회
3. TODO 객체 배열 반환

채택: ID 오름차순으로 반환한다.

오류:

- 인증 오류: 401

### 5.6 GET /todos/{id}

인증: 필요  
요청 예: GET /todos/1  
요청 본문: 없음

성공: 200 OK

```json
{
  "id": 1,
  "title": "요구사항 확인"
}
```

처리:

1. 인증 확인
2. TODO ID와 사용자 ID를 함께 조건으로 조회
3. 결과 반환

오류:

- ID 형식 오류: 400
- 인증 오류: 401
- 없거나 다른 사용자 소유의 TODO: 404

### 5.7 PUT /todos/{id}

인증: 필요  
요청 예: PUT /todos/1

요청:

```json
{
  "title": "요구사항 검토 완료"
}
```

성공: 200 OK

```json
{
  "id": 1,
  "title": "요구사항 검토 완료"
}
```

처리:

1. 인증과 입력값 검증
2. TODO ID와 사용자 ID로 조회
3. title을 요청값으로 교체
4. 수정 결과 반환

title은 필수이며 ID와 소유자는 변경하지 않는다.

오류:

- 입력·ID 형식 오류: 400
- 인증 오류: 401
- 없거나 다른 사용자 소유의 TODO: 404

### 5.8 DELETE /todos/{id}

인증: 필요  
요청 예: DELETE /todos/1  
요청 본문: 없음

성공: 204 No Content  
응답 본문: 없음

처리:

1. 인증 확인
2. TODO ID와 사용자 ID로 조회
3. 해당 TODO 삭제

오류:

- ID 형식 오류: 400
- 인증 오류: 401
- 없거나 다른 사용자 소유의 TODO: 404

## 6. 인증과 TODO 소유권 검증

### 확정

- Bearer 토큰 사용
- 토큰 만료 1시간
- 로그인 실패와 만료·잘못된 토큰은 401
- 타인 소유 TODO 접근은 404

### 비밀번호 처리 — 채택

- Spring Security의 PasswordEncoder를 사용한다.
- 솔트가 포함된 적응형 단방향 해시로 저장한다.
- 가입 시 해시를 생성하고 로그인 시 비교 기능으로 검증한다.
- 원문 비밀번호와 해시는 로그에 남기지 않는다.
- `Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8()`을 사용한다 (U02). Spring Security가 제공하는 설정을 사용해 별도의 해시 매개변수 선택을 줄인다.

### JWT — 확정

JWT를 access token 형식으로 사용한다. 발급·검증에는 JJWT 0.13.0의 `jjwt-api`, `jjwt-impl`, `jjwt-jackson`을 같은 버전으로 사용한다 (U03). 라이브러리에 서명과 토큰 해석을 맡긴다.

Gradle에서는 `jjwt-api`를 `implementation`, `jjwt-impl`과 `jjwt-jackson`을 `runtimeOnly`로 추가한다.

| 클레임 | 값 |
| --- | --- |
| sub | 사용자 ID의 문자열 표현 |
| iat | 발급 시각 |
| exp | 발급 시각부터 1시간 후 |

서명 및 키 관리:

- HS256을 사용한다.
- 32바이트 난수 키를 Base64로 인코딩해 `JWT_SECRET` 환경변수로 전달한다. 애플리케이션은 Base64로 디코딩한 32바이트 키를 서명·검증에 사용한다 (U04).
- 키는 저장소에 커밋하지 않는다. 키가 없거나 Base64 디코딩에 실패하거나 길이가 32바이트 미만이면 애플리케이션 시작을 실패 처리한다.
- 허용 알고리즘을 서버 설정에서 고정한다.
- JWT 라이브러리를 사용하고 서명 코드를 직접 구현하지 않는다.
- 토큰에는 비밀번호 등 비밀 정보를 넣지 않는다.

검증 과정:

1. Authorization 헤더에서 Bearer 토큰 추출
2. 서명, 만료, 필수 클레임 확인
3. sub를 사용자 ID로 해석
4. 해당 사용자의 존재 확인
5. 인증 정보를 요청 처리 과정에 전달

검증 실패 또는 사용자가 없으면 401을 반환한다.

서버 세션과 쿠키를 인증에 사용하지 않는다.
이 전제에서 세션 생성과 CSRF 검사를 비활성화한다.
Refresh Token과 토큰 저장 테이블은 두지 않는다.

### 소유권 검증 — 채택

- 생성: 인증된 사용자를 소유자로 지정
- 목록: 인증된 사용자 ID로 조회 제한
- 조회·수정·삭제: TODO ID와 사용자 ID를 함께 조회 조건으로 사용

클라이언트가 지정한 사용자 ID로 소유권을 판단하지 않는다.
조건에 맞는 데이터가 없으면 404를 반환한다.

인증을 먼저 처리하므로 토큰이 없거나 잘못되면
TODO의 존재 여부를 확인하기 전에 401을 반환한다.

## 7. 트랜잭션과 예외 처리

### 트랜잭션 범위 — 채택

| 작업 | 범위 |
| --- | --- |
| 가입 | 중복 확인과 사용자 저장 |
| TODO 생성 | 소유자 지정과 저장 |
| TODO 수정 | 소유권 조건 조회와 제목 변경 |
| TODO 삭제 | 소유권 조건 조회와 삭제 |
| 조회 | 읽기 전용 처리 |

동시 가입 요청을 고려하여 DB의 username UNIQUE 위반도
409로 변환한다.

모든 DB 오류를 중복 가입 오류로 처리하지 않는다.

### 상태 코드 매핑

| 오류 | 상태 | 구분 |
| --- | --- | --- |
| 필수 입력 누락·빈 값 | 400 | 확정 |
| JSON·타입·ID 형식 오류 | 400 | 채택한 설계 |
| 로그인 실패 | 401 | 확정 |
| 토큰 누락·만료·오류 | 401 | 확정 |
| 없는 TODO | 404 | 확정 |
| 타인 소유 TODO | 404 | 확정 |
| 중복 가입 | 409 | 확정 |
| 예상하지 못한 서버 오류 | 500 | 채택한 설계 |

### 일관된 오류 처리 — 채택

- Controller와 Service 예외는 공통 예외 처리기에서 변환한다.
- 인증 필터 예외는 인증 실패 처리기에서 같은 JSON 형식으로 반환한다.
- 인증 실패 시 HTML 로그인 페이지나 리다이렉트를 반환하지 않는다.
- 내부 예외, SQL, 스택 추적을 응답에 노출하지 않는다.

예시:

```json
{
  "message": "이미 사용 중인 사용자명입니다."
}
```

```json
{
  "message": "인증 정보가 올바르지 않습니다."
}
```

```json
{
  "message": "TODO를 찾을 수 없습니다."
}
```

## 8. 테스트 전략

### 확정

- JUnit5 사용
- 필수 시나리오 4개 작성
- 커버리지 수치 목표 없음

### 구성 — 채택

Spring Boot와 MockMvc를 이용한 통합 테스트를 사용한다.

- 인증 필터부터 JPA까지 실제 흐름을 검증한다.
- Repository를 모킹하지 않고 SQLite를 사용한다.
- 임시 디렉터리에 테스트 전용 DB 파일을 생성한다.
- 실행용 data/todo.db와 분리한다.
- JPA로 테이블을 자동 생성한다.
- 테스트마다 TODO, 사용자 순서로 데이터를 정리한다.
- 테스트 간 실행 순서 의존성을 없앤다.
- 동일 DB에 대한 테스트 병렬 실행은 사용하지 않는다.
- 연결을 종료한 후 임시 파일을 정리한다.

### 필수 시나리오

| 시나리오 | 검증 항목 |
| --- | --- |
| 가입 → 로그인 → /users/me | 가입 201, 로그인 200, 토큰 존재, 내 정보 조회 200 및 사용자 일치 |
| 생성 → 목록 → 수정 → 삭제 | 생성 201, 목록 포함, 수정 200과 제목 변경, 삭제 204 및 삭제 반영 |
| 토큰 없는 요청 | 인증 필수 API에서 401 |
| 없는 TODO ID | 정상 인증 상태에서 404 |

### 보완 검증 — 채택

확정된 동작의 회귀를 방지하는 범위로 추가한다.

- 타인 TODO가 목록에 포함되지 않음
- 타인 TODO 조회·수정·삭제는 404
- 거부된 수정·삭제 요청이 원본 데이터에 영향을 주지 않음
- 만료·잘못된 토큰은 401
- 중복 가입은 409
- 필수값 누락·빈 값은 400
- 빈 목록은 []
- 비밀번호와 해시가 응답에 포함되지 않음

만료 테스트는 실제로 한 시간을 기다리지 않고
만료된 테스트 토큰이나 제어 가능한 시계를 사용한다.

## 9. README 실행 안내

아래 실행 구성은 채택했으며 구현 후 실제 검증 결과를 반영한다.

### 실행 환경

- Amazon Corretto 17과 Spring Boot 3.5.16
- 저장소에 포함된 Gradle Wrapper 8.14.3
- 최초 의존성 다운로드를 위한 네트워크
- DB 파일 생성 경로의 쓰기 권한

별도 SQLite 서버나 수동 테이블 생성은 필요하지 않게 한다.

### 환경 설정

README에 다음을 명시한다.

- JWT_SECRET 환경변수 설정 방법
- 키의 인코딩 방식과 최소 크기
- 안전한 난수 키를 생성하는 명령
- 설정이 없거나 잘못되었을 때의 시작 오류

키 생성·설정 명령 예시:

```bash
export JWT_SECRET="$(openssl rand -base64 32)"
```

테스트에는 별도의 테스트 전용 키를 사용한다.

### 실행

프로젝트 루트에서 실행:

```bash
./gradlew bootRun
```

채택한 기본 주소:

```text
http://localhost:8080
```

시작 시 data 디렉터리가 없으면 생성하고, data/todo.db와 테이블을 자동 생성한다.
재시작 후에도 파일에 저장된 데이터는 유지된다.

### 테스트

```bash
./gradlew test
```

테스트는 실행 DB와 별도의 임시 DB를 사용한다.

README에는 환경변수 준비부터 실행·테스트까지
필요한 모든 명령을 순서대로 제공한다.

## 10. 구현 완료 확인 항목

### 확정 요구사항

- [ ] 8개 API가 지정된 경로와 메서드로 동작한다.
- [ ] 가입·생성은 201이다.
- [ ] 로그인·조회·수정은 200이다.
- [ ] 삭제는 본문 없는 204이다.
- [ ] 로그인 응답은 access_token 형식이다.
- [ ] 사용자 응답은 id와 username이다.
- [ ] TODO 응답은 id와 title이다.
- [ ] 토큰 유효 기간은 1시간이다.
- [ ] 인증 실패는 401이다.
- [ ] 없는 TODO와 타인 소유 TODO는 404이다.
- [ ] 중복 가입은 409이다.
- [ ] 입력 오류는 400이다.
- [ ] 오류 본문은 message 필드를 사용한다.
- [ ] PUT은 필수 title로 제목을 교체한다.
- [ ] 사용자 본인의 TODO만 처리한다.
- [ ] 지정된 SQLite 설정을 사용한다.
- [ ] README 명령만으로 테이블이 생성된다.
- [ ] 필수 테스트 4개 시나리오가 통과한다.

### 채택한 기술 설계 검증

- [ ] 실제 생성 스키마의 PK·FK·UNIQUE 제약을 확인한다.
- [ ] 모든 DB 연결에서 외래 키 검사가 적용된다.
- [ ] 테스트 DB와 실행 DB가 분리된다.
- [ ] 비밀번호 원문이 저장되거나 응답에 노출되지 않는다.
- [ ] 인증 오류와 일반 오류가 같은 JSON 형식을 사용한다.
- [ ] README의 실행·테스트 명령을 직접 검증한다.

## 기술 선택 상태

이 절은 본문에 있는 기술 설계의 채택 상태와 남은 세부 선택을 정리한다. 요구사항과 D01~D07의 확정 내용은 재결정하지 않는다. 10절의 체크리스트는 구현 후 검증용이다.

### 채택한 항목

사용자가 T01~T21을 현재 내용대로 채택했고 JWT 사용도 확정했다. 따라서 T11~T13의 JWT 관련 설계를 적용한다. 아래 이유는 채택한 설계의 목적을 설명하며 새로운 요구사항을 추가하지 않는다.

| 번호 | 채택한 내용 | 이유 | 상태 |
| --- | --- | --- | --- |
| T01 | 기능별 user·todo 패키지와 auth·common 패키지 구성, Controller·Service·Repository 책임 분리 (1절) | 기능별 코드를 모으고 요청·업무·저장 책임을 구분 | 채택 |
| T02 | 별도 서비스 인터페이스와 범용 기반 클래스 없이 DTO로 요청·응답 분리 (1절) | 추상화를 줄이고 내부 데이터 노출 방지 | 채택 |
| T03 | users·todos의 컬럼·타입·제약을 2절 표대로 구성, Long ID 자동 생성 | 확정된 데이터와 사용자 식별을 DB에 매핑 | 채택 |
| T04 | Todo → User 단방향 다대일 관계, User 컬렉션 및 사용자 생성·삭제 전파 없음 (2절) | 소유자 참조에 필요한 관계만 유지 | 채택 |
| T05 | 실행 DB는 프로젝트 루트 기준 data/todo.db, JDBC URL은 jdbc:sqlite:./data/todo.db (3절) | 별도 서버 없이 데이터를 파일에 유지 | 채택 |
| T06 | 모든 연결의 트랜잭션 시작 전에 외래 키 검사 활성화 (3절) | 소유자 참조의 무결성을 DB에서도 보장 | 채택 |
| T07 | JSON 사용, null·공백만 있는 값 거부, 잘못된 JSON·타입·ID 형식은 400 (4절) | 입력 오류의 구체적인 판정과 응답을 일관되게 처리 | 채택 |
| T08 | username은 앞뒤 공백 제거 후 검증·저장·조회하며 대소문자는 구분, password는 입력값 그대로 처리, title은 자동 변환 없음, 별도 길이 제한은 현재 추가하지 않음 (4절) | 사용자명 주변 공백으로 인한 중복·로그인 혼동을 줄이고 비밀번호 원문은 유지 | 채택 |
| T09 | TODO 목록을 ID 오름차순으로 반환 (5절) | 목록 순서를 일정하게 유지 | 채택 |
| T10 | Spring Security PasswordEncoder와 솔트를 포함한 적응형 단방향 해시 사용, 비밀번호·해시 로그 제외 (6절) | 원문 비밀번호 저장·노출 방지 | 채택 |
| T11 | JWT 채택 시 HS256, sub·iat·exp 사용, 최소 32바이트 난수 키를 환경변수로 주입, 허용 알고리즘 고정 (6절) | 토큰 서명과 사용자·만료 정보 검증 | 채택 |
| T12 | JWT 채택 시 서명·만료·필수 클레임과 사용자 존재 검증, 세션·쿠키 인증 및 Refresh Token·토큰 저장 테이블 없음 (6절) | access token 인증에 필요한 처리만 구성 | 채택 |
| T13 | 세션·쿠키 인증을 사용하지 않는 전제에서 세션 생성과 CSRF 검사 비활성화 (6절) | Bearer 인증 구성에 맞게 보안 설정 적용 | 채택 |
| T14 | 인증을 먼저 수행하고, 생성 소유자는 인증 정보로 지정하며 조회·수정·삭제는 사용자 ID를 조회 조건에 포함 (5·6절) | 확정된 소유권 제한을 모든 TODO 처리에 적용 | 채택 |
| T15 | 가입·TODO 변경은 서비스 트랜잭션, 조회는 읽기 전용 처리 (7절) | 관련 데이터 처리를 하나의 작업 단위로 관리 | 채택 |
| T16 | 중복 사전 확인과 DB UNIQUE 제약을 함께 사용하고 username UNIQUE 위반만 409로 변환 (2·7절) | 동시 가입에서도 중복을 막고 다른 DB 오류와 구분 | 채택 |
| T17 | 인증 오류 처리기와 공통 예외 처리기로 같은 JSON 반환, 로그인 실패 원인 구분 없음, 내부 오류 비노출, 예상 밖 오류는 500 (5·7절) | 확정된 오류 형식을 처리 경로에 관계없이 유지 | 채택 |
| T18 | Spring Boot·MockMvc 통합 테스트, 실제 SQLite 사용, Repository 모킹 없음 (8절) | 인증부터 DB까지 실제 흐름 검증 | 채택 |
| T19 | 임시 파일 DB 분리, TODO→사용자 순서로 초기화, 동일 DB 병렬 테스트 없음, 연결 종료 후 파일 정리 (8절) | 테스트 간 간섭과 실행 데이터 변경 방지 | 채택 |
| T20 | 타인 접근·만료 토큰·중복 가입·입력 오류 등 8절 보완 검증 수행, 만료 토큰 또는 제어 가능한 시계 사용 | 확정된 동작 검증을 보완하고 실제 만료 대기 방지 | 채택 |
| T21 | bootRun으로 실행, 기본 포트 8080, JWT 채택 시 키 설정·생성 방법과 시작 오류 안내, 테스트 전용 키 사용 (9절) | 재현 가능한 로컬 실행과 테스트 안내 | 채택 |

T11~T13은 확정된 JWT 인증 구성으로 적용한다. 구체적인 선택은 아래 U01~U06과 같다.

### 확정한 세부 선택

U01~U06의 값은 사용자가 제안대로 확정했다.

| 번호 | 확정 내용 | 선택 이유 | 상태 |
| --- | --- | --- | --- |
| U01 | Amazon Corretto 17, Spring Boot 3.5.16, Gradle Wrapper 8.14.3, SQLite JDBC 3.54.1.0; Hibernate·JUnit5는 Spring Boot 관리 버전 | 현재 JDK 활용 및 호환되는 빌드 구성 | 확정 |
| U02 | `Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8()` | Spring Security의 제공 설정으로 비밀번호 해시 처리 | 확정 |
| U03 | JWT 사용; JJWT 0.13.0의 `jjwt-api`, `jjwt-impl`, `jjwt-jackson` | 라이브러리로 토큰 발급·검증 처리 | 확정 |
| U04 | Base64로 인코딩한 32바이트 난수 키를 `JWT_SECRET`으로 전달하고 디코딩해 HS256에 사용 | 서명 키를 코드와 분리하고 일관되게 해석 | 확정 |
| U05 | 사용자·TODO의 `Long` ID에 `GenerationType.IDENTITY` 적용 | DB 자동 ID 생성으로 별도 관리 구성 생략 | 확정 |
| U06 | HikariCP 연결 초기화 설정에 `PRAGMA foreign_keys=ON` 적용 | 새 SQLite 연결마다 외래 키 검사 활성화 | 확정 |
