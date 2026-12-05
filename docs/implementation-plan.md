# JWT TODO API 구현 계획

## 1. 계획 개요

- **구현 목표:** 확정된 13개 API를 기능별 테스트와 함께 구현하고 README의 실행 조건을 검증한다.
- **기준 문서:** [요구사항](requirements.md), [확정한 결정](requirement-decisions.md), [기술 설계](technical-design.md)
- **기술 스택:** 기술 설계의 [U01~U06](technical-design.md#확정한-세부-선택)을 따른다.
- **제외 범위:** 기준 문서에 없는 기능.
- **문서 상태:** Task 1~16 완료, Task 17~19 미완료. 세부 설계값은 기준 문서에서 확인한다.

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

- [x] 실행 환경, JWT 키 설정, 실행·테스트 명령을 README에 작성한다.
- [x] 기존 DB 파일을 삭제하지 않고 별도 임시 작업 디렉터리에서 새 DB 실행을 검증한다.
- [x] 기술 설계의 완료 확인 항목을 실제 결과와 대조한다.

#### 테스트

- README의 사전 준비부터 실행·테스트 명령까지 순서대로 따라 수동 SQL 없이 테이블이 생성되고 API 요청이 가능한지 확인한다.

#### 완료 조건

- README에 적힌 사전 준비와 명령만으로 새 DB에 테이블이 생성되고 API가 응답하며 전체 테스트가 통과한다.

#### 검증 명령

```shell
./gradlew test
./gradlew bootRun
```

### Task 14. TODO 제목 검색 구현과 테스트

#### 목적

인증된 사용자 본인의 TODO를 제목으로 검색한다.

#### 관련 요구사항·설계 문서

- [TODO 검색 API와 테스트 시나리오 5](requirements.md#3-api)
- [D08~D09 검색 규칙](requirement-decisions.md#확정한-사항)
- [검색 API와 T22](technical-design.md#59-get-todossearchkeyword)

#### 선행 Task

Task 8

#### 예상 변경 파일

- `src/main/java/.../todo/`의 Repository, Service, Controller
- `src/test/java/.../todo/`의 검색 통합 테스트

#### 구현 작업

- [x] 사용자 ID와 제목 부분 일치를 함께 조건으로 검색하고 ID 오름차순으로 반환한다.
- [x] 검색어 검증과 앞뒤 공백 처리를 D08에 맞게 적용한다.

#### 테스트

- JDBC·Hibernate를 거친 실제 SQLite 검색으로 본인 TODO만 반환되는지 확인한다.
- 한글 부분 일치, 대소문자 구분, `%`·`_`의 일반 문자 처리, 빈 결과, 검색어 오류와 인증 오류를 검증한다.

#### 완료 조건

- 테스트 시나리오 5와 D08~D09의 검색 규칙이 통합 테스트에서 확인되고 전체 테스트가 통과한다.

#### 검증 명령

```shell
./gradlew test
```

### Task 15. 현재 비밀번호 확인 구현과 테스트

#### 목적

회원정보 변경 화면 진입용 현재 비밀번호 확인 API를 구현한다.

#### 관련 요구사항·설계 문서

- [비밀번호 확인 API와 테스트 시나리오 6](requirements.md#3-api)
- [D14 현재 비밀번호 확인](requirement-decisions.md#확정한-사항)
- [비밀번호 확인 API](technical-design.md#510-post-usersmeverify-password)

#### 선행 Task

Task 6

#### 예상 변경 파일

- `src/main/java/.../user/`의 Service, Controller, 요청 DTO
- `src/test/java/.../user/`의 비밀번호 확인 통합 테스트

#### 구현 작업

- [x] 인증된 사용자의 현재 비밀번호를 해시와 비교한다.
- [x] 확인 결과를 이후 수정 요청의 권한으로 저장하거나 사용하지 않는다.

#### 테스트

- 비밀번호 일치 시 본문 없는 204, 불일치·입력 오류 시 400과 `message`, 토큰 없는 요청 시 401을 검증한다. 확인 결과만으로 새 인증 수단이 발급되지 않는지도 확인한다.

#### 완료 조건

- 비밀번호 확인 응답이 D14와 일치하며, 수정 요청에 사용할 별도 승인 상태나 인증 수단을 만들지 않는다.

#### 검증 명령

```shell
./gradlew test
```

### Task 16. 비밀번호 외 회원정보 수정 구현과 테스트

#### 목적

현재 비밀번호를 매 요청에서 확인하고 비밀번호를 제외한 회원정보를 부분 수정한다.

#### 관련 요구사항·설계 문서

- [회원정보 수정 API와 테스트 시나리오 6](requirements.md#3-api)
- [D10~D11 수정과 기존 토큰 규칙](requirement-decisions.md#확정한-사항)
- [회원정보 수정 API와 T23~T24](technical-design.md#511-put-usersme)

#### 선행 Task

Task 15

#### 예상 변경 파일

- `src/main/java/.../user/`의 Entity, Repository, Service, Controller, 요청 DTO
- `src/test/java/.../user/`의 회원정보 수정 통합 테스트

#### 구현 작업

- [x] `currentPassword`를 필수로 받아 요청마다 검증하고 변경 대상 필드의 생략과 명시적 `null`을 구분한다.
- [x] 사용자명 중복을 사전 확인하고 저장 시 DB `UNIQUE` 위반을 409로 처리한다.

#### 테스트

- 비밀번호 확인 → 회원정보 수정 → 내 정보 조회로 테스트 시나리오 6을 완성한다.
- 현재 유일한 변경 필드인 `username`을 생략해 변경 대상이 없는 요청과 명시적 `null`을 각각 400으로 검증한다. 자신의 현재 사용자명, 타인 사용자명 중복, 현재 비밀번호 오류, 기존 토큰 유효성과 거부된 수정 후 원본 유지도 검증한다.

#### 완료 조건

- D10~D11에 따른 200·400·409 응답, 수정 결과와 기존 토큰 유효성이 통합 테스트에서 확인된다.

#### 검증 명령

```shell
./gradlew test
```

### Task 17. 비밀번호 변경 구현과 테스트

#### 목적

현재 비밀번호와 새 비밀번호 확인값을 검증한 뒤 비밀번호를 변경한다.

#### 관련 요구사항·설계 문서

- [비밀번호 변경 API와 테스트 시나리오 7](requirements.md#3-api)
- [D11·D15 토큰과 비밀번호 변경 규칙](requirement-decisions.md#확정한-사항)
- [비밀번호 변경 API](technical-design.md#512-put-usersmepassword)

#### 선행 Task

Task 16

#### 예상 변경 파일

- `src/main/java/.../user/`의 Entity, Service, Controller, 요청 DTO
- `src/test/java/.../user/`의 비밀번호 변경 통합 테스트

#### 구현 작업

- [ ] 현재 비밀번호, 새 비밀번호와 확인값을 검증하고 새 비밀번호를 해시로 저장한다.
- [ ] 가입과 동일한 새 비밀번호 입력 규칙을 적용한다.

#### 테스트

- 비밀번호 변경 후 새 비밀번호 로그인과 기존 토큰의 원래 만료 시각까지의 유효성을 확인한다.
- 현재 비밀번호 오류, 새 비밀번호·확인값 불일치, 입력 오류 시 400과 저장된 해시의 원본 유지, 토큰 없는 요청 시 401을 검증한다.

#### 완료 조건

- 테스트 시나리오 7과 D11·D15의 성공·오류 응답 및 토큰 동작이 통합 테스트에서 확인된다.

#### 검증 명령

```shell
./gradlew test
```

### Task 18. 회원 탈퇴 구현과 테스트

#### 목적

인증된 사용자의 TODO와 계정을 하나의 트랜잭션에서 삭제한다.

#### 관련 요구사항·설계 문서

- [회원 탈퇴 API와 테스트 시나리오 8](requirements.md#3-api)
- [D12~D13 삭제와 탈퇴 후 인증](requirement-decisions.md#확정한-사항)
- [회원 탈퇴 API와 T25](technical-design.md#513-delete-usersme)

#### 선행 Task

Task 17

#### 예상 변경 파일

- `src/main/java/.../todo/TodoRepository.java`
- `src/main/java/.../user/`의 Service, Controller
- `src/test/java/.../user/`의 회원 탈퇴 통합 테스트

#### 구현 작업

- [ ] 인증된 사용자의 TODO를 먼저 삭제하고 계정을 삭제하며 실패하면 전체를 롤백한다.
- [ ] 성공 시 본문 없는 204를 반환한다.

#### 테스트

- 탈퇴 후 본인 TODO·계정 삭제와 타인 데이터 유지를 확인한다.
- 탈퇴 직후 기존 토큰의 401, 토큰 없는 요청의 401, 삭제 실패 시 전체 롤백을 검증한다.

#### 완료 조건

- 테스트 시나리오 8과 D12~D13의 삭제·인증 동작이 통합 테스트에서 확인된다.

#### 검증 명령

```shell
./gradlew test
```

### Task 19. README와 전체 테스트 확인

#### 목적

13개 API의 실행 안내를 완성하고 테스트 시나리오 1~8 및 새 DB 실행 조건을 확인한다.

#### 관련 요구사항·설계 문서

- [API·테스트 시나리오·실행 조건](requirements.md#3-api)
- [테스트 전략과 README 실행 안내](technical-design.md#8-테스트-전략)

#### 선행 Task

Task 14~18

#### 예상 변경 파일

- `README.md`
- 누락된 검증이 발견된 경우에만 관련 통합 테스트

#### 구현 작업

- [ ] 새 5개 API의 메서드·경로·인증 여부와 호출 예시를 README에 추가한다.
- [ ] 기존 API 안내와 새 DB 자동 테이블 생성 절차를 다시 확인한다.

#### 테스트

- 시나리오 1~8의 테스트 대응 관계와 전체 테스트 결과를 확인한다.
- README 명령으로 새 SQLite DB에서 수동 SQL 없이 테이블 생성과 API 응답을 검증한다.

#### 완료 조건

- 13개 API 안내와 시나리오 1~8이 확인되고, README 절차로 새 DB 실행 및 전체 테스트가 성공한다.

#### 검증 명령

```shell
./gradlew clean test
./gradlew bootRun
```
