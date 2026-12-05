# 사용한 프롬프트 기록

사용자가 기록을 요청할 때마다 아래에 항목을 추가합니다. 각 항목에는 P 번호, 제목, 관련 작업, 프롬프트 원문을 남깁니다. 날짜는 기록하지 않으며, 작업 단계 번호와 프롬프트 번호는 별도로 관리합니다.

## P001. 확정 요구사항 문서 정리

- 관련 작업: 확정 요구사항 정리 — [산출물](../docs/requirements.md)

### 프롬프트 원문

```text
다음 내용은 이 프로젝트의 확정된 요구사항이야.

- 기술조건
  - Springboot, Java 17이상, Gradle, JPA, SQLite3, JUnit5
    - README에 적힌 명령어만으로 테이블이 생성되어야 합니다. (SQL을 직접 실행해야 하는 방식은안 됩니다)
- **SQLite 설정**
  - `org.xerial:sqlite-jdbc`, `org.hibernate.orm:hibernate-community-dialects` 의존성 추가 → dialect `org.hibernate.community.dialect.SQLiteDialect`, `ddl-auto: update`
- 구현API(8개)
  - 사용자
    - Method|Path|설명|인증
    - POST|/users/signup|회원가입|-
    - POST|/users/login|로그인, access\_token 반환|-
    - GET|/users/me|내 정보 조회|필요
  - TODO - 로그인한 사용자 본인의 TODO만 다룹니다
    - Method|Path|설명|인증
    - POST|/todos|생성|필요
    - GET|/todos|내 목록 조회|필요
    - GET|/todos/{id}|단건 조회|필요
    - PUT|/todos/{id}|수정|필요
    - DELETE|/todos/{id}|삭제|필요
- 인증
  - 로그인에 성공하면 `{ "access_token": "..." }`를 반환합니다.
  - 인증이 필요한 요청은 `Authorization: Bearer <token>` 헤더를 사용합니다.
  - 토큰 만료 시간은 자유(예: 1시간)이며, Refresh Token은 구현하지 않아도 됩니다.
- 테스트
  - 아래 4가지 시나리오를 테스트 코드로 작성해 주세요. 단위 테스트든 통합 테스트든 방식은 자유이며, **커버리지 수치는 보지 않습니다.**
    1. 회원가입 → 로그인 → 발급받은 토큰으로 `/users/me` 조회 성공
    2. TODO 생성 → 목록 조회 → 수정 → 삭제
    3. 토큰 없이 요청하면 401
    4. 존재하지 않는 TODO ID로 요청하면 404
  - 아래 명령어로 실행되어야 합니다.
    - `./gradlew test` 또는 `./mvnw test`

이 내용을 변경하거나 기능을 추가하지 말고
docs/requirements.md로 정리해줘.

명시된 요구사항, 기술 제약, API, 테스트 시나리오,
실행 조건을 구분해서 작성해줘.

아직 설계하거나 코드를 작성하지 마.

```

## P002. 최소 구현을 위한 결정 문서 작성

