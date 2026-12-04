# JWT TODO API 구현 계획

## 1. 계획 개요

- **구현 목표:** 확정된 8개 API를 기능별 테스트와 함께 구현하고 README의 실행 조건을 검증한다.
- **기준 문서:** [요구사항](requirements.md), [확정한 결정](requirement-decisions.md), [기술 설계](technical-design.md)
- **기술 스택:** 기술 설계의 [U01~U06](technical-design.md#확정한-세부-선택)을 따른다.
- **제외 범위:** 기준 문서에 없는 기능.
- **문서 상태:** Task 1 완료, 나머지 Task는 미착수. 세부 설계값은 기준 문서에서 확인한다.

## 2. 구현 순서

### Task 1. 프로젝트와 빌드 환경 구성

#### 목적

Gradle Wrapper로 빌드할 수 있는 Spring Boot 프로젝트를 만든다.

#### 관련 요구사항·설계 문서

- [기술 제약](requirements.md#2-기술-제약)
- [프로젝트 구조와 U01](technical-design.md#1-프로젝트-구조와-주요-컴포넌트)

#### 선행 Task

없음

#### 예상 변경 파일

- Gradle 설정 파일, `gradlew`, `gradlew.bat`, `gradle/wrapper/*`
- `src/main/java/.../TodoApplication.java`
- `src/main/resources/application.yml`

#### 구현 작업

- [x] 확정한 버전과 의존성, 애플리케이션 진입점, 기본 패키지를 구성한다.
- [x] Gradle Wrapper를 저장소에 포함한다.

#### 테스트

- Wrapper만으로 소스를 컴파일한다.

#### 완료 조건

- `./gradlew compileJava`가 성공한다.

#### 검증 명령

```shell
./gradlew compileJava
```

### Task 2. SQLite와 JPA 모델 구성

#### 목적

사용자와 TODO를 저장하고 시작 시 테이블을 자동 생성한다.

#### 관련 요구사항·설계 문서

- [SQLite 설정과 실행 조건](requirements.md#sqlite-설정)
- [데이터 모델·SQLite 설정](technical-design.md#2-데이터-모델)

#### 선행 Task

Task 1

#### 예상 변경 파일

- `src/main/resources/application.yml`
- `src/main/java/.../user/User.java`, `UserRepository.java`
- `src/main/java/.../todo/Todo.java`, `TodoRepository.java`
- DB 디렉터리 초기화 코드, `.gitignore`
- `src/test/java/.../`의 SQLite·JPA 통합 테스트와 테스트 전용 DB 설정

#### 구현 작업

- [x] 확정한 테이블 매핑과 SQLite 연결 설정을 적용한다.
- [x] DB 파일의 상위 디렉터리가 없으면 실행 시 생성한다.
- [x] 외래 키 검사가 연결마다 활성화되게 한다.
- [x] 임시 SQLite 파일에서 테이블 생성, JPA 저장·조회, ID·제약·외래 키 검사를 테스트한다.

#### 테스트

- 빈 DB에서 기동했을 때 테이블 생성, ID 생성, 제약 조건을 확인한다.

#### 완료 조건

- 수동 SQL 없이 두 테이블이 생성되고 JPA 저장·조회가 동작한다.

#### 검증 명령

```shell
./gradlew test
```

### Task 3. 회원가입 구현과 테스트

#### 목적

회원가입 API와 비밀번호 저장을 구현한다.

#### 관련 요구사항·설계 문서

- [사용자 API](requirements.md#사용자)
- [D01, D03, D06~D07](requirement-decisions.md#확정한-사항)
- [사용자 API 상세](technical-design.md#5-api-상세)

#### 선행 Task

Task 2

#### 예상 변경 파일

- `src/main/java/.../user/`의 Controller, Service, DTO
- `src/main/java/.../common/exception/`의 오류 처리
- 회원가입 통합 테스트

#### 구현 작업

- [x] 회원가입 API, 입력 처리, 비밀번호 저장을 구현한다.
- [x] 중복 가입과 잘못된 입력의 오류를 처리한다.

#### 테스트

- 정상 가입, 중복 가입, 잘못된 입력과 비밀번호 저장 방식을 검증한다.

#### 완료 조건

- 회원가입 API의 성공·오류 응답이 설계와 일치한다.

#### 검증 명령

```shell
./gradlew test
```

### Task 4. 로그인 구현과 테스트

#### 목적

로그인 성공 시 JWT를 발급한다.

#### 관련 요구사항·설계 문서

- [로그인·토큰 요구사항](requirements.md#사용자)
- [D04, D06~D07](requirement-decisions.md#확정한-사항)
- [인증과 로그인 API](technical-design.md#6-인증과-todo-소유권-검증)

#### 선행 Task

Task 3

#### 예상 변경 파일

- `src/main/java/.../user/`의 로그인 Controller, Service, DTO
- `src/main/java/.../auth/`의 JWT 발급 구성
- 로그인 통합 테스트

#### 구현 작업

- [x] 비밀번호를 검증하고 성공 시 JWT를 발급한다.
- [x] 로그인 실패 응답을 구현한다.

#### 테스트

- 가입 후 로그인으로 `access_token`을 받는지, 잘못된 자격 증명은 거부되는지 검증한다.

#### 완료 조건

- 로그인 성공·실패 응답이 설계와 일치한다.

#### 검증 명령

```shell
./gradlew test
```

### Task 5. Bearer 인증 구현과 401 테스트

#### 목적

보호된 요청의 JWT를 검증하고 인증 실패 시 401을 반환한다.

#### 관련 요구사항·설계 문서

- [Bearer 인증 요구사항](requirements.md#3-인증)
- [D04, D07](requirement-decisions.md#확정한-사항)
- [인증·오류 처리](technical-design.md#6-인증과-todo-소유권-검증)

#### 선행 Task

Task 4

#### 예상 변경 파일

- `src/main/java/.../auth/`의 JWT 검증과 요청 인증 구성
- 인증 오류 처리 및 테스트

#### 구현 작업

- [x] Bearer 토큰을 검증하고 인증된 사용자를 요청 처리에 전달한다.
- [x] 토큰 누락·오류·만료 시 401 응답을 구성한다.

#### 테스트

- 보호된 요청에서 토큰 누락·오류·만료가 각각 401인지 검증한다.

#### 완료 조건

- 인증된 사용자 정보가 요청에서 사용 가능하고 인증 실패는 401을 반환한다.

#### 검증 명령

```shell
./gradlew test
```

### Task 6. 내 정보 조회 구현과 테스트

#### 목적

인증된 사용자 자신의 정보를 조회한다.

#### 관련 요구사항·설계 문서

- [내 정보 조회 API](requirements.md#사용자)
- [D06~D07](requirement-decisions.md#확정한-사항)
- [사용자 API 상세](technical-design.md#5-api-상세)

#### 선행 Task

Task 5

#### 예상 변경 파일

- `src/main/java/.../user/`의 내 정보 조회 Controller, Service, DTO
- 내 정보 조회 통합 테스트

#### 구현 작업

- [x] 인증된 사용자에 대한 `/users/me` API를 만든다.

#### 테스트

- 회원가입→로그인→발급된 토큰으로 `/users/me` 조회를 검증한다.

#### 완료 조건

- `/users/me`가 토큰에 해당하는 사용자의 정보를 설계된 형식으로 반환한다.

#### 검증 명령

```shell
./gradlew test
```

### Task 7. TODO 생성 구현과 테스트

#### 목적

인증된 사용자의 TODO를 생성한다.

#### 관련 요구사항·설계 문서

- [TODO 생성 API](requirements.md#todo)
- [D02~D03, D06~D07](requirement-decisions.md#확정한-사항)
- [TODO API 상세](technical-design.md#5-api-상세)

#### 선행 Task

Task 6

#### 예상 변경 파일

- `src/main/java/.../todo/`의 Controller, Service, DTO
- TODO 생성 통합 테스트

#### 구현 작업

- [x] 인증된 사용자 소유로 TODO를 생성하고 입력 오류를 처리한다.

#### 테스트

- 생성 응답과 저장된 소유자, 잘못된 입력의 응답을 검증한다.

#### 완료 조건

- TODO 생성 응답과 저장 결과가 설계와 일치한다.

#### 검증 명령

```shell
./gradlew test
```

### Task 8. TODO 목록 조회 구현과 소유권 테스트

#### 목적

로그인한 사용자의 TODO 목록만 조회한다.

#### 관련 요구사항·설계 문서

- [TODO 목록 API와 본인 소유 조건](requirements.md#todo)
- [D05~D07](requirement-decisions.md#확정한-사항)
- [TODO 소유권 처리](technical-design.md#6-인증과-todo-소유권-검증)

#### 선행 Task

Task 7

#### 예상 변경 파일

- `src/main/java/.../todo/`의 목록 조회 Controller, Service, Repository
- TODO 목록 통합 테스트

#### 구현 작업

- [x] 소유자 기준 목록 조회 API를 만든다.

#### 테스트

- 사용자 두 명의 TODO를 만든 뒤 각 목록에 본인 TODO만 나오는지 검증한다.

#### 완료 조건

- 다른 사용자의 TODO가 목록에 나타나지 않고 응답 형식이 설계와 일치한다.

#### 검증 명령

```shell
./gradlew test
```

### Task 9. TODO 단건 조회 구현과 404·소유권 테스트

#### 목적

본인 소유 TODO 한 건만 조회한다.

#### 관련 요구사항·설계 문서

- [TODO 단건 조회 API와 본인 소유 조건](requirements.md#todo)
- [D05~D07](requirement-decisions.md#확정한-사항)
- [TODO 소유권 처리](technical-design.md#6-인증과-todo-소유권-검증)

#### 선행 Task

Task 8

#### 예상 변경 파일

- `src/main/java/.../todo/`의 단건 조회 Controller, Service, Repository
- TODO 단건 조회 통합 테스트

#### 구현 작업

- [x] 소유자와 ID를 함께 확인하는 단건 조회 API를 만든다.

#### 테스트

- 본인 TODO 조회 성공, 존재하지 않는 ID와 타인 TODO 조회의 404를 검증한다.

#### 완료 조건

- 본인 TODO만 조회할 수 있고 없는 ID와 타인 소유 ID는 404를 반환한다.

#### 검증 명령

```shell
./gradlew test
```

### Task 10. TODO 수정 구현과 소유권 테스트

#### 목적

본인 소유 TODO만 수정한다.

#### 관련 요구사항·설계 문서

- [TODO 수정 API와 본인 소유 조건](requirements.md#todo)
- [D02~D03, D05~D07](requirement-decisions.md#확정한-사항)
- [TODO API 상세](technical-design.md#5-api-상세)

#### 선행 Task

Task 9

#### 예상 변경 파일

- `src/main/java/.../todo/`의 수정 Controller, Service, DTO
- TODO 수정 통합 테스트

#### 구현 작업

- [x] 소유자 기준 수정 API와 입력 오류 처리를 만든다.

#### 테스트

- 본인 TODO 수정, 잘못된 입력, 없는 ID와 타인 소유 ID의 404 및 원본 유지를 검증한다.

#### 완료 조건

- 본인 TODO만 수정되고 거부된 수정 후 원본 데이터가 유지된다.

#### 검증 명령

```shell
./gradlew test
```

### Task 11. TODO 삭제 구현과 소유권 테스트

#### 목적

본인 소유 TODO만 삭제한다.

#### 관련 요구사항·설계 문서

- [TODO 삭제 API와 본인 소유 조건](requirements.md#todo)
- [D05~D07](requirement-decisions.md#확정한-사항)
- [TODO API 상세](technical-design.md#5-api-상세)

#### 선행 Task

Task 10

#### 예상 변경 파일

- `src/main/java/.../todo/`의 삭제 Controller, Service
- TODO 삭제 통합 테스트

#### 구현 작업

- [x] 소유자 기준 삭제 API를 만든다.

#### 테스트

- 본인 TODO 삭제 후 조회 결과, 없는 ID와 타인 소유 ID의 404 및 원본 유지를 검증한다.

#### 완료 조건

- 본인 TODO만 삭제되고 타인 소유 TODO는 유지된다.

#### 검증 명령

```shell
./gradlew test
```

### Task 12. 필수 시나리오와 전체 테스트 확인

#### 목적

기능별 테스트를 모아 필수 시나리오의 누락과 회귀를 확인한다.

#### 관련 요구사항·설계 문서

- [필수 테스트 4가지](requirements.md#4-테스트-시나리오)
- [테스트 전략](technical-design.md#8-테스트-전략)

#### 선행 Task

Task 1~11

#### 예상 변경 파일

- 누락이 발견된 경우 `src/test/java/.../`의 통합 테스트
- 필요한 경우 `src/test/resources/`의 테스트 설정

#### 구현 작업

- [x] 필수 시나리오 4가지가 기능별 테스트로 검증되는지 대조하고 누락분을 보완한다.
- [x] 테스트 DB와 실행 DB가 분리되고 테스트 간 데이터 의존성이 없는지 확인한다.

#### 테스트

- 전체 테스트를 실행하고 실패 원인을 수정한 뒤 재실행한다.

#### 완료 조건

- `./gradlew test`가 통과하고 실행 DB의 데이터가 테스트로 변경되지 않는다.

#### 검증 명령

```shell
./gradlew test
```

### Task 13. README와 새 DB 실행 검증

#### 목적

README에 적힌 명령만으로 앱을 실행하고 테이블을 자동 생성할 수 있게 한다.

#### 관련 요구사항·설계 문서

- [실행 조건](requirements.md#5-실행-조건)
- [README·완료 기준](technical-design.md#9-readme-실행-안내)

#### 선행 Task

Task 12

#### 예상 변경 파일

- `README.md`
- 검증 결과에 따라 필요한 실행 설정 파일

#### 구현 작업

- [ ] 실행 환경, JWT 키 설정, 실행·테스트 명령을 README에 작성한다.
- [ ] 기존 DB 파일을 삭제하지 않고 별도 임시 작업 디렉터리에서 새 DB 실행을 검증한다.
- [ ] 기술 설계의 완료 확인 항목을 실제 결과와 대조한다.

#### 테스트

- README의 사전 준비부터 실행·테스트 명령까지 순서대로 따라 수동 SQL 없이 테이블이 생성되고 API 요청이 가능한지 확인한다.

#### 완료 조건

- README에 적힌 사전 준비와 명령만으로 새 DB에 테이블이 생성되고 API가 응답하며 전체 테스트가 통과한다.

#### 검증 명령

```shell
./gradlew test
./gradlew bootRun
```