- 관련 작업: [01. 최소 구현을 위한 결정 사항 정리](../docs/work-log.md#01-최소-구현을-위한-결정-사항-정리)

### 프롬프트 원문

```text
docs/requirements.md를 읽고 docs/requirement-decisions.md를 작성해줘.

requirements.md가 과제 요구사항의 전부이며,
명시되지 않은 사항은 내가 정할 수 있어.
간단한 과제이므로 요구사항을 충족하는 최소 범위로 구현하려고 해.

다음 기준으로 작성해줘.

- 구현에 반드시 필요한데 명시되지 않은 결정 사항만 정리해줘.
- 각 항목에 결정할 내용, 최소 구현 제안, 상태를 표로 작성해줘.
- 제안은 확정하지 말고 상태를 '미정'으로 표시해줘.
- 기존 요구사항을 반복하거나 선택 기능을 추가하지 마.
- 테이블·컬럼 정의 등 기술 설계와 구현 세부 사항은 나중으로 미뤄줘.

```

## P003. 요구사항 관련 결정 확정

- 관련 작업: [02. 요구사항 관련 결정 확정](../docs/work-log.md#02-요구사항-관련-결정-확정)

### 프롬프트 원문

```text
requirement-decisions.md를 확인했어.

모든 제안을 확정해줘

결정 문서에 반영하고, 작업 기록과 프롬프트를 기록해줘
```

## P004. 상세 기술 설계 예시 요청

- 관련 작업: [03. 기술 설계 예시 검토 준비](../docs/work-log.md#03-기술-설계-예시-검토-준비)

### 프롬프트 원문

```text
docs/requirements.md와 docs/requirement-decisions.md를 읽고,\
구현에 참고할 수 있을 정도로 상세한\
docs/technical-design.md 예시를 보여줘.

이번 프로젝트는 간단한 백엔드 API 과제야.\
확정된 요구사항과 결정을 유지하고,\
기능 추가나 과도한 설계는 하지 마.

다음 내용을 포함해줘.

1. 프로젝트 구조와 주요 컴포넌트
   - 패키지 구성
   - 각 컴포넌트의 역할과 책임
2. 데이터 모델
   - 사용자·TODO 테이블의 컬럼과 타입
   - PK·FK, 필수값·중복 제약, 테이블 관계
3. SQLite 설정
   - 의존성, 연결 설정, dialect, ddl-auto
   - 테이블 자동 생성과 외래 키 적용 방식
4. 공통 API 규칙
   - 입력 검증, 인증 헤더, 오류 응답 형식
5. 8개 API 상세
   - 인증 여부와 주요 처리 흐름
   - 요청·응답 JSON 예시와 상태 코드
   - 오류 상황
6. 인증과 TODO 소유권 검증
   - 비밀번호 저장·검증 방식
   - JWT를 사용할 경우의 발급·검증·만료 흐름
   - 본인 TODO만 조회·수정·삭제하는 방식
7. 트랜잭션과 예외 처리
   - 트랜잭션 적용 범위
   - 예외별 HTTP 상태 코드 매핑
   - 인증 오류와 일반 오류의 일관된 응답 처리
8. 테스트 전략
   - 필수 테스트 시나리오와 검증 항목
   - 테스트 DB 구성과 데이터 격리
9. README 실행 안내
   - 실행에 필요한 환경과 설정
   - 애플리케이션 실행 및 테스트 방법
   - 수동 SQL 없이 테이블이 생성되는 과정
10. 구현 완료 확인 항목
    - 요구사항과 확정된 결정의 충족 여부를 확인할 기준

기존에 확정된 내용과 이번에 새로 제안하는 기술 선택을\
명확히 구분해줘. JWT를 포함한 새로운 기술 선택을\
임의로 확정하지 마.

문서 예시는 하나의 Markdown 코드 블록으로 보여줘.
```

## P005. DB 경로와 사용자명 처리 제안 수정

- 관련 작업: [04. DB 경로와 사용자명 처리 제안 수정](../docs/work-log.md#04-db-경로와-사용자명-처리-제안-수정)

### 프롬프트 원문

```text
technical-design.md의 제안을 다음과 같이 수정해줘.

- T05: DB 파일을 프로젝트 루트 대신 data/todo.db에 저장하고 싶어.
- T08: 사용자명은 앞뒤 공백을 제거하고 싶어.
  비밀번호는 입력값 그대로 처리해줘.

기존 확정 요구사항과 충돌하는 변경은 먼저 알려줘.
수정한 제안은 아직 확정하지 마.
```

## P006. 기술 설계 채택과 세부 선택 제안

- 관련 작업: [05. 기술 설계 채택과 세부 선택 제안](../docs/work-log.md#05-기술-설계-채택과-세부-선택-제안)

### 프롬프트 원문

```text
technical-design.md의 T01~T21을 현재 내용대로 채택하고
문서에 확정 상태를 반영해줘.

- U01: Amazon Corretto 17을 반영해서 나머지 실행환경과 의존성 버전을 제안해줘.
U02~U06은 간단한 과제에 적합한 구체적인 값과
선택 이유를 제안해줘.

아직 구현은 시작하지 말고, 제안하고 위 내용을 기록해줘
```

## P007. U01~U06과 JWT 사용 확정

- 관련 작업: [06. U01~U06과 JWT 사용 확정](../docs/work-log.md#06-u01u06과-jwt-사용-확정)

### 프롬프트 원문

```text
[technical-design.md](docs/technical-design.md) 의 U01\~U06을 직전에 제안한 값과 이유대로 확정해줘.

- U01: Amazon Corretto 17, Spring Boot 3.5.16,
  Gradle Wrapper 8.14.3, SQLite JDBC 3.54.1.0.
  Hibernate와 JUnit5는 Spring Boot 관리 버전 사용
- U02: Pbkdf2PasswordEncoder.defaultsForSpringSecurity\_v5\_8()
- U03: JWT 사용, JJWT 0.13.0
  (jjwt-api, jjwt-impl, jjwt-jackson)
- U04: Base64로 인코딩한 32바이트 난수 키를
  JWT\_SECRET 환경변수로 전달하고 HS256에 사용
- U05: Long ID와 GenerationType.IDENTITY
- U06: HikariCP 연결 초기화 설정으로
  PRAGMA foreign\_keys=ON 적용

JWT 사용도 이 요청으로 확정해줘.
문서 본문과 U01\~U06의 상태를 일치시켜줘.
기존 요구사항과 T01\~T21의 내용을 유지하고,
아직 구현은 시작하지 마.

이번 확정 내용은 작업 기록과 프롬프트 기록에 남겨줘.
```

## P008. Task별 구현 계획 작성

- 관련 작업: [07. Task별 구현 계획 작성](../docs/work-log.md#07-task별-구현-계획-작성)

### 프롬프트 원문

```text
[requirements.md](docs/requirements.md) , [requirement-decisions.md](docs/requirement-decisions.md) , [technical-design.md](docs/technical-design.md) 문서를 기준으로
docs/implementation-plan.md를 작성해줘.

이 문서는 기술 설계 내용을 다시 설명하는 문서가 아니라, 구현을 진행하고 완료 여부를 확인하기 위한 작업 계획이야.
테이블 컬럼, API JSON, 인증 설정값 등은 반복하지 말고 관련 기준 문서를 참조해줘.

문서는 다음 형식으로 작성해줘.

# JWT TODO API 구현 계획

## 1. 계획 개요
- 구현 목표
- 기준 문서
- 기술 스택
- 제외 범위

## 2. 구현 순서

각 Task에는 다음 항목을 포함해줘.
- 목적
- 관련 요구사항·설계 문서
- 선행 Task
- 예상 변경 파일
- 구현 작업 체크리스트
- 테스트 - 완료 조건
- 검증 명령

Task는 프로젝트 구성,
SQLite·데이터 모델, 사용자 API·인증, TODO API·소유권,
통합 테스트, README·새 DB 실행 검증 순서로 나눠줘.

확정 문서에 없는 요구사항 번호를 만들지 마.
필수가 아닌 기술 선택은 요구사항으로 표현하지 마.
아직 실제 구현은 시작하지 말고 제안해줘.
```

## P009. 구현 계획 검토

- 구분: 대화 내용을 바탕으로 재구성한 프롬프트
- 관련 작업: [08. 구현 계획 검토 및 보완](../docs/work-log.md#08-구현-계획-검토-및-보완)

### 프롬프트

```text
docs/implementation-plan.md를 다음 관점에서 검토해줘.

- Task의 크기와 작업 내용이 명확한가?
- 의존 순서가 올바른가?
- 요구사항의 누락이나 범위 밖 기능이 있는가?
- 테스트가 해당 기능 구현과 함께 배치되어 있는가?
- 완료 조건을 객관적으로 검증할 수 있는가?
- SQLite 자동 테이블 생성, TODO 소유권, README만을 이용한 실행이 검증되는가?

먼저 발견한 문제를 보여주고, 실제 문제가 있는 부분만 문서에 반영해줘.
아직 구현은 시작하지 마.
```

## P010. Task 3·4 크기 재검토

- 구분: 대화 내용을 바탕으로 재구성한 프롬프트
- 관련 작업: [09. 사용자·TODO Task 크기 조정](../docs/work-log.md#09-사용자todo-task-크기-조정)

### 프롬프트

```text
docs/implementation-plan.md의 Task 3과 Task 4가 한 번에 구현하고 검증하기에 너무 크지 않은지 검토해줘.

각 Task에 묶인 기능과 테스트를 확인하고, 크다면 완료 여부를 독립적으로 판단할 수 있는 단위로 나눠줘. 변경에 따라 후속 Task의 번호와 선행 관계도 맞춰줘.

아직 구현은 시작하지 마.
```

## P011. 기능별 구현·테스트 Task 재구성

- 구분: 대화 내용을 바탕으로 재구성한 프롬프트
- 관련 작업: [10. 기능별 구현·테스트 Task로 재구성](../docs/work-log.md#10-기능별-구현테스트-task로-재구성)

### 프롬프트

```text
docs/implementation-plan.md를 기능 하나와 그 기능의 테스트가 하나의 Task를 이루도록 다시 나눠줘.

예를 들어 회원가입 구현+회원가입 테스트, 로그인 구현+로그인 테스트, Bearer 인증 구현+401 테스트, TODO 단건 조회 구현+404·소유권 테스트처럼 구성해줘. TODO의 생성·목록·단건 조회·수정·삭제도 각각 독립된 Task로 나눠줘.

각 Task의 목적, 선행 Task, 구현 작업, 테스트, 완료 조건이 서로 맞도록 수정하고, 마지막에 필수 시나리오 전체 확인과 README·새 DB 실행 검증을 배치해줘. 확정된 요구사항과 기술 설계의 범위는 유지하고 아직 구현은 시작하지 마.
```

## P012. Task 1 구현과 검증

- 관련 작업: [11. Task 1 프로젝트와 빌드 환경 구성](../docs/work-log.md#11-task-1-프로젝트와-빌드-환경-구성)

### 프롬프트 원문

```text
docs/implementation-plan.md의 Task 1만 구현해줘.

완료 조건에 따라 검증하고,
검증 결과를 보고한 뒤 멈춰줘.
다음 Task는 아직 시작하지 마.

각 기록도 남겨줘
```

## P013. Git Workflow와 제외 파일 초안

- 관련 작업: [12. Git Workflow와 제외 파일 초안](../docs/work-log.md#12-git-workflow와-제외-파일-초안)

### 프롬프트 원문

```text
JWT TODO API 프로젝트에서 처음부터 사용할
docs/git-workflow.md와 .gitignore 초안을 작성해줘.

docs/requirements.md, docs/technical-design.md,
docs/implementation-plan.md를 참고하되,
현재 구현 진행 상태나 특정 Task의 완료 여부는 언급하지 마.

다음 내용을 포함해줘.

1. main과 작업 브랜치의 역할 및 이름 규칙
2. 논리적인 변경 목적에 따른 브랜치 작업 범위
3. AI가 수정한 변경에 대한 개발자의 검토 절차
4. 커밋 단위와 Conventional Commits 메시지 형식
5. 커밋 전 변경 파일·테스트·민감 정보 확인
6. 병합 방식과 병합 후 검증
7. Git에 포함하지 않을 파일

간단한 과제에 맞게 중복되거나 과도한 규칙은 제외해줘.
Task마다 브랜치를 하나씩 만들도록 정하지 마.
원격 저장소나 Pull Request 사용을 전제로 하지 마.

문서 초안 전체를 하나의 Markdown 코드 블록으로 보여줘.
아직 파일을 생성하거나 수정하지 말고,
Git 초기화·브랜치 생성·커밋도 하지 마.
```

## P014. Git Workflow와 제외 파일 확정·첫 커밋

- 관련 작업: [13. Git Workflow와 제외 파일 첫 커밋](../docs/work-log.md#13-git-workflow와-제외-파일-첫-커밋)

### 프롬프트 원문

```text
앞서 확인한 Git Workflow와 .gitignore 초안을
docs/git-workflow\.md와 .gitignore에 확정해줘.

그리고 두 파일을 첫 커밋으로 진행해줘.
```

## P015. Task 1 작업과 문서 일괄 커밋

- 관련 작업: [14. Task 1 작업 커밋](../docs/work-log.md#14-task-1-작업-커밋)

### 프롬프트 원문

```text
docs/git-workflow.md를 기준으로 현재 build/project-setup 브랜치의
Task 1 작업을 커밋해줘.

빌드 설정, Gradle Wrapper, 애플리케이션 진입점뿐 아니라
이번 작업까지 작성된 요구사항·설계·구현 계획 문서와
work-log.md, used_prompts.md도 같은 커밋에 포함해줘.

커밋 전에 변경 파일과 스테이징 범위를 확인하고,
Corretto 17에서 ./gradlew compileJava test를 실행해줘.
민감 정보와 Git 제외 파일이 포함되지 않았는지도 확인해줘.

Conventional Commits 형식의 한글 메시지로 커밋하고,
커밋 해시, 포함 파일, 검증 결과를 보고해줘.
```

## P016. 프로젝트 초기 변경의 main 반영

- 관련 작업: [15. main 반영 준비와 검증](../docs/work-log.md#15-main-반영-준비와-검증)

### 프롬프트 원문

```text
docs/git-workflow.md에 따라 현재 build/project-setup의 변경과
테스트 결과를 확인하고 main에 반영해줘.
```

## P017. Task 2 구현과 검증

- 관련 작업: [16. Task 2 SQLite와 JPA 모델 구성](../docs/work-log.md#16-task-2-sqlite와-jpa-모델-구성)

### 프롬프트 원문

```text
main에서 Task 2용 작업 브랜치를 만들고
docs/implementation-plan.md의 Task 2만 구현해줘.

빈 SQLite DB에서 테이블 자동 생성, JPA 저장·조회,
ID·제약 조건·외래 키 적용을 테스트해줘.
완료 조건에 따라 ./gradlew test로 검증하고 결과를 보고해줘.

Task 3은 시작하지 마.
Git 관련 작업은 별도의 작업지시 할때까지 보류해.
```

## P018. Task 2 변경 커밋과 main 병합

- 관련 작업: [17. Task 2 변경 커밋과 main 병합](../docs/work-log.md#17-task-2-변경-커밋과-main-병합)

### 프롬프트 원문

```text
docs/git-workflow.md에 따라 feature/sqlite-jpa-model 브랜치의
Task 2 변경 사항을 검토하고 커밋한 뒤 main에 병합하고 기록해줘
```

## P019. Task 3 단계별 구현·테스트와 main 반영

- 관련 작업: [18. Task 3 회원가입 구현·테스트와 main 반영](../docs/work-log.md#18-task-3-회원가입-구현테스트와-main-반영)

### 프롬프트 원문

```text
main에서 Task 3용 작업 브랜치를 만들고
docs/implementation-plan.md의 Task 3을 구현해줘.

회원가입 구현은 보안·오류 처리 기반, 입력 검증·저장,
HTTP 엔드포인트처럼 의미 있는 단계로 나눠 커밋해줘.
구현 코드와 테스트 코드는 반드시 별도 커밋으로 분리하고,
구현 계획의 완료 표시도 별도 문서 커밋으로 남겨줘.

정상 가입, 중복 사용자명, 잘못된 입력,
비밀번호 해시 저장을 테스트해줘.
./gradlew test를 실행하고 커밋별 변경 내용과 결과를 보고해줘.

테스트가 완료 되면 작업·프롬프트 기록을 남기고 커밋과 main에 병합해줘.
```

## P020. Task 4 로그인 구현·테스트와 main 반영

- 관련 작업: [19. Task 4 로그인 구현·테스트와 main 반영](../docs/work-log.md#19-task-4-로그인-구현테스트와-main-반영)

### 프롬프트 원문

```text
main에서 Task 4용 작업 브랜치를 만들고,
docs/implementation-plan.md의 Task 4만 구현해줘.

docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md의 확정 내용을 따라
비밀번호 검증, JWT 발급, 로그인 실패 응답을 구현해줘.

구현 코드는 의미 있는 단계별로 커밋하고,
테스트 코드와 구현 계획의 완료 표시도 각각 별도 커밋으로 분리해줘.
가입 후 로그인하면 access_token을 받는지,
잘못된 자격 증명은 거부되는지 테스트해줘.

./gradlew test로 검증하고 커밋별 변경 내용과 결과를 보고해줘.

테스트가 완료 되면 작업·프롬프트 기록을 남기고 커밋과 main에 병합해줘.
```

## P021. Task 5 단계별 작업 계획 요청

- 관련 작업: [20. Task 5 Bearer 인증 작업 계획 검토](../docs/work-log.md#20-task-5-bearer-인증-작업-계획-검토)

### 프롬프트 원문

```text
docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md, docs/implementation-plan.md를 읽고
Task 5: Bearer 인증 구현과 401 테스트의 단계별 작업 계획을 제안해줘.

각 단계마다 다음을 구분해서 설명해줘.

- 무엇을 구현하거나 검증하는지
- 왜 이 순서와 방식이 필요한지
- 예상 변경 파일
- 개발자가 확인할 내용
- 단계의 완료 조건
- 적절한 커밋 단위

JWT 검증, Bearer 요청 인증, 인증 실패 응답,
유효한 토큰과 누락·잘못된·만료된 토큰 테스트를 포함해줘.
아직 구현하지 않은 /users/me 없이 인증 사용자 정보 전달을
어떻게 검증할지도 설명해줘.

확정된 설계와 새로 제안하는 구현 방법은 구분해줘.

이번에는 계획과 이유만 설명해줘.
```

## P022. Task 5 JWT 검증기 구현 요청

- 관련 작업: [21. Task 5 JWT 검증기 구현](../docs/work-log.md#21-task-5-jwt-검증기-구현)

### 프롬프트 원문

```text
main의 Git 상태를 확인하고 Task 5용 작업 브랜치를 만들어줘.

docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md, docs/implementation-plan.md의
확정 내용을 따라 JWT 검증기만 구현해줘.

발급 때 사용한 키로 서명을 검증하고 HS256만 허용해줘.
sub·iat·exp 클레임, 만료 여부, sub에 해당하는 사용자 존재 여부를 확인해줘.

이번 단계에서는 Bearer 인증 필터, 401 HTTP 응답,
테스트 코드, 구현 계획 문서는 수정하지 마.
변경 파일과 컴파일 결과를 보고하고 커밋하지 말고 멈춰줘.
```

## P023. Task 5 JWT 검증기 테스트 요청

- 관련 작업: [22. Task 5 JWT 검증기 테스트](../docs/work-log.md#22-task-5-jwt-검증기-테스트)

### 프롬프트 원문

```text
검토한 JWT 검증기 구현은 유지하고,
JWT 검증기 테스트 코드를 작성해줘.

유효한 토큰의 사용자 ID 반환과 잘못된 서명·알고리즘,
만료, 필수 클레임 누락, 잘못된 사용자 ID,
존재하지 않는 사용자에 대한 검증 실패를 확인해줘.

결과와 변경 파일을 보고해줘.
구현과 테스트 모두 아직 커밋하지 말고 멈춰줘.
```

## P024. Task 5 JWT 검증기 커밋과 Bearer 요청 인증 요청

- 관련 작업: [23. Task 5 JWT 검증기 커밋과 Bearer 요청 인증 요청](../docs/work-log.md#23-task-5-jwt-검증기-커밋과-bearer-요청-인증-요청)

### 프롬프트 원문

```text
검토를 마친 Task 5의 JWT 검증기 구현과 테스트를
docs/git-workflow.md에 따라 각각 별도 커밋으로 남겨줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew test가 통과하는지 검증해줘.

그다음 Task 5의 Bearer 요청 인증과 관련 테스트만 구현해줘.
Authorization: Bearer <token> 헤더에서 토큰을 추출·검증하고,
확인된 사용자 ID를 후속 요청 처리에 전달해줘.
토큰 없이도 회원가입과 로그인을 호출할 수 있게 유지해줘.

테스트 코드에서만 등록한 보호 경로로 유효한 토큰의
사용자 ID 전달을 검증해줘. 이 경로는 실제 API에 추가하지 마.
구현과 테스트 결과, 변경 파일을 보고하고
이번에 새로 작성한 코드는 커밋하지 말고 멈춰줘.
```

## P025. Task 5 Bearer 인증 커밋과 인증 실패 응답 요청

- 관련 작업: [24. Task 5 Bearer 인증 커밋과 인증 실패 응답 구현](../docs/work-log.md#24-task-5-bearer-인증-커밋과-인증-실패-응답-구현)

### 프롬프트 원문

```text
검토를 마친 Task 5의 Bearer 요청 인증 구현과 테스트를
docs/git-workflow.md에 따라 각각 별도 커밋으로 남겨줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew test가 통과하는지 검증해줘.

그다음 Task 5의 인증 실패 응답과 관련 테스트를 구현해줘.
보호 경로에 토큰이 없거나, Bearer 헤더 형식이 잘못됐거나,
토큰이 잘못되었거나 만료된 경우
HTTP 401과 message 필드가 있는 JSON을 반환해줘.
테스트 전용 보호 경로에서 각 경우의 응답을 검증하고,
회원가입·로그인은 토큰 없이 호출할 수 있는지도 확인해줘.

새로 작성한 구현과 테스트의 결과 및 변경 파일을 보고하고,
새 변경은 커밋하지 말고 멈춰줘.
```

## P026. Task 5 인증 실패 응답 커밋과 완료 확인 요청

- 관련 작업: [25. Task 5 인증 실패 응답 커밋과 완료 확인](../docs/work-log.md#25-task-5-인증-실패-응답-커밋과-완료-확인)

### 프롬프트 원문

```text
검토를 마친 Task 5의 인증 실패 응답 구현과 테스트를
docs/git-workflow.md에 따라 각각 별도 커밋으로 남겨줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew test가 통과하는지 검증해줘.

그다음 docs/implementation-plan.md의 Task 5 완료 조건을
구현과 테스트 결과에 대조해줘.
인증된 사용자 ID 전달과 토큰 누락·형식 오류·잘못된 토큰·
만료된 토큰의 401 JSON 응답이 모두 확인되면
Task 5의 완료 표시만 갱신해줘.

계획 문서의 변경 내용과 검증 결과를 보고하고,
계획 문서 변경은 커밋하지 말고 멈춰줘.
```

## P027. Task 5 병합과 Task 6 계획 요청

- 관련 작업: [26. Task 5 main 반영과 Task 6 단계별 계획](../docs/work-log.md#26-task-5-main-반영과-task-6-단계별-계획)

### 프롬프트 원문

```text
docs/git-workflow.md에 따라 feature/bearer-auth 브랜치의
미커밋된 문서 변경을 커밋으로 남기고 Task 5 변경과 테스트 결과를 최종 확인해줘.

./gradlew test가 통과하면 feature/bearer-auth를 main에 병합하고,
main에서 다시 ./gradlew test를 실행해줘.
커밋·병합 결과를 보고해줘.

그리고 나서 main의 Git 상태를 확인하고 Task 6용 작업 브랜치를 만들어줘.

docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md, docs/implementation-plan.md를 읽고
Task 6: 내 정보 조회 구현과 테스트의 단계별 작업 계획을 제안해줘.

각 단계마다 구현·검증할 내용, 필요한 이유,
예상 변경 파일, 개발자가 확인할 내용, 완료 조건,
적절한 커밋 단위를 구분해줘.

회원가입 → 로그인 → 발급된 access_token으로
/users/me 조회를 검증하는 흐름을 포함해줘.
이번에는 계획만 제안하고 구현은 시작하지 마.
```

## P028. Task 6 사용자 조회 로직 구현 요청

- 관련 작업: [27. Task 6 사용자 조회 로직 구현](../docs/work-log.md#27-task-6-사용자-조회-로직-구현)

### 프롬프트 원문

```text
docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md와 work-log.md의
Task 6 단계별 작업 계획을 기준으로
1단계인 사용자 조회 로직을 구현해줘.

인증된 사용자 ID로 사용자를 조회하고,
기존 UserResponse의 id와 username만 반환해줘.
요청에서 사용자 ID를 입력받지 마.

변경 파일과 컴파일 결과를 보고하고
커밋하지 말고 멈춰줘.
```

## P029. Task 6 사용자 조회 커밋과 내 정보 엔드포인트 요청

- 관련 작업: [28. Task 6 사용자 조회 커밋과 내 정보 엔드포인트 구현](../docs/work-log.md#28-task-6-사용자-조회-커밋과-내-정보-엔드포인트-구현)

### 프롬프트 원문

```text
검토를 마친 Task 6의 1단계 사용자 조회 로직을
docs/git-workflow.md에 따라 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew compileJava가 통과하는지 검증해줘.

그다음 Task 6의 2단계만 구현해줘.
기존 UserController에 GET /users/me를 추가하고,
Bearer 인증으로 확인된 사용자 ID를
1단계 조회 로직에 전달해줘.
기존 UserResponse를 반환하고 요청에서 사용자 ID를 받지 마.

변경 파일과 컴파일 결과를 보고해줘.
2단계 변경은 커밋하지 말고 멈춰줘.
```

## P030. Task 6 엔드포인트 커밋과 통합 테스트 요청

- 관련 작업: [29. Task 6 내 정보 엔드포인트 커밋과 통합 테스트](../docs/work-log.md#29-task-6-내-정보-엔드포인트-커밋과-통합-테스트)

### 프롬프트 원문

```text
검토를 마친 Task 6의 2단계 GET /users/me 구현을
docs/git-workflow.md에 따라 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew compileJava가 통과하는지 검증해줘.

그다음 Task 6의 3단계 통합 테스트를 작성해줘.
회원가입 → 로그인 → 발급된 access_token으로
GET /users/me를 호출해 가입한 사용자의 id와 username이
200 응답으로 반환되는지 확인해줘.
응답에 비밀번호와 비밀번호 해시가 없는지,
토큰 없이 호출하면 401과 message JSON이 반환되는지도 확인해줘.

./gradlew test를 실행하고 변경 파일과 결과를 보고해줘.
새 테스트와 이번 단계의 변경은 커밋하지 말고 멈춰줘.
```

## P031. Task 6 잘못된 토큰의 내 정보 조회 테스트 요청

- 관련 작업: [30. Task 6 잘못된 토큰의 내 정보 조회 테스트](../docs/work-log.md#30-task-6-잘못된-토큰의-내-정보-조회-테스트)

### 프롬프트 원문

```text
현재 feature/user-me 브랜치의 UserMeIntegrationTest에
잘못된 Bearer 토큰으로 GET /users/me를 호출하는
통합 테스트를 추가해줘.

응답이 HTTP 401이고 message 필드가 있는 JSON인지 확인해줘.
기존 테스트와 구현 코드는 변경하지 마.

./gradlew test를 실행하고 결과와 변경 파일을 보고해줘.
커밋하지 말고 멈춰줘.
```

## P032. Task 6 완료·main 병합 요청

- 관련 작업: [31. Task 6 완료와 main 병합](../docs/work-log.md#31-task-6-완료와-main-병합)

### 프롬프트 원문

```text
검토를 마친 Task 6의 UserMeIntegrationTest와
미커밋된 문서 변경을 docs/git-workflow.md에 따라 커밋해줘.

그다음 docs/implementation-plan.md의 Task 6 완료 조건을
구현과 테스트 결과에 대조해줘.
조건이 충족되면 Task 6의 완료 표시를 갱신해고 커밋해줘

그다음 feature/user-me를 main에 병합하고,
main에서 다시 ./gradlew test를 실행해줘.
```

## P033. Task 7 TODO 생성 계획 요청

- 관련 작업: [32. Task 7 TODO 생성 단계별 계획](../docs/work-log.md#32-task-7-todo-생성-단계별-계획)

### 프롬프트 원문

```text
main의 Git 상태를 확인하고 Task 7용 작업 브랜치를 만들어줘.

docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md, docs/implementation-plan.md를 읽고
Task 7: TODO 생성 구현과 테스트의 단계별 작업 계획을 제안해줘.

각 단계마다 구현·검증할 내용, 필요한 이유,
예상 변경 파일, 개발자가 확인할 내용, 완료 조건,
적절한 커밋 단위를 구분해줘.

인증된 사용자가 TODO를 생성할 때 본인이 소유자가 되는지,
제목 입력 오류와 토큰 없는 요청을 어떻게 검증할지도 포함해줘.
이번에는 계획만 제안하고 구현은 시작하지 마.
```

## P034. Task 7 TODO 생성 계획 3단계 제안 요청

- 관련 작업: [33. Task 7 TODO 생성 계획 3단계로 재구성](../docs/work-log.md#33-task-7-todo-생성-계획-3단계로-재구성)

### 프롬프트 원문

```text
Task 7: TODO 생성 작업 계획을 다음 3단계로 다시 제안해줘.

1단계: 요청·응답 DTO, 저장 로직, POST /todos 컨트롤러 구현
2단계: TODO 생성 통합 테스트와 ./gradlew test 검증
3단계: 완료 조건 확인 및 구현 계획의 Task 7 완료 표시

각 단계별로 구현·검증 내용, 필요한 이유, 예상 변경 파일,
개발자가 확인할 내용, 완료 조건, 적절한 커밋 단위를 설명해줘.

확정된 요구사항과 설계는 유지해줘.
이번에는 계획만 제안하고 구현·커밋은 하지 마.
```

## P035. Task 7 생성 구현 커밋과 통합 테스트 요청

- 관련 작업: [34. Task 7 생성 구현 커밋과 통합 테스트 작성](../docs/work-log.md#34-task-7-생성-구현-커밋과-통합-테스트-작성)

### 프롬프트 원문

```text
Task 7의 1단계 TODO 생성 구현을 검토했어.
docs/git-workflow.md에 따라 구현 파일만 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew compileJava가 통과하는지 검증해줘.

그다음 2단계 TODO 생성 통합 테스트를 작성해줘.
회원가입·로그인 후 발급된 토큰으로 TODO를 생성해
201 응답의 id·title과 DB에 저장된 소유자를 확인해줘.
두 사용자를 준비해 인증된 사용자만 소유자로 지정되는지도 확인해줘.
title 누락·빈 값·공백만 있는 값은 400과 message JSON,
토큰 없는 요청은 401과 message JSON인지 검증해줘.

./gradlew test를 실행하고 변경 파일과 결과를 보고해줘.
새 테스트는 커밋하지 말고 멈춰줘.
```

## P036. Task 7 통합 테스트 커밋과 완료 확인 요청

- 관련 작업: [35. Task 7 통합 테스트 커밋과 완료 조건 확인](../docs/work-log.md#35-task-7-통합-테스트-커밋과-완료-조건-확인)

### 프롬프트 원문

```text
Task 7의 2단계 TODO 생성 통합 테스트를 검토했어.
docs/git-workflow.md에 따라 테스트 파일을 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew test가 통과하는지 검증해줘.

그다음 Task 7의 3단계를 진행해줘.
docs/implementation-plan.md의 Task 7 완료 조건을
구현과 통합 테스트 결과에 대조해줘.
조건이 모두 충족되면 Task 7의 완료 표시만 갱신해줘.

변경 파일과 검증 결과를 보고하고,
구현 계획 문서 변경은 커밋하지 말고 멈춰줘.
```

## P037. Task 7 완료 표시 커밋과 main 병합 요청

- 관련 작업: [36. Task 7 완료 표시 확인과 main 반영](../docs/work-log.md#36-task-7-완료-표시-확인과-main-반영)

### 프롬프트 원문

```text
docs/git-workflow.md에 따라 현재 feature/todo-create 브랜치의
미커밋된 Task 7 완료 표시 변경을 검토하고 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인해줘.

Task 7 변경 전체를 최종 확인하고 ./gradlew test가 통과하면
feature/todo-create를 main에 병합해줘.
병합 후 main에서 ./gradlew test를 다시 실행하고
커밋·병합 결과를 보고해줘.
```

## P038. Task 8 TODO 목록 조회 계획 요청

- 관련 작업: [37. Task 8 TODO 목록 조회 3단계 계획](../docs/work-log.md#37-task-8-todo-목록-조회-3단계-계획)

### 프롬프트 원문

```text
main의 Git 상태를 확인하고 Task 8용 작업 브랜치를 만들어줘.
docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md, docs/implementation-plan.md를 기준으로
Task 8: TODO 목록 조회 구현과 소유권 테스트의
3단계 작업 계획을 제안해줘.
1단계: 인증된 사용자의 TODO 목록 조회 API 구현
2단계: 두 사용자의 TODO를 이용한 목록·소유권 통합 테스트
3단계: 완료 조건 확인 및 구현 계획의 Task 8 완료 표시
각 단계별로 구현·검증 내용, 필요한 이유, 예상 변경 파일,
개발자가 확인할 내용, 완료 조건, 커밋 단위를 설명해줘.
본인 TODO만 반환하고 TODO가 없으면 빈 배열을 반환하는
검증도 포함해줘.
이번에는 계획만 제안하고 구현·커밋은 하지 마.
```

## P039. Task 8 계획 커밋과 목록 API 구현 요청

- 관련 작업: [38. Task 8 계획 기록 커밋과 목록 API 구현](../docs/work-log.md#38-task-8-계획-기록-커밋과-목록-api-구현)

### 프롬프트 원문

```text
Task 8의 3단계 작업 계획을 검토했고 그대로 진행할게.

현재 feature/todo-list 브랜치의 작업·프롬프트 기록 변경을
docs/git-workflow.md에 따라 먼저 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인해줘.

docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md와 work-log.md의
Task 8 단계별 작업 계획을 기준으로
1단계인 목록 API를 구현해줘.

GET /todos는 인증된 사용자 ID로 본인 TODO만 조회하고,
ID 오름차순의 id·title 객체 배열을 반환해줘.
TODO가 없으면 []를 반환하고 요청에서 사용자 ID를 받지 마.

테스트 코드와 구현 계획의 완료 표시는 수정하지 마.
./gradlew compileJava로 검증하고 변경 파일과 결과를 보고해줘.
1단계 구현은 커밋하지 말고 멈춰줘.
```

## P040. Task 8 목록 API 커밋과 통합 테스트 요청

- 관련 작업: [39. Task 8 목록 API 커밋과 통합 테스트 작성](../docs/work-log.md#39-task-8-목록-api-커밋과-통합-테스트-작성)

### 프롬프트 원문

```text
Task 8의 1단계 목록 API 구현을 검토했어.

docs/git-workflow.md에 따라 목록 API 구현과
이번 단계의 작업·프롬프트 기록을 함께 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew compileJava가 통과하는지 검증해줘.

그다음 Task 8의 2단계 통합 테스트만 작성해줘.
두 사용자가 각자 TODO를 만든 뒤 각자의 토큰으로
GET /todos를 호출해 본인 TODO만 반환되는지 확인해줘.
응답이 ID 오름차순의 id·title 객체 배열인지,
TODO가 없는 사용자는 []를 받는지,
토큰 없는 요청은 401과 message JSON을 받는지도 검증해줘.

./gradlew test를 실행하고 변경 파일과 결과를 보고해줘.
새 통합 테스트는 커밋하지 말고 멈춰줘.
```

## P041. Task 8 목록 테스트 커밋과 완료 확인 요청

- 관련 작업: [40. Task 8 통합 테스트 커밋과 완료 조건 확인](../docs/work-log.md#40-task-8-통합-테스트-커밋과-완료-조건-확인)

### 프롬프트 원문

```text
Task 8의 목록·소유권 통합 테스트를 검토했어.
docs/git-workflow.md에 따라 통합 테스트와
미커밋된 작업을 함께 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew test가 통과하는지 검증해줘.

그다음 docs/implementation-plan.md의 Task 8 완료 조건을
구현과 통합 테스트 결과에 대조해줘.
본인 TODO만 반환하고, ID 오름차순과 응답 형식,
빈 목록 []이 확인되면 Task 8 완료 표시만 갱신해줘.

완료 표시 변경 내용과 검증 결과를 보고하고,
구현 계획 문서는 커밋하지 말고 멈춰줘.
```

## P042. Task 9 TODO 단건 조회 계획 요청

- 관련 작업: [41. Task 9 TODO 단건 조회 3단계 계획](../docs/work-log.md#41-task-9-todo-단건-조회-3단계-계획)

### 프롬프트 원문

```text
main의 Git 상태를 확인하고 Task 9용 작업 브랜치를 만들어줘.

docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md, docs/implementation-plan.md를 기준으로
Task 9: TODO 단건 조회 구현과 404·소유권 테스트의
3단계 작업 계획을 제안해줘.

1단계: 본인 소유 TODO 단건 조회 API 구현
2단계: 정상 조회·존재하지 않는 ID·타인 소유 ID 통합 테스트
3단계: 완료 조건 확인 및 구현 계획의 Task 9 완료 표시

각 단계별로 구현·검증 내용, 필요한 이유, 예상 변경 파일,
개발자가 확인할 내용, 완료 조건, 커밋 단위를 설명해줘.
토큰 없는 요청의 401도 검증 계획에 포함해줘.

이번에는 계획만 제안하고 구현·커밋은 하지 마.
```

## P043. Task 9 TODO 단건 조회 API 구현 요청

- 관련 작업: [42. Task 9 TODO 단건 조회 API 구현](../docs/work-log.md#42-task-9-todo-단건-조회-api-구현)

### 프롬프트 원문

```text
feature/todo-detail 브랜치에서
docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md와 work-log.md의 Task 9 계획을 기준으로
1단계인 TODO 단건 조회 API만 구현해줘.

GET /todos/{id}에서 TODO ID와 인증된 사용자 ID를 함께 조건으로 조회해줘.
본인 TODO는 200과 id·title을 반환하고,
존재하지 않거나 타인 소유인 TODO는 동일한 형식의
message JSON과 404를 반환해줘.
요청에서 사용자 ID를 받지 마.

이번 단계에서는 통합 테스트와 구현 계획의 완료 표시는 수정하지 마.
./gradlew compileJava로 검증하고 변경 파일과 결과를 보고해줘.
구현은 커밋하지 말고 멈춰줘.
```

## P044. Task 9 단건 조회 구현 커밋과 통합 테스트 요청

- 관련 작업: [43. Task 9 단건 조회 구현 커밋과 통합 테스트 작성](../docs/work-log.md#43-task-9-단건-조회-구현-커밋과-통합-테스트-작성)

### 프롬프트 원문

```text
Task 9의 단건 조회 API 구현을 검토했어.
docs/git-workflow.md에 따라 구현 코드와
미커밋된 작업·프롬프트 기록을 함께 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew compileJava가 통과하는지 검증해줘.

그다음 Task 9의 2단계 통합 테스트를 작성해줘.
두 사용자가 각자 TODO를 만든 뒤 GET /todos/{id}를 호출해
본인 TODO는 200과 id·title을 반환하는지,
존재하지 않는 ID와 타인 소유 ID는 동일한 형식의
message JSON과 404를 반환하는지 확인해줘.
토큰 없는 요청은 401, 잘못된 ID 형식은 400인지도 검증해줘.

./gradlew test를 실행하고 변경 파일과 결과를 보고해줘.
새 통합 테스트는 커밋하지 말고 멈춰줘.
```

## P045. Task 10 TODO 수정 계획 요청

- 관련 작업: [44. Task 10 TODO 수정 3단계 계획](../docs/work-log.md#44-task-10-todo-수정-3단계-계획)

### 프롬프트 원문

```text
main의 Git 상태를 확인하고 Task 10용 작업 브랜치를 만들어줘.

docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md, docs/implementation-plan.md를 기준으로
Task 10: TODO 수정 구현과 소유권 테스트의
3단계 작업 계획을 제안해줘.

1단계: 본인 소유 TODO 수정 API와 입력 오류 처리
2단계: 수정·소유권·원본 유지 통합 테스트
3단계: 완료 조건 확인 및 구현 계획의 Task 10 완료 표시

각 단계별로 구현·검증 내용, 필요한 이유, 예상 변경 파일,
개발자가 확인할 내용, 완료 조건, 커밋 단위를 설명해줘.
제목 누락·빈 값, 존재하지 않는 ID, 타인 소유 ID,
토큰 없는 요청의 검증도 포함해줘.

계획만 제안하고 구현·커밋은 하지 마.
```

## P046. Task 10 계획 기록 커밋과 수정 API 구현 요청

- 관련 작업: [45. Task 10 계획 기록 커밋과 TODO 수정 API 구현](../docs/work-log.md#45-task-10-계획-기록-커밋과-todo-수정-api-구현)

### 프롬프트 원문

```text
Task 10의 3단계 작업 계획을 검토했고 그대로 진행할게.

현재 feature/todo-update 브랜치의 작업·프롬프트 기록을
docs/git-workflow.md에 따라 먼저 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인해줘.

그다음 Task 10의 1단계만 구현해줘.
PUT /todos/{id}에서 제목의 필수값을 검증하고,
TODO ID와 인증된 사용자 ID를 함께 조건으로 조회해
본인 TODO의 제목만 수정해줘. ID와 소유자는 유지해줘.
성공하면 200과 id·title을 반환하고,
잘못된 입력은 400, 없는 ID와 타인 소유 ID는 404를 반환해줘.
요청에서 사용자 ID를 받지 마.

통합 테스트와 구현 계획의 완료 표시는 수정하지 마.
./gradlew compileJava로 검증하고 변경 파일과 결과를 보고해줘.
1단계 구현은 커밋하지 말고 멈춰줘.
```

## P047. Task 10 수정 API 커밋과 통합 테스트 요청

- 관련 작업: [46. Task 10 수정 API 커밋과 통합 테스트 작성](../docs/work-log.md#46-task-10-수정-api-커밋과-통합-테스트-작성)

### 프롬프트 원문

```text
Task 10의 1단계 TODO 수정 API 구현을 검토했어.
docs/git-workflow.md에 따라 구현 코드와
미커밋된 작업·프롬프트 기록을 함께 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew compileJava가 통과하는지 검증해줘.

그다음 Task 10의 2단계 통합 테스트를 작성해줘.
두 사용자가 각자 TODO를 만든 뒤 PUT /todos/{id}를 호출해
본인 TODO는 200과 수정된 id·title을 반환하고,
DB에서도 제목이 변경되며 ID와 소유자는 유지되는지 확인해줘.
제목 누락·빈 값·공백만 있는 값은 400,
존재하지 않는 ID와 타인 소유 ID는 404,
토큰 없는 요청은 401인지 검증해줘.
거부된 수정 뒤에는 원래 제목과 소유자가 유지되는지도 확인해줘.

./gradlew test를 실행하고 변경 파일과 결과를 보고해줘.
새 통합 테스트는 커밋하지 말고 멈춰줘.
```

## P048. Task 10 완료 표시 커밋과 main 병합 요청

- 관련 작업: [47. Task 10 완료 표시 커밋과 main 병합](../docs/work-log.md#47-task-10-완료-표시-커밋과-main-병합)

### 프롬프트 원문

```text
docs/git-workflow.md에 따라 feature/todo-update 브랜치의
미커밋된 Task 10 완료 표시를 검토하고 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인해줘.

Task 10 변경 전체를 최종 확인하고
./gradlew test가 통과하면 feature/todo-update를 main에 병합해줘.
병합 후 main에서 ./gradlew test를 다시 실행하고
커밋·병합 결과를 보고해줘.
```

## P049. TODO 소유자 조회 메서드 이름 검토 요청

- 관련 작업: [48. TODO 소유자 조회 메서드 이름 검토](../docs/work-log.md#48-todo-소유자-조회-메서드-이름-검토)

### 프롬프트 원문

```text
현재 Todo에는 userId 직접 필드가 없고,
User user 연관 필드만 있어.

TodoRepository의 findByIdAndUser_Id(...)를
Java 메서드 이름에서 더 자연스러운
findByIdAndUserId(...)로 바꿔도 되는지 검토해줘.

현재 매핑에서 두 이름이 같은 조건으로 조회되는지,
변경 시 주의할 점이 있는지만 간단히 설명해줘.
아직 코드는 수정하지 마.
```

## P050. Task 11 TODO 삭제 계획 요청

- 관련 작업: [49. Task 11 TODO 삭제 3단계 계획](../docs/work-log.md#49-task-11-todo-삭제-3단계-계획)

### 프롬프트 원문

```text
main의 Git 상태를 확인하고 Task 11용 작업 브랜치를 만들어줘.

docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md, docs/implementation-plan.md를 기준으로
Task 11: TODO 삭제 구현과 소유권 테스트의
3단계 작업 계획을 제안해줘.

1단계: 본인 소유 TODO 삭제 API 구현
2단계: 삭제·소유권·타인 TODO 원본 유지 통합 테스트
3단계: 완료 조건 확인 및 구현 계획의 Task 11 완료 표시

각 단계별로 구현·검증 내용, 필요한 이유, 예상 변경 파일,
개발자가 확인할 내용, 완료 조건, 커밋 단위를 설명해줘.
본인 TODO 삭제 후 조회 결과, 존재하지 않는 ID와
타인 소유 ID의 404, 토큰 없는 요청의 401도 포함해줘.

이번에는 계획만 제안하고 구현·커밋은 하지 마.
```

## P051. Task 11 TODO 삭제 API 구현 요청

- 관련 작업: [50. Task 11 TODO 삭제 API 구현](../docs/work-log.md#50-task-11-todo-삭제-api-구현)

### 프롬프트 원문

```text
Task 11의 3단계 작업 계획을 검토했고 그대로 진행할게.

현재 feature/todo-delete 브랜치의 작업·프롬프트 기록을
docs/git-workflow.md에 따라 먼저 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인해줘.

그다음 Task 11의 1단계만 구현해줘.
DELETE /todos/{id}에서 TODO ID와 인증된 사용자 ID를
함께 조건으로 조회한 뒤 본인 TODO만 삭제해줘.
성공하면 본문 없는 204를 반환하고,
없는 ID와 타인 소유 ID는 404를 반환해줘.
요청에서 사용자 ID를 받지 마.

통합 테스트와 구현 계획의 완료 표시는 수정하지 마.
./gradlew compileJava로 검증하고 변경 파일과 결과를 보고해줘.
1단계 구현은 커밋하지 말고 멈춰줘.
```

## P052. Task 11 삭제 API 커밋과 통합 테스트 요청

- 관련 작업: [51. Task 11 삭제 API 커밋과 통합 테스트 작성](../docs/work-log.md#51-task-11-삭제-api-커밋과-통합-테스트-작성)

### 프롬프트 원문

```text
Task 11의 1단계 TODO 삭제 API 구현을 검토했어.
이번 단계의 작업·프롬프트 기록을 남기고,
docs/git-workflow.md에 따라 구현 코드와 함께 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew compileJava가 통과하는지 검증해줘.

그다음 Task 11의 2단계 통합 테스트를 작성해줘.
두 사용자가 각자 TODO를 만든 뒤 DELETE /todos/{id}를 호출해
본인 TODO 삭제는 본문 없는 204를 반환하고,
삭제한 TODO를 다시 조회하면 404인지 확인해줘.
존재하지 않는 ID와 타인 소유 ID의 삭제 요청은
404와 message JSON을 반환하고,
토큰 없는 요청은 401과 message JSON을 반환하는지 검증해줘.
거부된 삭제 뒤에는 타인 TODO의 제목과 소유자가
DB에 그대로 유지되는지도 확인해줘.

./gradlew test를 실행하고 변경 파일과 결과를 보고해줘.
새 통합 테스트는 커밋하지 말고 멈춰줘.
```

## P053. Task 11 완료 표시 커밋과 main 병합 요청

- 관련 작업: [52. Task 11 완료 조건 확인과 병합 준비](../docs/work-log.md#52-task-11-완료-조건-확인과-병합-준비)

### 프롬프트 원문

```text
docs/git-workflow.md에 따라 feature/todo-delete 브랜치의
미커밋된 Task 11 완료 표시를 검토하고 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인해줘.

Task 11 변경 전체를 최종 확인하고
./gradlew test가 통과하면 feature/todo-delete를 main에 병합해줘.
병합 후 main에서 ./gradlew test를 다시 실행하고
커밋·병합 결과를 보고해줘.
```

## P054. Task 12 필수 시나리오 확인 계획 요청

- 관련 작업: [53. Task 12 필수 시나리오와 전체 테스트 확인 계획](../docs/work-log.md#53-task-12-필수-시나리오와-전체-테스트-확인-계획)

### 프롬프트 원문

```text
main의 Git 상태를 확인하고 Task 12용 작업 브랜치를 만들어줘.

docs/requirements.md, docs/technical-design.md,
docs/implementation-plan.md를 기준으로
Task 12: 필수 시나리오와 전체 테스트 확인의
단계별 작업 계획을 제안해줘.

다음 내용을 포함해줘.

1. 필수 테스트 시나리오 4가지와 기존 테스트의 대응 관계 확인
2. 누락된 검증이 있을 때만 테스트 보완
3. 테스트 DB와 실행 DB의 분리 및 테스트 간 데이터 독립성 확인
4. 전체 테스트 실행과 Task 12 완료 조건 확인

각 단계별로 검증 내용, 필요한 이유, 예상 변경 파일,
개발자가 확인할 내용, 완료 조건, 커밋 단위를 설명해줘.
이미 검증된 내용을 불필요하게 중복 테스트하지 마.

이번에는 계획만 제안하고 테스트·문서 수정·커밋은 하지 마.
```

## P055. Task 12 대조 결과 기록과 TODO 전체 흐름 테스트 요청

- 관련 작업: [54. Task 12 필수 테스트 시나리오 대조](../docs/work-log.md#54-task-12-필수-테스트-시나리오-대조)

### 프롬프트 원문

```text
Task 12의 1단계 필수 시나리오 대조 결과를 검토했어.
대조 결과와 이번 요청 프롬프트를 작업·프롬프트 기록에 남기고,
docs/git-workflow.md에 따라 기록 변경을 먼저 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인해줘.

그다음 2단계로 누락된 TODO 전체 흐름 통합 테스트
한 건만 작성해줘.
한 사용자가 로그인한 뒤 발급받은 토큰으로
TODO 생성 → 목록에서 확인 → 제목 수정 → 삭제를
순서대로 수행하고, 각 단계의 응답과 데이터 반영을 검증해줘.
기존 개별 API 오류 테스트는 중복해서 작성하지 마.

./gradlew test를 실행하고 변경 파일과 결과를 보고해줘.
새 테스트는 커밋하지 말고 멈춰줘.
```

## P056. Task 12 전체 흐름 테스트 커밋과 DB 격리 확인 요청

- 관련 작업: [55. Task 12 TODO 전체 흐름 통합 테스트](../docs/work-log.md#55-task-12-todo-전체-흐름-통합-테스트)

### 프롬프트 원문

```text
Task 12의 TODO 전체 흐름 통합 테스트를 검토했어.
이번 테스트 작업과 요청 프롬프트를 작업·프롬프트 기록에 남기고,
docs/git-workflow.md에 따라 새 테스트와 함께 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew test가 통과하는지 검증해줘.

그다음 Task 12의 3단계 DB 격리만 확인해줘.
각 통합 테스트가 실행용 data/todo.db가 아닌
임시 SQLite DB를 사용하는지, 테스트 간 데이터를 정리하는지,
테스트 실행 전후에 실행용 DB 파일의 상태가 바뀌지 않는지 확인해줘.

확인 결과와 근거를 보고하고 멈춰줘.
문제가 발견되지 않으면 테스트·구현 코드와
docs/implementation-plan.md는 수정하지 마.
```

## P057. Task 13 README와 새 DB 실행 검증 계획 요청

- 관련 작업: [56. Task 13 README와 새 DB 실행 검증 계획](../docs/work-log.md#56-task-13-readme와-새-db-실행-검증-계획)

### 프롬프트 원문

```text
main의 Git 상태를 확인하고 Task 13용 작업 브랜치를 만들어줘.

docs/requirements.md, docs/technical-design.md,
docs/implementation-plan.md를 기준으로
Task 13: README와 새 DB 실행 검증의 단계별 작업 계획을 제안해줘.

1단계: README에 선택한 기술 스택, 실행 환경,
       JWT_SECRET 생성·설정, 실행·테스트 명령,
       8개 API의 메서드·경로·인증 여부를 요약
2단계: 기존 data/todo.db를 건드리지 않고 새 SQLite DB에서
       수동 SQL 없이 테이블 자동 생성과 API 응답 확인
3단계: 완료 조건과 기술 설계의 확인 항목 대조 및
       Task 13 완료 표시

각 단계마다 작업 내용, 필요한 이유, 예상 변경 파일,
개발자가 확인할 내용, 완료 조건과 커밋 단위를 설명해줘.
README만 보고 실행과 검증을 재현할 수 있는 방법도 포함해줘.

이번에는 계획만 제안하고 문서 수정·실행 검증·커밋은 하지 마.
```

## P058. Task 13 계획 기록 커밋과 README 초안 작성 요청

- 관련 작업: [57. Task 13 README 1단계 초안 작성](../docs/work-log.md#57-task-13-readme-1단계-초안-작성)

### 프롬프트 원문

```text
Task 13의 3단계 작업 계획을 검토했고 그대로 진행할게.

현재 docs/readme-db-verification 브랜치에 Task 13 계획과
계획 요청 프롬프트를 작업·프롬프트 기록으로 남겨줘.
docs/git-workflow.md에 따라 기록 변경을 검토하고 먼저 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인해줘.

그다음 Task 13의 1단계만 진행해줘.
docs/requirements.md, docs/technical-design.md,
docs/implementation-plan.md의 확정 내용을 기준으로
README.md를 작성해줘.

선택한 기술 스택과 실행 환경, JWT_SECRET 생성·설정,
./gradlew bootRun과 ./gradlew test 명령,
기본 주소와 data/todo.db 및 테이블 자동 생성 과정,
8개 API의 메서드·경로·인증 여부를 포함해줘.
처음 실행하는 사람이 README만 보고 순서대로 따라 할 수 있게
작성하고, 수동 SQL 실행이나 실제 비밀 값은 포함하지 마.

README 내용과 변경 파일을 보고해줘.
새 DB 실행 검증과 Task 13 완료 표시는 진행하지 말고,
README 변경은 커밋하지 말고 멈춰줘.
```

## P059. README API 호출 예시 수정 요청

- 관련 작업: [58. Task 13 README API 호출 예시 보완](../docs/work-log.md#58-task-13-readme-api-호출-예시-보완)

### 프롬프트 원문

```text
docs/git-workflow.md에 따라 두 기록 파일만 스테이징 범위를
확인하고 커밋해줘. README.md는 이 커밋에 포함하지 마.

그다음 작성 중인 README.md의 API 호출 예시를 수정해줘.

8개 API의 curl 명령을 회원가입부터 TODO 삭제까지
각각 별도 단계로 나누고, 순서대로 하나씩 실행하도록 안내해줘.

로그인 응답의 access_token과 TODO 생성 응답의 id는
실제 응답에서 확인해 TOKEN과 TODO_ID에 설정해야 한다고
명확히 설명해줘. 설명용 값을 그대로 실행하면
정상 동작할 것처럼 보이지 않게 작성해줘.

기존 기술 스택, 실행·테스트 방법, API 목록은 유지해줘.
README 변경은 커밋하지 말고, 새 DB 실행 검증과
구현 계획 변경도 진행하지 마.
```

## P060. Task 13 완료 조건 대조 요청

- 관련 작업: [59. Task 13 완료 조건 대조](../docs/work-log.md#59-task-13-완료-조건-대조)

### 프롬프트 원문

```text
Task 13의 2단계 새 DB 실행 검증 결과를 검토했어.

docs/requirements.md의 실행 조건과
docs/technical-design.md의 구현 완료 확인 항목,
docs/implementation-plan.md의 Task 13 완료 조건을
현재 구현·테스트와 새 DB 실행 검증 결과에 대조해줘.

./gradlew test를 실행하고, README에 적힌 명령만으로
수동 SQL 없이 새 DB와 테이블이 생성되며 API가 응답했는지,
기존 data/todo.db가 변경되지 않았는지 확인해줘.

조건이 모두 충족되면 docs/implementation-plan.md의
Task 13 완료 표시만 갱신해줘.
대조 결과, 테스트 결과와 변경 파일을 보고하고
문서 변경은 커밋하지 말고 멈춰줘.
```

## P061. Task 13 README 준비 절차 보완과 완료 확인 요청

- 관련 작업: [60. Task 13 README 준비 절차 보완과 완료 확인](../docs/work-log.md#60-task-13-readme-준비-절차-보완과-완료-확인)

### 프롬프트 원문

```text
Task 13의 3단계 완료 조건 확인을 이어서 진행해줘.

먼저 미커밋된 완료 조건 대조 기록과 프롬프트를
docs/git-workflow.md에 따라 검토하고 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인해줘.

앞선 대조에서 확인한 README의 macOS 실행 준비 절차를 보완해줘.
처음 사용하는 PC에서 Corretto 17을 설치·선택하고
JWT_SECRET을 설정해 앱을 실행할 수 있도록 순서대로 작성해줘.

보완한 절차를 검증한 뒤 docs/requirements.md의 실행 조건,
docs/technical-design.md의 확인 항목과
docs/implementation-plan.md의 Task 13 완료 조건을 다시 대조해줘.
./gradlew test도 실행해줘.

조건이 모두 충족되면 Task 13 완료 표시를 갱신하고,
결과와 변경 파일을 보고해줘.
새 변경은 커밋하지 말고 멈춰줘.
```

## P062. Task 13 커밋과 main 병합 요청

- 관련 작업: [61. Task 13 변경 커밋과 main 병합](../docs/work-log.md#61-task-13-변경-커밋과-main-병합)

### 프롬프트 원문

```text
Task 13의 README 보완과 완료 표시, 작업·프롬프트 기록을 검토했어.
docs/git-workflow.md에 따라 변경점을 커밋해줘.

Task 13의 새 DB 생성·API 응답·전체 테스트 결과를 최종 확인하고,
./gradlew test가 통과하면 docs/readme-db-verification을
main에 병합해줘.

병합 후 main에서 ./gradlew test를 다시 실행하고,
커밋·병합 결과와 최종 Git 상태를 보고해줘.
```

## P063. 과제 최종 검토 요청

- 관련 작업: [62. 과제 최종 검토](../docs/work-log.md#62-과제-최종-검토)

### 프롬프트 원문

```text
main에서 docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md, docs/implementation-plan.md를 기준으로
과제의 최종 검토를 진행해줘.

8개 API, 인증·TODO 소유권, 필수 테스트 4가지,
SQLite 테이블 자동 생성, README 실행 절차가
확정된 요구사항과 일치하는지 확인해줘.
./gradlew clean test를 실행하고 Git 상태도 확인해줘.

먼저 발견한 문제와 근거를 보고해줘.
문제가 없으면 완료 여부만 보고하고,
코드·문서 수정이나 커밋은 하지 마.
```

## P064. 구현 계획 문서 상태 정정 요청

- 관련 작업: [63. 구현 계획 문서 상태 정정](../docs/work-log.md#63-구현-계획-문서-상태-정정)

### 프롬프트 원문

```text
main에서 docs/implementation-plan.md의 문서 상태 표시를
현재 Task 1~13의 완료 상태와 일치하도록 수정해줘.

다른 내용은 변경하지 말고, 수정 전후 차이와
최종 Git 상태를 보고해줘.
```

## P065. 테스트 코드 패키지 정리 요청

- 관련 작업: [64. 테스트 코드 패키지 정리](../docs/work-log.md#64-테스트-코드-패키지-정리)

### 프롬프트 원문

```text
현재 테스트 코드를 기능별 패키지로 정리해줘.

- 인증 테스트: com.example.todo.auth
- 사용자 API 테스트: com.example.todo.user
- TODO API 테스트: com.example.todo.todo

테스트 동작은 변경하지 마.
```

## P066. 테스트 패키지 정리 커밋과 main 병합 요청

- 관련 작업: [65. 테스트 패키지 정리 변경 검토와 병합](../docs/work-log.md#65-테스트-패키지-정리-변경-검토와-병합)

### 프롬프트 원문

```text
docs/git-workflow.md에 따라 refactor/test-packages 브랜치의
작업내역의 문제가 없다면 커밋해줘.

그다음 main에 병합하고 main에서 ./gradlew test를 다시 실행해줘.

커밋·병합 결과와 최종 Git 상태를 보고해줘.
```

## P067. 디버깅용 로깅 보완 방안 요청

- 관련 작업: [66. 디버깅용 로깅 보완 계획 검토](../docs/work-log.md#66-디버깅용-로깅-보완-계획-검토)

### 프롬프트 원문

```text
프로젝트의 필수 API와 테스트 구현은 완료했어.
다만 요청이 언제 들어왔고 어떤 결과로 끝났는지,
오류가 발생했을 때 어디서 원인을 확인해야 하는지
현재 로그만으로는 파악하기 어려워.

개발·디버깅을 위한 로깅을 프로젝트 보완 작업으로 추가하려고 해.
기존 API의 요청·응답 형식과 동작은 유지해줘.

현재 코드의 로깅 상태를 확인하고 다음을 제안해줘.

- 요청 시각, 메서드, 경로, 응답 상태, 처리 시간을 기록하는 방법
- 인증 오류와 일반 오류를 빠뜨리지 않고 확인하는 방법
- 예상 가능한 오류와 예상 밖의 오류를 구분해 기록하는 기준
- 비밀번호, JWT, Authorization 헤더 등 민감 정보를 로그에서 제외하는 기준
- 필요한 변경 파일과 검증 방법

간단한 프로젝트에 맞는 최소한의 방안을 이유와 함께 제안해줘.
이번에는 계획만 설명하고 코드·문서는 수정하지 마.
```

## P068. 최소 로깅 3단계 작업 계획 요청

- 관련 작업: [67. 최소 로깅 3단계 계획](../docs/work-log.md#67-최소-로깅-3단계-계획)

### 프롬프트 원문

```text
방금 제안한 최소 로깅 방안을 검토했어.
기존 API 동작을 유지하면서 다음 3단계 작업 계획으로 정리해줘.

1단계: 요청 요약 로그 구현과 검증
2단계: 인증 오류·일반 오류·예상 밖 오류의 기록과 검증
3단계: README 안내와 전체 테스트 확인

각 단계의 변경 파일, 민감 정보 제외 방법,
테스트 항목, 완료 조건과 커밋 단위를 설명해줘.
이번에는 계획만 제안하고 구현·문서 수정·커밋은 하지 마.
```

## P069. 요청 요약 로그 1단계 구현 요청

- 관련 작업: [68. 요청 요약 로그 1단계 구현과 검증](../docs/work-log.md#68-요청-요약-로그-1단계-구현과-검증)

### 프롬프트 원문

```text
앞서 검토한 최소 로깅 3단계 계획을 검토했고 그대로 진행할게.
main의 Git 상태를 확인하고 작업 브랜치를 만들어줘.

그리고나서 1단계만 진행해줘.

요청 시각, HTTP 메서드, 쿼리 문자열을 제외한 경로,
응답 상태, 처리 시간을 요청마다 한 번 기록해줘.
인증 실패 요청도 기록하되 요청 본문, 쿼리 문자열,
헤더, 비밀번호, JWT, 서명 키는 로그에 남기지 마.

정상 요청과 401 요청의 로그를 검증하는 테스트를 작성하고,
기존 API의 요청·응답 형식과 동작을 유지해줘.

이번 단계의 변경은 커밋하지 말고 멈춰줘.
```

## P070. 오류 로깅 2단계 구현 요청

- 관련 작업: [69. 오류 유형별 로깅 구현과 검증](../docs/work-log.md#69-오류-유형별-로깅-구현과-검증)

### 프롬프트 원문

```text
Task 1의 요청 요약 로그 구현과 테스트를 검토했어.
docs/git-workflow.md에 따라 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew test가 통과하는지 검증해줘.

그다음 최소 로깅 계획의 2단계만 진행해줘.
기존 API 응답과 동작을 유지하면서 인증 오류,
일반 오류, 예상 밖 오류를 구분해 기록해줘.
예상 가능한 오류는 안전한 분류와 상태만 기록하고,
예상 밖 오류는 원인 추적에 필요한 예외 정보를 기록해줘.
중복 로그와 비밀번호·JWT·Authorization 헤더 등
민감 정보가 남지 않도록 해줘.

각 오류의 로그와 기존 응답 유지를 검증하는 테스트를 작성하고,
변경 파일과 테스트 결과를 보고해줘.
2단계 변경은 커밋하지 말고 멈춰줘.
```

## P071. README 로그 안내 요청

- 관련 작업: [70. 로깅 안내와 최종 검증 요청](../docs/work-log.md#70-로깅-안내와-최종-검증-요청)

### 프롬프트 원문

```text
2단계의 오류 로깅 구현과 테스트를 검토했어.
docs/git-workflow.md에 따라 변경 파일과 스테이징 범위를 확인하고,
./gradlew test가 통과하면 2단계 변경을 커밋해줘.

그다음 최소 로깅 계획의 3단계만 진행해줘.
README에 요청 요약 로그와 오류 로그의 항목,
로그를 확인하는 방법, 기록하지 않는 민감 정보를
간단히 안내해줘.

README 안내를 확인하고 ./gradlew clean test를 실행해
기존 API 동작과 전체 테스트가 유지되는지 검증해줘.
변경 파일과 검증 결과를 보고하고,
3단계 변경은 커밋하지 말고 멈춰줘.
```

## P072. 로깅 안내 커밋과 main 병합 요청

- 관련 작업: [71. 로깅 안내 커밋과 main 병합 요청](../docs/work-log.md#71-로깅-안내-커밋과-main-병합-요청)

### 프롬프트 원문

```text
3단계 README 로그 안내를 검토했어.
docs/git-workflow.md에 따라 README 변경 파일과
스테이징 범위를 확인해 커밋해줘.

그다음 ./gradlew clean test를 실행해
전체 테스트와 기존 API 동작을 최종 확인해줘.
문제가 없으면 feature/request-logging을 main에 병합하고,
main에서 ./gradlew test를 다시 실행해줘.

커밋·병합 결과와 최종 Git 상태를 보고해줘.
```

## P073. 추가 API와 테스트 시나리오 제안 요청

- 관련 작업: [72. 추가 API와 테스트 시나리오 검토 및 반영](../docs/work-log.md#72-추가-api와-테스트-시나리오-검토-및-반영)

### 프롬프트 원문

```text
docs/requirements.md의 API 목록에 다음 3개 요구사항을 추가해줘.

- GET /todos/search?keyword= — 제목으로 검색
- PUT /users/me — 회원정보 수정
- DELETE /users/me — 회원 탈퇴

각 API를 기존 사용자·TODO 표의 해당 위치에 넣고,
API 개수를 총 11개로 수정해줘.
별도의 추가 기능 섹션은 만들지 마.

기존 요구사항의 나머지 내용은 유지하고,
요청·응답 형식이나 세부 동작은 아직 정하지 마.
다른 문서와 코드·테스트는 수정하지 마.

테스트 시나리오 섹션에 추가된 요구사항에 적절한 시나리오를 제안해줘.
아직 실제 수정은 하지 말고 제안만 먼저 해줘.
```

## P074. 추가 API 동작 결정 초안 요청

- 관련 작업: [73. 추가 API 동작 결정 초안 작성](../docs/work-log.md#73-추가-api-동작-결정-초안-작성)

### 프롬프트 원문

```text
docs/requirements.md와 docs/requirement-decisions.md를 기준으로
앞서 제안한 D08~D13을 requirement-decisions.md에 추가해줘.

제목 검색의 입력·결과 규칙, 회원정보 수정 범위와 수정 후 토큰,
회원 탈퇴 시 TODO 처리와 탈퇴 후 토큰을
각각 결정할 사항, 최소 구현 제안, 이유, 상태로 정리해줘.

아직 정하지 않은 세부 규칙은 임의로 확정하지 말고
검토가 필요한 내용으로 표시해줘.
D08~D13의 상태는 모두 '미정'으로 두고,
기존 D01~D07은 변경하지 마.
```

## P075. 추가 API 결정 초안 재검토 요청

- 관련 작업: [74. 추가 API 결정 초안 재검토](../docs/work-log.md#74-추가-api-결정-초안-재검토)

### 프롬프트 원문

```text
docs/requirement-decisions.md의 D08~D13 초안을 검토하고,
아래 의견을 반영한 수정 초안을 보여줘.

회원 탈퇴:

- 탈퇴한 계정은 복구하지 않는다.
- 본인 TODO를 모두 삭제한 뒤 계정을 삭제한다.
- 탈퇴가 성공하면 기존 토큰의 남은 유효 시간과 관계없이
  해당 토큰으로 인증 필수 API를 호출할 때 즉시 401을 반환한다.

회원정보 수정:

- 수정 전에 현재 비밀번호를 서버에서 확인해야 한다.
- username과 비밀번호는 부분 수정할 수 있게 한다.
- 비밀번호 변경 시 현재 비밀번호, 새 비밀번호,
  새 비밀번호 확인을 사용한다.
- 현재 비밀번호가 틀리면 400과 message 응답을 반환한다.
- 새 비밀번호 정책은 회원가입과 동일하게 적용하고,
  문자·특수문자 조합이나 별도 길이 제한은 추가하지 않는다.
- 필드 생략과 null을 어떻게 처리할지 제안해줘.

제목 검색:

- 현재 D08~D09의 제안을 검토하고,
  미정인 공백·대소문자·특수문자 처리 방안을 제안해줘.

기존 D08~D13의 항목별로 수정할 내용과 이유를 정리하고,
내가 정한 내용과 아직 검토가 필요한 제안을 구분해줘.
별도 비밀번호 확인 API를 추가하지 않는 방식으로 설명해줘.

이번에는 수정된 결정 문서의 초안만 보여줘.
```

## P076. 추가 API 분리와 문서 수정 초안 요청

- 관련 작업: [75. 추가 API 분리와 결정 문서 수정 초안](../docs/work-log.md#75-추가-api-분리와-결정-문서-수정-초안)

### 프롬프트 원문

```text
앞서 제안한 D08~D13 수정 초안을 다음 의견에 맞춰 다시 작성해줘.

회원정보 변경 화면에 들어가기 전,
POST /users/me/verify-password로 현재 비밀번호를 확인해줘.
이 API는 화면 진입을 위한 사전 확인이며,
실제 PUT /users/me 요청에서도 currentPassword를 받아
서버에서 다시 검증해줘.

PUT /users/me는 비밀번호를 제외한 회원정보의 부분 수정 API로 해줘.
변경 대상 필드를 생략하면 기존 값을 유지하고,
명시적으로 null을 보내면 400으로 처리해줘.
currentPassword는 변경 대상이 아닌 필수 확인 필드로 구분해줘.

비밀번호 변경은 별도 PUT /users/me/password로 분리하고,
currentPassword, newPassword, confirmNewPassword를 받아 검증해줘.
새 비밀번호에는 회원가입과 동일한 정책을 적용하고,
별도 문자 조합이나 길이 제한은 추가하지 마.
현재 비밀번호가 틀리면 400과 message 응답으로 처리해줘.

제목 검색과 회원 탈퇴는 앞서 논의한 규칙을 유지해줘.

이 기준으로 docs/requirements.md의 API 목록과 테스트 시나리오,
docs/requirement-decisions.md의 D08~D13 및 필요한 새 결정 항목을
어떻게 수정할지 초안으로 보여줘.
기존 D01~D07은 유지해줘.
```

## P077. 추가 API와 동작 결정 확정 요청

- 관련 작업: [76. 추가 API와 동작 결정 확정 반영](../docs/work-log.md#76-추가-api와-동작-결정-확정-반영)

### 프롬프트 원문

```text
앞서 검토한 13개 API 구성과 D08~D15 초안을 확정할게.

docs/requirements.md의 API 개수를 13개로 수정하고,
기존 사용자 API 표에 다음 두 API를 추가해줘.

- POST /users/me/verify-password — 현재 비밀번호 확인
- PUT /users/me/password — 비밀번호 변경

PUT /users/me는 비밀번호를 제외한 회원정보 수정으로 설명해줘.
테스트 시나리오 1~5는 유지하고, 6~8은 직전에 제안한 내용으로 수정해줘.

docs/requirement-decisions.md에는 직전에 제안한
D08~D15의 동작 규칙을 반영하고 모두 '확정'으로 표시해줘.
기존 D01~D07은 변경하지 마.

두 문서의 변경 내용이 서로 일치하는지 확인하고
변경 파일과 결과를 보고해줘.
아직 기술 설계·구현 계획·코드·테스트·README는 수정하지 마.
커밋은 하지 말고 멈춰줘.
```

## P078. 추가 API 기술 설계 보완 범위 요청

- 관련 작업: [77. 추가 API 기술 설계 보완 범위 검토](../docs/work-log.md#77-추가-api-기술-설계-보완-범위-검토)

### 프롬프트 원문

```text
docs/requirements.md와 docs/requirement-decisions.md의
확정 변경 내용 및 미커밋된 작업·프롬프트 기록을 검토했어.
docs/git-workflow.md에 따라 변경 파일과 스테이징 범위를 확인하고
함께 커밋해줘.

그다음 두 확정 문서와 docs/technical-design.md를 읽고,
새로 확정한 5개 API를 구현하기 위해
기술 설계에서 추가·수정해야 할 부분을 제안해줘.

제목 검색, 현재 비밀번호 확인, 비밀번호 외 회원정보 수정,
비밀번호 변경, 회원 탈퇴에 대해 데이터 접근·검증·인증·
트랜잭션·오류 처리·핵심 테스트를 검토해줘.
기존 8개 API의 동작과 확정된 설계는 유지해줘.
```

## P079. 추가 API 기술 설계 갱신 요청

- 관련 작업: [78. 추가 API 기술 설계 보완](../docs/work-log.md#78-추가-api-기술-설계-보완)

### 프롬프트 원문

```text
docs/requirements.md와 docs/requirement-decisions.md를 기준으로
docs/technical-design.md를 갱신해줘.

기존 8개 API의 동작과 T01~T21, U01~U06의 확정 설계는 유지하고,
새로 확정한 5개 API를 기존 문서의 관련 절에 반영해줘.

- GET /todos/search?keyword=
- POST /users/me/verify-password
- PUT /users/me
- PUT /users/me/password
- DELETE /users/me

다음 의사결정을 설계에 명확히 반영해줘.

- 검색은 앞뒤 공백을 제거한 keyword로 제목을 부분 일치 검색한다.
  대소문자를 구분하고 `%`·`_`는 일반 문자로 취급하며,
  본인 TODO만 ID 오름차순으로 반환한다.
- 비밀번호 확인 API는 회원정보 변경 화면 진입을 위한 사전 확인이다.
  확인 결과만으로 이후 수정 요청에 권한을 주지 않는다.
- PUT /users/me는 비밀번호를 제외한 회원정보를 부분 수정한다.
  currentPassword를 필수로 받아 요청마다 다시 검증한다.
  변경 대상 필드를 생략하면 기존 값을 유지하고,
  명시적인 null은 400으로 거부한다.
- 비밀번호 변경은 별도 API에서 currentPassword,
  newPassword, confirmNewPassword를 검증한다.
  새 비밀번호에는 회원가입과 같은 입력 규칙을 적용한다.
  변경 후에도 기존 JWT는 원래 만료 시각까지 유효하다.
- 탈퇴 시 본인 TODO를 모두 삭제한 뒤 계정을 삭제한다.
  두 삭제는 한 트랜잭션으로 처리하며 복구하지 않는다.
  탈퇴 성공 직후 기존 토큰으로 인증 필수 API를 호출하면 401이다.

각 API의 요청·응답 JSON 예시, 인증 여부, 입력 검증,
처리 흐름, 성공·오류 상태 코드를 작성해줘.
필요한 데이터 접근, 예외 처리, 핵심 통합 테스트와
README 보완 사항도 관련 절에 정리해줘.

새 컬럼이나 토큰 저장 방식을 불필요하게 추가하지 마.
문서에 남아 있는 8개 API·4개 테스트 시나리오 표현은
13개 API·8개 시나리오에 맞게 수정해줘.

확정된 동작과 새로 제안하는 구현 방법을 구분하고,
새 기술 선택은 임의로 확정하지 마.
변경 내용과 검토가 필요한 기술 선택을 보고해줘.

구현 계획·코드·테스트·README는 수정하지 말고,
커밋하지 말고 멈춰줘.
```

## P080. 추가 API 기술 선택과 검색 방식 검증 요청

- 관련 작업: [79. 추가 API 기술 선택 검토와 SQLite 검색 검증](../docs/work-log.md#79-추가-api-기술-선택-검토와-sqlite-검색-검증)

### 프롬프트 원문

```text
docs/technical-design.md의 새 기술 제안 T22~T25를 검토해줘.

다음 세 가지는 제안한 방법대로 채택할게.

- T23: PUT /users/me의 요청 JSON에서 필드 존재 여부를 확인해
  변경 필드의 생략과 명시적 null을 구분한다.
  currentPassword는 별도의 필수 확인 필드로 처리한다.
- T24: 사용자명 수정 전 중복을 확인하고,
  저장 시 users.username의 UNIQUE 위반도 409로 변환한다.
  자신의 현재 사용자명은 중복으로 처리하지 않는다.
- T25: 한 트랜잭션에서 인증된 사용자의 TODO를 먼저 삭제하고
  사용자 계정을 삭제한다. 삭제 실패 시 전체를 롤백한다.

T23~T25의 상태와 관련 본문을 채택 내용에 맞게 수정해줘.

남은 T22의 SQLite instr 검색 방식은 확정하지 말고 먼저 검증해줘.
대소문자를 구분하는지, `%`와 `_`를 일반 문자로 검색하는지,
한글 제목에서도 부분 일치가 동작하는지 확인해줘.
사용자 ID 조건과 ID 오름차순을 함께 적용할 수 있는지도 검토해줘.

T22의 검증 방법과 결과, 대안이 필요한 경우 그 이유를 보고해줘.
내가 결과를 검토한 뒤 채택할 수 있도록 T22는 '미정'으로 유지해줘.

기존 T01~T21과 U01~U06, 확정된 API 동작은 유지해줘.
```

## P081. 기술 설계 완료 항목과 T22 채택 요청

- 관련 작업: [80. 기술 설계 완료 항목 확인과 검색 구현 방법 채택](../docs/work-log.md#80-기술-설계-완료-항목-확인과-검색-구현-방법-채택)

### 프롬프트 원문

```text
먼저 docs/technical-design.md에 기존 완료한 항목에 대해 체크 표기가 누락되었어.
완료한 항목에 대해 처리해줘.

T22의 SQLite instr 검증 결과를 확인했어.
검색 구현 방법으로 T22를 채택할게.

docs/technical-design.md에서 T22의 상태와 관련 본문을
채택 내용에 맞게 수정해줘. 구현 시에는 JDBC·Hibernate를 통한
검색 결과도 통합 테스트로 확인하도록 명시해줘.

기존 T01~T21, U01~U06과 T23~T25의 채택 내용은 유지해줘.
다만 추가 API 구현 방법으로 별도 섹션을 만들지 말고 기존 표에 합쳐서 표기해줘.
```

## P082. 추가 5개 API 구현 계획 제안 요청

- 관련 작업: [81. 추가 5개 API 구현 작업 계획 제안](../docs/work-log.md#81-추가-5개-api-구현-작업-계획-제안)

### 프롬프트 원문

```text
docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md를 기준으로
추가된 5개 API의 구현 작업 계획을 제안해줘.

기존에 완료된 Task 1~13은 유지하고,
docs/implementation-plan.md에 이어 붙일 새 Task를 설계해줘.
제목 검색, 현재 비밀번호 확인, 회원정보 수정,
비밀번호 변경, 회원 탈퇴를 각각 기능과 테스트가 함께 있는
작업 단위로 나눠줘.

각 Task에 목적, 관련 문서, 선행 Task, 예상 변경 파일,
구현 작업, 테스트, 완료 조건, 검증 명령을 포함해줘.
확정된 테스트 시나리오 5~8과 각 Task가 어떻게 대응하는지도
확인해줘.
```

## P083. D11과 Task 14~19 구현 계획 반영 요청

- 관련 작업: [82. 추가 API 구현 계획 확정 반영](../docs/work-log.md#82-추가-api-구현-계획-확정-반영)

### 프롬프트 원문

```text
제안한 Task 14~19 계획을 검토했고 그대로 채택할게.

먼저 docs/requirement-decisions.md의 D11에
비밀번호 변경 후에도 기존 JWT가 원래 만료 시각까지
유효하다는 확정 내용을 명시해줘.
다른 결정 항목은 변경하지 마.

그다음 docs/implementation-plan.md의 기존 Task 1~13은 유지하고,
제안한 Task 14~19를 기존 Task 형식에 맞춰 추가해줘.
각 Task에 목적, 관련 요구사항·설계 문서, 선행 Task,
예상 변경 파일, 구현 작업 체크리스트, 테스트,
완료 조건과 검증 명령을 포함해줘.

새 Task의 체크 항목은 모두 미완료로 표시하고,
테스트 시나리오 5~8이 Task 14~18에 빠짐없이 대응하는지 확인해줘.
변경 내용과 문서 간 정합성 검토 결과를 보고해줘.

아직 코드·테스트·README는 수정하지 말고 커밋하지 마.
```

## P084. Task 14 브랜치 생성과 단계별 계획 요청

- 관련 작업: [83. Task 14 제목 검색 단계별 작업 계획](../docs/work-log.md#83-task-14-제목-검색-단계별-작업-계획)

### 프롬프트 원문

```text
docs/requirement-decisions.md, docs/technical-design.md,
docs/implementation-plan.md의 변경과 작업·프롬프트 기록을 검토했어.
docs/git-workflow.md에 따라 변경 파일과 스테이징 범위를 확인하고
함께 커밋한 후 main 브랜치에 병합해줘.

그다음 main의 Git 상태를 확인하고
Task 14용 작업 브랜치를 만들어줘.

docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md, docs/implementation-plan.md를 기준으로
Task 14: TODO 제목 검색 구현과 테스트의
3단계 작업 계획을 제안해줘.

1단계: 본인 TODO 제목 검색 API 구현
2단계: 검색 규칙·소유권 통합 테스트
3단계: 완료 조건 확인 및 Task 14 완료 표시

각 단계의 작업 내용과 이유, 예상 변경 파일,
개발자가 확인할 내용, 완료 조건, 커밋 단위를 설명해줘.
SQLite instr를 JDBC·Hibernate 경로에서 검증하는 방법도 포함해줘.

이번에는 계획만 제안하고 구현·테스트는 시작하지 마.
```

## P085. Task 14 1단계 제목 검색 API 구현 요청

- 관련 작업: [84. Task 14 1단계 제목 검색 API 구현](../docs/work-log.md#84-task-14-1단계-제목-검색-api-구현)

### 프롬프트 원문

```text
Task 14의 3단계 작업 계획을 검토했고 그대로 진행할게.

Task 14의 1단계 검색 API만 구현해줘.
GET /todos/search?keyword=에서 검색어 누락·빈 값·공백만 있는 값은
message가 있는 JSON 400으로 처리하고, 유효한 검색어는
앞뒤 공백을 제거해줘.

인증된 사용자 ID와 SQLite instr 제목 부분 일치를
DB 조회 조건에 함께 적용해 본인 TODO만 검색하고,
ID 오름차순의 id·title 배열을 반환해줘.
결과가 없으면 []를 반환하고 사용자 ID를 요청에서 받지 마.

이번 단계에서는 통합 테스트와 Task 14 완료 표시는 수정하지 마.
./gradlew compileJava로 검증하고 변경 파일과 결과를 보고해줘.
1단계 구현은 커밋하지 말고 멈춰줘.
```

## P086. Task 14 검색 통합 테스트 요청

- 관련 작업: [85. Task 14 검색·소유권 통합 테스트](../docs/work-log.md#85-task-14-검색소유권-통합-테스트)

### 프롬프트 원문

```text
Task 14의 1단계 제목 검색 API 구현을 검토했어.
docs/git-workflow.md에 따라 구현 코드와 미커밋된
작업·프롬프트 기록을 함께 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew compileJava가 통과하는지 검증해줘.

그다음 Task 14의 2단계 통합 테스트만 작성해줘.
두 사용자의 TODO를 임시 SQLite DB에 준비하고,
GET /todos/search?keyword=를 MockMvc로 호출해
JPA·Hibernate를 거친 실제 검색 결과를 확인해줘.

본인 TODO만 ID 오름차순의 id·title 배열로 반환되는지,
앞뒤 공백 제거, 한글 부분 일치, 영문 대소문자 구분,
%와 _의 일반 문자 처리, 결과가 없을 때 []를 검증해줘.
검색어 누락·빈 값·공백만 있는 값은 400과 message JSON,
토큰 없는 요청은 401과 message JSON인지 확인해줘.

./gradlew test를 실행하고 변경 파일과 결과를 보고해줘.
새 통합 테스트는 커밋하지 말고 멈춰줘.
```

## P087. Task 14 완료 조건 대조 요청

- 관련 작업: [86. Task 14 완료 조건 대조](../docs/work-log.md#86-task-14-완료-조건-대조)

### 프롬프트 원문

```text
Task 14의 검색·소유권 통합 테스트를 검토했어.
docs/git-workflow.md에 따라 새 테스트 파일을 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew test가 통과하는지 검증해줘.

그다음 Task 14의 3단계를 진행해줘.
docs/requirements.md의 테스트 시나리오 5,
docs/requirement-decisions.md의 D08~D09,
docs/technical-design.md의 T22와
docs/implementation-plan.md의 Task 14 완료 조건을
구현 및 통합 테스트 결과와 대조해줘.

모든 조건이 충족되면 Task 14의 완료 표시만 갱신해줘.
대조 결과와 변경 파일을 보고하고,
구현 계획 문서는 커밋하지 말고 멈춰줘.
```

## P088. Task 14 병합과 Task 15 계획 요청

- 관련 작업: [87. Task 14 병합과 Task 15 단계별 계획](../docs/work-log.md#87-task-14-병합과-task-15-단계별-계획)

### 프롬프트 원문

```text
이전 누락된 프롬프트와 이력을 기록해줘.

docs/git-workflow.md에 따라 feature/todo-search 브랜치의
미커밋된 Task 14 완료 표시를 검토하고 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인해줘.

Task 14의 검색 기능·소유권 테스트 결과를 최종 확인하고,
./gradlew test가 통과하면 feature/todo-search를 main에 병합해줘.
병합 후 main에서 ./gradlew test를 다시 실행해줘.

그다음 main의 Git 상태를 확인하고
Task 15용 작업 브랜치를 만들어줘.

docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md, docs/implementation-plan.md를 기준으로
Task 15: 현재 비밀번호 확인 구현과 테스트의
3단계 작업 계획을 제안해줘.

1단계: POST /users/me/verify-password API 구현
2단계: 성공·오류·인증 통합 테스트
3단계: 완료 조건 확인 및 Task 15 완료 표시

각 단계의 작업 내용과 이유, 예상 변경 파일,
개발자가 확인할 내용, 완료 조건과 커밋 단위를 설명해줘.
이번에는 계획만 제안하고 Task 15 구현·테스트는 시작하지 마.
```

## P089. Task 15 1단계 현재 비밀번호 확인 API 구현 요청

- 관련 작업: [88. Task 15 1단계 현재 비밀번호 확인 API 구현](../docs/work-log.md#88-task-15-1단계-현재-비밀번호-확인-api-구현)

### 프롬프트 원문

```text
Task 15의 3단계 작업 계획을 검토했고 그대로 진행할게.

현재 feature/password-verification 브랜치의 작업·프롬프트 기록을
docs/git-workflow.md에 따라 먼저 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인해줘.

그다음 Task 15의 1단계 API만 구현해줘.
POST /users/me/verify-password에서 인증된 사용자 ID로
저장된 비밀번호 해시를 조회하고, 요청의 password를
PasswordEncoder로 비교해줘.

비밀번호가 일치하면 본문 없는 204를 반환하고,
입력 오류나 비밀번호 불일치는 message가 있는 JSON 400으로 처리해줘.
확인 결과를 저장하거나 이후 회원정보 수정 요청의
권한으로 사용하지 마. 요청에서 사용자 ID를 받지 마.

이번 단계에서는 통합 테스트와 Task 15 완료 표시는 수정하지 마.
./gradlew compileJava로 검증하고 변경 파일과 결과를 보고해줘.
1단계 구현은 커밋하지 말고 멈춰줘.
```

## P090. Task 15 현재 비밀번호 확인 통합 테스트 요청

- 관련 작업: [89. Task 15 현재 비밀번호 확인 통합 테스트](../docs/work-log.md#89-task-15-현재-비밀번호-확인-통합-테스트)

### 프롬프트 원문

```text
Task 15의 1단계 현재 비밀번호 확인 API 구현을 검토했어.
이번 단계의 작업·프롬프트 기록을 포함해
docs/git-workflow.md에 따라 구현 코드를 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew compileJava가 통과하는지 검증해줘.

그다음 Task 15의 2단계 통합 테스트만 작성해줘.
회원가입·로그인 후 발급받은 토큰으로
POST /users/me/verify-password를 호출해
올바른 비밀번호는 본문 없는 204,
틀린 비밀번호와 누락·빈 값·공백만 있는 입력은
message가 있는 JSON 400인지 확인해줘.
토큰이 없거나 잘못된 경우에는
message가 있는 JSON 401인지 검증해줘.

확인 응답이 새 토큰이나 별도 승인 상태를 만들지 않고,
사용자 데이터도 변경하지 않는지 확인해줘.
./gradlew test를 실행하고 변경 파일과 결과를 보고해줘.
새 통합 테스트는 커밋하지 말고 멈춰줘.
```

## P091. Task 15 완료 조건 대조 요청

- 관련 작업: [90. Task 15 완료 조건 대조](../docs/work-log.md#90-task-15-완료-조건-대조)

### 프롬프트 원문

```text
Task 15의 2단계 현재 비밀번호 확인 통합 테스트를 검토했어.
docs/git-workflow.md에 따라 테스트 파일과 미커밋된
작업·프롬프트 기록을 함께 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew test가 통과하는지 검증해줘.

그다음 Task 15의 3단계를 진행해줘.
docs/requirement-decisions.md의 D14,
docs/technical-design.md의 비밀번호 확인 API 설계와
docs/implementation-plan.md의 Task 15 완료 조건을
구현 및 통합 테스트 결과와 대조해줘.

204·400·401 응답과 사용자 데이터 유지,
새 토큰이나 별도 승인 상태가 생성되지 않는 점이 확인되면
Task 15의 완료 표시만 갱신해줘.

대조 결과와 변경 파일을 보고하고,
이번 작업과 프롬프트를 기록해줘.
구현 계획 문서와 새 기록은 커밋하지 말고 멈춰줘.
```

## P092. Task 15 병합과 Task 16 계획 요청

- 관련 작업: [91. Task 15 병합과 Task 16 단계별 계획](../docs/work-log.md#91-task-15-병합과-task-16-단계별-계획)

### 프롬프트 원문

```text
Task 15의 완료 표시와 작업·프롬프트 기록을 검토했어.
docs/git-workflow.md에 따라 세 문서의 변경 파일과
스테이징 범위를 확인하고 함께 커밋해줘.

Task 15 변경 전체를 최종 확인하고 ./gradlew test가 통과하면
feature/password-verification을 main에 병합해줘.
병합 후 main에서 ./gradlew test를 다시 실행해줘.

그다음 main의 Git 상태를 확인하고
Task 16용 작업 브랜치를 만들어줘.

docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md, docs/implementation-plan.md를 기준으로
Task 16: 비밀번호 외 회원정보 수정 구현과 테스트의
3단계 작업 계획을 제안해줘.

1단계: PUT /users/me API 구현
2단계: 입력·중복·인증·기존 토큰 통합 테스트
3단계: 완료 조건 확인 및 Task 16 완료 표시

각 단계의 작업 내용과 이유, 예상 변경 파일,
개발자가 확인할 내용, 완료 조건과 커밋 단위를 설명해줘.
비밀번호 확인 API를 먼저 호출해도 수정 요청에서는
currentPassword를 다시 검증하는 흐름을 포함해줘.

이번에는 계획만 제안하고 Task 16 구현·테스트는 시작하지 마.
제안과 이번 프롬프트를 작업·프롬프트 기록에 남겨줘.
```

## P093. Task 16 1단계 회원정보 수정 API 구현 요청

- 관련 작업: [92. Task 16 1단계 회원정보 수정 API 구현](../docs/work-log.md#92-task-16-1단계-회원정보-수정-api-구현)

### 프롬프트 원문

```text
Task 16의 3단계 작업 계획을 검토했고 그대로 진행할게.

현재 feature/user-profile-update 브랜치의 작업·프롬프트 기록을
docs/git-workflow.md에 따라 먼저 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인해줘.

그다음 Task 16의 1단계인 PUT /users/me API만 구현해줘.
인증된 사용자 ID로 계정을 조회하고, 요청마다 필수
currentPassword를 저장된 해시와 다시 비교해줘.
앞서 비밀번호 확인 API를 호출했는지와 관계없이 검증해야 해.

현재 수정 가능한 필드는 username뿐이야.
변경 필드가 없거나 username이 명시적으로 null이면
message가 있는 JSON 400으로 거부해줘.
username은 앞뒤 공백을 제거해 검증하고,
자신의 현재 이름은 허용하며 타인의 이름과 중복되면
message가 있는 JSON 409로 처리해줘.
저장 시 DB UNIQUE 위반도 다른 DB 오류와 구분해 409로 처리해줘.

성공하면 200과 id·username만 반환해줘.
사용자 ID와 비밀번호 해시는 유지하고,
요청에서 사용자 ID를 받지 마.
조회·비밀번호 검증·수정은 한 트랜잭션에서 처리해줘.

이번 단계에서는 통합 테스트와 Task 16 완료 표시는 수정하지 마.
./gradlew compileJava로 검증하고 변경 파일과 결과를 보고해줘.
이번 작업과 프롬프트를 기록하되,
1단계 구현과 새 기록은 커밋하지 말고 멈춰줘.
```

## P094. Task 16 회원정보 수정 통합 테스트 요청

- 관련 작업: [93. Task 16 회원정보 수정 통합 테스트](../docs/work-log.md#93-task-16-회원정보-수정-통합-테스트)

### 프롬프트 원문

```text
Task 16의 1단계 회원정보 수정 API 구현을 검토했어.
docs/git-workflow.md에 따라 구현 코드와 미커밋된
작업·프롬프트 기록을 함께 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew compileJava가 통과하는지 검증해줘.

그다음 Task 16의 2단계 통합 테스트를 작성해줘.
회원가입·로그인 후 현재 비밀번호 확인 API를 호출하고,
PUT /users/me로 사용자명을 수정한 뒤 기존 토큰으로
GET /users/me를 호출해 변경 결과를 확인해줘.
수정 응답은 200과 id·username만 포함하고,
사용자 ID와 비밀번호 해시는 유지되는지 검증해줘.

비밀번호 확인 API에 성공했더라도 수정 요청에서
currentPassword가 틀리거나 빠지면 400인지 확인해줘.
username 생략·null·공백만 있는 값은 400,
자신의 현재 사용자명은 허용, 타인과 중복된 이름은 409,
토큰 누락·오류는 401인지 검증해줘.
거부된 수정 뒤에는 기존 사용자 정보가 유지되는지도 확인해줘.
오류 응답에는 message 필드가 있어야 해.

./gradlew test를 실행하고 변경 파일과 결과를 보고해줘.
이번 작업과 프롬프트를 기록하되,
새 통합 테스트와 기록은 커밋하지 말고 멈춰줘.
```

## P095. Task 16 완료 조건 대조 요청

- 관련 작업: [94. Task 16 완료 조건 대조](../docs/work-log.md#94-task-16-완료-조건-대조)

### 프롬프트 원문

```text
Task 16의 회원정보 수정 통합 테스트를 검토했어.
docs/git-workflow.md에 따라 테스트 파일과 미커밋된
작업·프롬프트 기록을 함께 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew test가 통과하는지 검증해줘.

그다음 Task 16의 3단계를 진행해줘.
docs/requirements.md의 테스트 시나리오 6,
docs/requirement-decisions.md의 D10~D11,
docs/technical-design.md의 T23~T24와
docs/implementation-plan.md의 Task 16 완료 조건을
구현 및 통합 테스트 결과와 대조해줘.

현재 비밀번호 재검증, 부분 수정 입력 규칙,
200·400·401·409 응답, 기존 토큰 유효성,
거부된 수정 뒤 원본 유지가 모두 확인되면
Task 16의 완료 표시만 갱신해줘.

대조 결과와 변경 파일을 보고하고,
이번 작업과 프롬프트를 기록해줘.
구현 계획 문서와 새 기록은 커밋하지 말고 멈춰줘.
```

## P096. Task 16 병합과 Task 17 계획 요청

- 관련 작업: [95. Task 16 병합과 Task 17 단계별 계획](../docs/work-log.md#95-task-16-병합과-task-17-단계별-계획)

### 프롬프트 원문

```text
Task 16의 완료 표시와 작업·프롬프트 기록을 검토했어.
docs/git-workflow.md에 따라 세 문서의 변경 파일과
스테이징 범위를 확인하고 함께 커밋해줘.

Task 16 변경 전체를 최종 확인하고
./gradlew test가 통과하면 feature/user-profile-update를
main에 병합해줘.
병합 후 main에서 ./gradlew test를 다시 실행해줘.

그다음 main의 Git 상태를 확인하고
Task 17용 작업 브랜치를 만들어줘.

docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md, docs/implementation-plan.md를 기준으로
Task 17: 비밀번호 변경 구현과 테스트의
3단계 작업 계획을 제안해줘.

1단계: PUT /users/me/password API 구현
2단계: 비밀번호 변경·입력·인증·기존 토큰 통합 테스트
3단계: 완료 조건 확인 및 Task 17 완료 표시

각 단계의 작업 내용과 이유, 예상 변경 파일,
개발자가 확인할 내용, 완료 조건과 커밋 단위를 설명해줘.
현재 비밀번호와 새 비밀번호 확인값을 검증하고,
변경 후 기존 토큰이 원래 만료 시각까지 유효한지
확인하는 흐름을 포함해줘.

이번에는 계획만 제안하고 Task 17 구현·테스트는 시작하지 마.
제안과 이번 프롬프트를 작업·프롬프트 기록에 남겨줘.
```

## P097. Task 17 1단계 비밀번호 변경 API 구현 요청

- 관련 작업: [96. Task 17 1단계 비밀번호 변경 API 구현](../docs/work-log.md#96-task-17-1단계-비밀번호-변경-api-구현)

### 프롬프트 원문

```text
Task 17의 3단계 작업 계획을 검토했고 그대로 진행할게.

현재 feature/user-password-change 브랜치의 작업·프롬프트 기록을
docs/git-workflow.md에 따라 먼저 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인해줘.

그다음 Task 17의 1단계인 PUT /users/me/password API만 구현해줘.
인증된 사용자 ID로 계정을 조회하고,
currentPassword를 저장된 해시와 비교해줘.
newPassword와 confirmNewPassword는 필수로 받고,
두 값이 일치하는지 확인해줘.

새 비밀번호에는 회원가입과 동일한 입력 규칙을 적용해
누락·빈 값·공백만 있는 값은 거부하고,
유효한 값은 공백을 제거하지 않고 그대로 해시 저장해줘.
현재 비밀번호 오류나 입력·확인값 오류는
message가 있는 JSON 400으로 처리해줘.
성공하면 본문 없는 204를 반환하고,
기존 JWT는 폐기하거나 재발급하지 마.
요청에서 사용자 ID를 받지 마.

비밀번호 검증과 저장은 한 트랜잭션에서 처리해줘.
이번 단계에서는 통합 테스트와 Task 17 완료 표시는 수정하지 마.
./gradlew compileJava로 검증하고 변경 파일과 결과를 보고해줘.
이번 작업과 프롬프트를 기록하되,
1단계 구현과 새 기록은 커밋하지 말고 멈춰줘.
```

## P098. 비밀번호 변경의 저장 방식 검토 요청

- 관련 작업: [97. 비밀번호 변경의 불필요한 저장 호출 제거](../docs/work-log.md#97-비밀번호-변경의-불필요한-저장-호출-제거)

### 프롬프트 원문

```text
UserService.changePassword()의 저장 방식을 검토해줘.

JPA 더티 체킹으로 저장할 수 있는지 확인해줘.
users.save(user)가 불필요하다면 해당 호출만 제거해줘.

비밀번호 변경 동작과 기존 API 응답은 유지하고,
다른 저장 로직은 수정하지 마.
./gradlew compileJava로 검증한 뒤 변경 내용과 결과를 보고해줘.
```

## P099. Task 17 비밀번호 변경 통합 테스트 요청

- 관련 작업: [98. Task 17 비밀번호 변경 통합 테스트](../docs/work-log.md#98-task-17-비밀번호-변경-통합-테스트)

### 프롬프트 원문

```text
Task 17의 1단계 비밀번호 변경 API 구현을 검토했어.
docs/git-workflow.md에 따라 구현 코드와 미커밋된
작업·프롬프트 기록을 함께 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew compileJava가 통과하는지 검증해줘.

그다음 Task 17의 2단계 통합 테스트를 작성해줘.
회원가입·로그인 후 기존 토큰을 보관하고
PUT /users/me/password로 비밀번호를 변경해줘.
본문 없는 204와 새 비밀번호 로그인 성공,
이전 비밀번호 로그인 실패를 확인해줘.
변경 전에 발급된 토큰으로 GET /users/me가 성공하고,
토큰의 만료 시각이 바뀌지 않는지도 검증해줘.

현재 비밀번호 오류, 새 비밀번호와 확인값 불일치,
각 필드의 누락·빈 값·공백만 있는 값은
message가 있는 JSON 400인지 확인해줘.
거부된 요청 뒤에는 저장된 비밀번호 해시가 유지되어야 해.
토큰 누락·오류는 message가 있는 JSON 401인지 검증해줘.

./gradlew test를 실행하고 변경 파일과 결과를 보고해줘.
이번 작업과 프롬프트를 기록하되,
새 통합 테스트와 기록은 커밋하지 말고 멈춰줘.
```

## P100. Task 17 완료 조건 대조 요청

- 관련 작업: [99. Task 17 완료 조건 대조](../docs/work-log.md#99-task-17-완료-조건-대조)

### 프롬프트 원문

```text
Task 17의 비밀번호 변경 통합 테스트를 검토했어.
docs/git-workflow.md에 따라 테스트 파일과 미커밋된
작업·프롬프트 기록을 함께 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew test가 통과하는지 검증해줘.

그다음 Task 17의 3단계를 진행해줘.
docs/requirements.md의 테스트 시나리오 7,
docs/requirement-decisions.md의 D11·D15,
docs/technical-design.md의 비밀번호 변경 설계와
docs/implementation-plan.md의 Task 17 완료 조건을
구현 및 통합 테스트 결과와 대조해줘.

본문 없는 204, 새 비밀번호 로그인 성공,
이전 비밀번호 로그인 실패, 입력·확인값 오류의 400,
인증 오류의 401, 실패 후 기존 해시 유지,
변경 전 JWT의 유효성이 모두 확인되면
Task 17의 완료 표시만 갱신해줘.

대조 결과와 변경 파일을 보고하고,
이번 작업과 프롬프트를 기록해줘.
구현 계획 문서와 새 기록은 커밋하지 말고 멈춰줘.
```

## P101. Task 17 병합과 Task 18 계획 요청

- 관련 작업: [100. Task 17 병합과 Task 18 단계별 계획](../docs/work-log.md#100-task-17-병합과-task-18-단계별-계획)

### 프롬프트 원문

```text
Task 17의 완료 표시와 작업·프롬프트 기록을 검토했어.
docs/git-workflow.md에 따라 세 문서의 변경 파일과
스테이징 범위를 확인하고 함께 커밋해줘.

Task 17 변경 전체를 최종 확인하고
./gradlew test가 통과하면 feature/user-password-change를
main에 병합해줘.
병합 후 main에서 ./gradlew test를 다시 실행해줘.

그다음 main의 Git 상태를 확인하고
Task 18용 작업 브랜치를 만들어줘.

docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md, docs/implementation-plan.md를 기준으로
Task 18: 회원 탈퇴 구현과 테스트의
3단계 작업 계획을 제안해줘.

1단계: DELETE /users/me API 구현
2단계: 계정·TODO 삭제, 롤백·인증 통합 테스트
3단계: 완료 조건 확인 및 Task 18 완료 표시

각 단계의 작업 내용과 이유, 예상 변경 파일,
개발자가 확인할 내용, 완료 조건과 커밋 단위를 설명해줘.
본인 TODO를 먼저 삭제하고 계정을 삭제하는 트랜잭션,
다른 사용자 데이터 유지, 탈퇴 직후 기존 토큰의 401을
검증하는 흐름을 포함해줘.

이번에는 계획만 제안하고 Task 18 구현·테스트는 시작하지 마.
제안과 이번 프롬프트를 작업·프롬프트 기록에 남겨줘.
```

## P102. Task 18 회원 탈퇴 API 구현 요청

- 관련 작업: [101. Task 18 회원 탈퇴 API 구현](../docs/work-log.md#101-task-18-회원-탈퇴-api-구현)

### 프롬프트 원문

```text
Task 18의 3단계 작업 계획을 검토했고 그대로 진행할게.

현재 feature/user-deletion 브랜치의 작업·프롬프트 기록을
docs/git-workflow.md에 따라 먼저 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인해줘.

그다음 Task 18의 1단계인 DELETE /users/me API만 구현해줘.
인증된 사용자 ID를 기준으로 한 트랜잭션에서
본인 TODO를 먼저 모두 삭제한 뒤 계정을 삭제해줘.
어느 삭제든 실패하면 전체가 롤백되어야 해.
다른 사용자의 계정과 TODO는 변경하지 마.

성공하면 본문 없는 204를 반환해줘.
요청에서 사용자 ID를 받거나 탈퇴 복구 기능을 추가하지 마.
기존 JWT 인증 과정에서 삭제된 사용자의 토큰이
다음 보호 API 요청부터 거부되는 구조는 유지해줘.

이번 단계에서는 통합 테스트와 Task 18 완료 표시는 수정하지 마.
./gradlew compileJava로 검증하고 변경 파일과 결과를 보고해줘.
이번 작업과 프롬프트를 기록하되,
1단계 구현과 새 기록은 커밋하지 말고 멈춰줘.
```

## P103. Task 18 탈퇴 통합 테스트와 인덱스 판단 요청

- 관련 작업: [102. Task 18 회원 탈퇴 통합 테스트와 인덱스 판단 기록](../docs/work-log.md#102-task-18-회원-탈퇴-통합-테스트와-인덱스-판단-기록)

### 프롬프트 원문

```text
Task 18의 1단계 회원 탈퇴 API 구현을 검토했어.

docs/git-workflow.md에 따라 구현 코드와 미커밋된
작업·프롬프트 기록을 함께 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew compileJava가 통과하는지 검증해줘.

docs/technical-design.md의 데이터 모델 절에
TODO 인덱스에 관한 현재 판단을 간단히 기록해줘.

현재 요구사항에는 데이터 규모나 조회 성능 목표가 정해져 있지 않으므로
TODO 테이블에 별도 인덱스를 추가하지 않는다고 설명해줘.
향후 사용자별 조회·검색에서 성능 문제가 확인되면
실제 쿼리 계획을 근거로 인덱스를 검토한다는 기준도 포함해줘.

그다음 Task 18의 2단계 통합 테스트만 작성해줘.
임시 SQLite DB에 두 사용자와 각자의 TODO를 준비하고,
한 사용자가 DELETE /users/me를 호출하면 본문 없는 204를 받으며
그 사용자의 계정과 TODO만 삭제되는지 확인해줘.
다른 사용자의 계정과 TODO는 유지되어야 해.

탈퇴 직후 기존 토큰으로 인증 필수 API를 호출하면
message가 있는 JSON 401을 반환하는지 확인해줘.
토큰 누락·오류도 401인지 검증해줘.
계정 삭제가 실패하는 조건을 테스트 DB에서 만들어,
앞서 삭제한 TODO까지 롤백되는지도 확인해줘.

./gradlew test를 실행하고 변경 파일과 결과를 보고해줘.
이번 작업과 프롬프트를 기록하되,
새 통합 테스트와 기록은 커밋하지 말고 멈춰줘.
```

## P104. Task 18 완료 조건 대조 요청

- 관련 작업: [103. Task 18 완료 조건 대조](../docs/work-log.md#103-task-18-완료-조건-대조)

### 프롬프트 원문

```text
Task 18의 탈퇴 통합 테스트와 기술 설계의 인덱스 판단을 검토했어.
docs/git-workflow.md에 따라 새 테스트, 기술 설계 변경,
미커밋된 작업·프롬프트 기록을 함께 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인하고,
./gradlew test가 통과하는지 검증해줘.

그다음 Task 18의 3단계를 진행해줘.
docs/requirements.md의 테스트 시나리오 8,
docs/requirement-decisions.md의 D12~D13,
docs/technical-design.md의 T25와
docs/implementation-plan.md의 Task 18 완료 조건을
구현 및 통합 테스트 결과와 대조해줘.

본인 계정·TODO 삭제, 타인 데이터 유지, 삭제 실패 시 롤백,
본문 없는 204, 탈퇴 후 기존 토큰과 인증 오류의 401이
모두 확인되면 Task 18의 완료 표시만 갱신해줘.

대조 결과와 변경 파일을 보고하고,
이번 작업과 프롬프트를 기록해줘.
구현 계획 문서와 새 기록은 커밋하지 말고 멈춰줘.
```

## P105. Task 18 병합과 Task 19 계획 요청

- 관련 작업: [104. Task 18 병합과 Task 19 단계별 계획](../docs/work-log.md#104-task-18-병합과-task-19-단계별-계획)

### 프롬프트 원문

```text
Task 18의 완료 표시와 작업·프롬프트 기록을 검토했어.
docs/git-workflow.md에 따라 세 문서의 변경 파일과
스테이징 범위를 확인하고 함께 커밋해줘.

Task 18 변경 전체를 최종 확인하고
./gradlew test가 통과하면 feature/user-deletion을 main에 병합해줘.
병합 후 main에서 ./gradlew test를 다시 실행해줘.

그다음 main의 Git 상태를 확인하고
Task 19용 작업 브랜치를 만들어줘.

docs/requirements.md, docs/technical-design.md,
docs/implementation-plan.md를 기준으로
Task 19: README와 전체 테스트 확인의
3단계 작업 계획을 제안해줘.

1단계: 새 5개 API의 목록과 호출 예시를 README에 반영
2단계: 테스트 시나리오 1~8과 README의 새 DB 실행 절차 검증
3단계: 완료 조건 확인 및 Task 19 완료 표시

각 단계의 작업 내용과 이유, 예상 변경 파일,
개발자가 확인할 내용, 완료 조건과 커밋 단위를 설명해줘.
기존 8개 API 안내를 유지하고, README 명령만으로
수동 SQL 없이 새 DB와 테이블이 생성되는 검증을 포함해줘.

이번에는 계획만 제안하고 Task 19 작업은 시작하지 마.
제안과 이번 프롬프트를 작업·프롬프트 기록에 남겨줘.
```

## P106. Task 19 README API 안내 요청

- 관련 작업: [105. Task 19 README API 안내 보완](../docs/work-log.md#105-task-19-readme-api-안내-보완)

### 프롬프트 원문

```text
Task 19의 3단계 작업 계획을 검토했고 그대로 진행할게.

현재 docs/readme-final-verification 브랜치의 작업·프롬프트 기록을
docs/git-workflow.md에 따라 먼저 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인해줘.

그다음 Task 19의 1단계만 진행해줘.
README.md의 기존 8개 API 안내를 유지하면서
새 5개 API의 메서드·경로·인증 여부와 curl 호출 예시를 추가해줘.

제목 검색, 현재 비밀번호 확인, 비밀번호 외 회원정보 수정,
비밀번호 변경, 회원 탈퇴를 순서대로 따라 할 수 있게 작성해줘.
기존 로그인 응답에서 얻은 실제 토큰을 사용하도록 안내하고,
탈퇴는 다른 인증 요청을 확인한 뒤 마지막에 배치해줘.
요청·응답 형식과 오류 규칙은 확정 문서에 맞춰줘.

README의 변경 내용과 13개 API 목록의 일치 여부를 보고해줘.
이번 작업과 프롬프트를 기록하되,
README와 새 기록은 커밋하지 말고 멈춰줘.
새 DB 실행 검증과 Task 19 완료 표시는 진행하지 마.
```

## P107. Task 19 시나리오와 새 DB 검증 요청

- 관련 작업: [106. Task 19 필수 시나리오와 새 DB 실행 검증](../docs/work-log.md#106-task-19-필수-시나리오와-새-db-실행-검증)

### 프롬프트 원문

```text
Task 19의 1단계 README 보완 내용을 검토했어.
docs/git-workflow.md에 따라 README.md와 미커밋된
작업·프롬프트 기록을 함께 커밋해줘.
커밋 전 변경 파일과 스테이징 범위를 확인해줘.

그다음 Task 19의 2단계 검증만 진행해줘.
docs/requirements.md의 테스트 시나리오 1~8을
현재 테스트 메서드와 하나씩 대조하고,
누락된 검증이 있을 때만 테스트를 보완해줘.
./gradlew clean test를 실행해 전체 결과를 확인해줘.

기존 data/todo.db를 건드리지 않도록 별도 임시 디렉터리에
프로젝트를 준비하고, README의 준비·실행 절차를 따라
JWT_SECRET을 설정해 ./gradlew bootRun을 실행해줘.
수동 SQL 없이 새 SQLite DB와 테이블이 생성되는지,
README의 API 호출 예시가 응답하는지 확인해줘.
기존 data/todo.db의 검증 전후 상태도 비교해줘.

시나리오별 테스트 근거, 새 DB·API 검증 결과와 변경 파일을 보고해줘.
이번 작업과 프롬프트를 기록하되,
새 검증 결과와 기록은 커밋하지 말고 멈춰줘.
Task 19 완료 표시는 아직 갱신하지 마.
```

## P108. Task 19 완료 조건 대조 요청

- 관련 작업: [107. Task 19 완료 조건 대조](../docs/work-log.md#107-task-19-완료-조건-대조)

### 프롬프트 원문

```text
Task 19의 2단계 검증 결과를 검토했어.
docs/git-workflow.md에 따라 미커밋된 작업·프롬프트 기록의
변경 파일과 스테이징 범위를 확인하고 커밋해줘.

그다음 Task 19의 3단계를 진행해줘.
docs/requirements.md의 13개 API와 테스트 시나리오 1~8,
docs/technical-design.md의 README·실행 확인 항목,
docs/implementation-plan.md의 Task 19 완료 조건을
README 내용과 앞선 테스트·새 DB 실행 결과에 대조해줘.

README의 13개 API 안내와 호출 예시,
전체 테스트 통과, 수동 SQL 없는 새 DB·테이블 생성,
API 응답, 기존 data/todo.db의 상태 유지가 확인되면
Task 19의 완료 표시와 문서 상태만 갱신해줘.

대조 결과와 변경 파일을 보고하고,
이번 작업과 프롬프트를 기록해줘.
구현 계획 문서와 새 기록은 커밋하지 말고 멈춰줘.
```

## P109. 완료 문서와 현재 구현 대조 요청

- 관련 작업: [108. 완료 문서와 현재 구현 대조](../docs/work-log.md#108-완료-문서와-현재-구현-대조)

### 프롬프트 원문

```text
docs/requirements.md, docs/requirement-decisions.md,
docs/technical-design.md, docs/implementation-plan.md를
현재 구현·테스트·README와 대조해줘.

API 개수와 테스트 시나리오, 완료 표시뿐 아니라
빌드·실행 명령, 이미 확정하거나 완료한 작업을
미래의 작업처럼 설명한 문장, 기술 설계의 구성 요소 이름이
실제 코드와 일치하는지도 확인해줘.

수정이 필요한 곳은 파일과 위치, 현재 내용,
문제인 이유와 권장 수정 방향을 구분해 보고해줘.
당시 Task의 작업 범위를 설명하는 문장은
현재의 수정 누락과 구분해줘.

이번에는 문서를 수정하거나 커밋하지 마.
```

## P110. 완료 문서의 수정 누락 정리 요청

- 관련 작업: [109. 완료 문서의 수정 누락 정리](../docs/work-log.md#109-완료-문서의-수정-누락-정리)

### 프롬프트 원문

```text
앞서 확인한 문서의 수정 누락을 현재 확정 내용과
구현 상태에 맞게 바로잡아줘.

- docs/requirements.md에서는 Gradle 프로젝트의
  테스트 명령과 맞지 않는 Maven 실행 안내를 정리해줘.
- docs/requirement-decisions.md에서는 기술 설계와 구현을
  앞으로 결정한다는 문장을 현재 상태에 맞게 수정해줘.
- docs/technical-design.md에서는 D11에 이미 반영된
  토큰 유지 규칙의 '후속 반영 필요' 문구를 수정해줘.
- 기술 설계의 구성도와 책임 표에 적힌 인증 구성 요소 이름을
  실제 코드와 일치시켜줘.
- README와 추가 API를 앞으로 보완한다는 문장을
  이미 완료·검증한 상태에 맞게 수정해줘.

기존 요구사항과 확정된 결정, API 동작은 변경하지 마.
docs/implementation-plan.md의 당시 Task 범위를 설명하는
문장도 그대로 유지해줘.

수정 후 네 문서의 관련 내용을 다시 대조하고,
변경 파일·수정 전후 차이·검토 결과를 보고해줘.
코드·테스트·README는 수정하지 말고 커밋하지 마.
```
