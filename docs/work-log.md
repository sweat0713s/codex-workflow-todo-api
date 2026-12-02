# 작업 기록

## 00. 과제 진행 방식 협의

### 논의 목적과 경위

- 과제를 어떤 순서로 진행하고 무엇을 어떤 형식으로 기록할지 논의했다.
- 실제로는 요구사항 문서 작성과 대화에서의 요구사항 분석을 먼저 진행한 뒤, 이후 작업의 진행·기록 방식을 협의했다.
- 이 항목은 진행 방식을 설명하기 위해 첫 항목으로 배치했다.

### 합의한 진행 순서

1. 요구사항 정리
2. 요구사항 분석 및 미정 사항 결정
3. 최소한의 기술 설계
4. 구현
5. 테스트 및 실행 방법 확인

### 작업 방식

- 간단한 과제에 필요한 수준으로 진행하고 과도한 설계와 기능 추가를 피한다.
- 제안한 내용, 확정한 내용, 실제 수행한 내용을 구분한다.
- 코드 작성은 구현 단계부터 진행한다. 현재는 코드와 기술 설계 문서를 작성하지 않는다.

### 기록 방식

- 이 파일에는 단계별 요청, 논의 요약, 결정 사항, 수행 결과, 미정 사항을 기록한다.
- 별도의 결정 문서 없이 이 파일에 결정 사항과 이유를 함께 남긴다.
- 대화 전체나 답변 전체를 복사하지 않고 논의 요약과 최종 합의를 남긴다.
- [사용한 프롬프트 기록](../prompts/used_prompts.md)에는 사용자가 기록을 요청한 프롬프트 원문을 남긴다.
- 순번과 제목을 사용한다.
- 작업 단계 번호와 프롬프트 번호는 별도로 관리한다. 한 작업 단계에 여러 프롬프트를 연결할 수 있다.
- 관련 프롬프트 번호와 산출물 경로를 연결한다.
- 논의 중인 후보는 미정으로 표시하고, 합의한 뒤 확정 사항으로 기록한다.

### 수행 결과

- 이 작업 기록을 작성했다.
- 기존 프롬프트 기록에 P 번호를 적용하고, 진행·기록 방식 협의에 사용한 프롬프트를 추가했다.
- 기존 산출물: [확정 요구사항](requirements.md), [사용한 프롬프트 기록](../prompts/used_prompts.md).

### 미정 사항

- 사용자·TODO 필드, 요청·응답 형식, 인증 및 오류 처리의 세부 정책은 아직 확정하지 않았다.
- 앞선 분석에서 제시한 권장 기본값은 제안이며 확정 요구사항이 아니다.

### 관련 프롬프트

- [P002~P004. 진행·기록 방식 협의](../prompts/used_prompts.md#p002-협업-과정의-기록-방식-논의)

## 01. 최소 구현을 위한 결정 사항 정리

### 요청 및 목적

- requirements.md를 과제의 전체 범위로 삼아, 구현에 반드시 필요하지만 명시되지 않은 결정 사항만 정리하도록 요청했다.
- 각 항목을 결정할 내용, 최소 구현 제안, 상태로 구분하고 모든 제안을 미정으로 표시하도록 했다.
- 기존 요구사항 반복과 선택 기능 추가를 피하고, 기술 설계 및 구현 세부 사항은 이후로 미루도록 했다.

### 수행 결과 및 산출물

- [requirement-decisions.md](requirement-decisions.md)를 수정했다.
- 사용자 정보, TODO 정보, 입력·수정 규칙, 인증 동작, 소유권 오류, 성공 응답, 오류 응답의 7개 항목을 표로 정리했다.
- 기술 설계와 구현 세부 사항을 제외했다.
- 코드 작성이나 실행 테스트는 수행하지 않았다.

### 미정 사항

- D01~D07은 모두 제안이며 미정이다. 사용자 검토 및 확정은 아직 이루어지지 않았다.

### 관련 프롬프트

- [P002. 최소 구현을 위한 결정 문서 작성](../prompts/used_prompts.md#p002-최소-구현을-위한-결정-문서-작성)

## 02. 요구사항 관련 결정 확정

### 요청 및 사용자 검토

- 사용자가 requirement-decisions.md를 확인하고 모든 제안을 확정하도록 요청했다.
- 결정 문서 반영과 함께 작업 기록 및 프롬프트 기록을 요청했다.

### 결정 사항 및 수행 결과

- D01~D07을 제안 내용 그대로 확정했다.
- [requirement-decisions.md](requirement-decisions.md)의 상태를 모두 확정으로 변경하고, 문서 설명과 표 제목에 확정 상태를 반영했다.
- 기술 설계와 구현 세부 사항은 이후 단계에서 정한다.
- 이번 작업은 문서 반영이며, 코드 작성이나 실행 테스트는 수행하지 않았다.

### 관련 프롬프트

- [P003. 요구사항 관련 결정 확정](../prompts/used_prompts.md#p003-요구사항-관련-결정-확정)

## 03. 기술 설계 예시 검토 준비

### 요청 및 목적

- requirements.md와 requirement-decisions.md를 기반으로 구현에 참고할 수 있는 상세 기술 설계 예시를 요청했다.
- 프로젝트 구조, 데이터 모델, SQLite, API, 인증·소유권, 트랜잭션·예외, 테스트, README 실행 안내, 완료 확인 항목을 포함하도록 했다.
- 확정 사항과 새 기술 제안을 구분하고, 기능 추가와 과도한 설계를 피하도록 했다.

### 수행 결과

- 두 기준 문서를 읽고 하나의 Markdown 코드 블록으로 기술 설계 예시를 제시했다.
- D01~D07의 동작을 유지하고 JWT, 패키지 구성, 테이블 매핑 등 기술 선택은 제안으로 표시했다.
- technical-design.md 파일과 구현 코드는 작성하지 않았다.

### 미정 사항

- 예시에 포함된 새로운 기술 선택은 사용자 검토 전이며 확정되지 않았다.

### 관련 프롬프트

- [P004. 상세 기술 설계 예시 요청](../prompts/used_prompts.md#p004-상세-기술-설계-예시-요청)

## 04. DB 경로와 사용자명 처리 제안 수정

### 요청 및 목적

- T05의 DB 경로를 data/todo.db로 변경하도록 요청했다.
- T08의 사용자명은 앞뒤 공백을 제거하고, 비밀번호는 입력값 그대로 처리하도록 요청했다.
- 확정 요구사항과 충돌 여부를 확인하고, 수정한 제안은 확정하지 않도록 했다.

### 수행 결과 및 산출물

- 확정 요구사항과 충돌하지 않음을 확인했다.
- [technical-design.md](technical-design.md)의 본문과 T05·T08 표를 수정했다.
- DB 경로와 JDBC URL을 data/todo.db 기준으로 맞추고, 시작 시 data 디렉터리가 없으면 생성하도록 설계에 반영했다.
- 가입·로그인에서 사용자명 앞뒤 공백을 제거한 값을 검증·중복 확인·저장·조회·응답에 사용하도록 정리했다.
- 비밀번호는 변환 없이 해시 생성·비교에 사용하며, 기존 필수값 및 공백만 있는 값 검증은 유지했다.
- 관련 README 실행 안내와 테스트 DB 분리 설명의 경로도 일치시켰다.
- 구현과 실행 테스트는 수행하지 않았다.

### 미정 사항

- T05·T08은 수정된 제안이며 상태는 검토 전으로 유지했다.

### 관련 프롬프트

- [P005. DB 경로와 사용자명 처리 제안 수정](../prompts/used_prompts.md#p005-db-경로와-사용자명-처리-제안-수정)

## 05. 기술 설계 채택과 세부 선택 제안

### 요청 및 목적

- technical-design.md의 T01~T21을 현재 내용대로 채택하고 문서에 확정 상태를 반영하도록 요청했다.
- 사용 중인 Amazon Corretto 17을 기준으로 U01의 나머지 환경·의존성 버전과 U02~U06의 구체적인 값 및 이유를 제안하도록 요청했다.
- 구현은 시작하지 않도록 했다.

### 수행 결과 및 산출물

- [technical-design.md](technical-design.md)의 T01~T21 상태를 모두 채택으로 변경하고 본문의 상태 표시를 맞췄다.
- JWT 관련 T11~T13은 JWT 채택 시 적용하는 조건부 설계이며, JWT 사용 여부 자체는 아직 정하지 않았음을 명시했다.
- U01~U06의 후보 값과 선택 이유를 대화에서 제시했다. 이 값들은 미확정이며 기술 설계 문서의 U 항목에는 반영하지 않았다.
- 구현과 실행 테스트는 수행하지 않았다.

### 제안한 U 항목의 미확정 값

| 항목 | 제안 |
| --- | --- |
| U01 | Amazon Corretto 17, Spring Boot 3.5.16, Gradle Wrapper 8.14.3, SQLite JDBC 3.54.1.0; Hibernate·JUnit5는 Spring Boot 관리 버전 |
| U02 | Spring Security `Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8()` |
| U03 | JWT 사용 시 JJWT 0.13.0의 `jjwt-api`, `jjwt-impl`, `jjwt-jackson` |
| U04 | JWT 사용 시 Base64로 인코딩한 32바이트 난수 키를 `JWT_SECRET` 환경변수로 주입, HS256에 사용 |
| U05 | 사용자·TODO의 `Long` ID에 `GenerationType.IDENTITY` 사용 |
| U06 | HikariCP 연결 초기화 설정으로 `PRAGMA foreign_keys=ON` 적용 |

### 미정 사항

- U01~U06의 세부 값과 JWT 사용 여부는 아직 확정되지 않았다.

### 관련 프롬프트

- [P006. 기술 설계 채택과 세부 선택 제안](../prompts/used_prompts.md#p006-기술-설계-채택과-세부-선택-제안)

## 06. U01~U06과 JWT 사용 확정

### 요청 및 결정

- 사용자가 technical-design.md의 U01~U06을 직전 제안의 값과 이유대로 확정했다.
- JWT 사용도 명시적으로 확정했다.
- 기존 요구사항과 T01~T21의 내용을 유지하고 구현은 시작하지 않도록 요청했다.

### 수행 결과 및 산출물

- [technical-design.md](technical-design.md)의 U01~U06을 확정 상태로 갱신하고 각 선택 이유를 기록했다.
- 본문의 실행 환경, 비밀번호 인코더, JWT 라이브러리·키, JPA ID 생성, SQLite 외래 키 설정, README 안내를 확정 내용에 맞췄다.
- JWT 사용 확정에 따라 기존 T11~T13의 JWT 관련 설계가 적용됨을 명시했다.
- 구현과 실행 테스트는 수행하지 않았다.

### 관련 프롬프트

- [P007. U01~U06과 JWT 사용 확정](../prompts/used_prompts.md#p007-u01u06과-jwt-사용-확정)

## 07. Task별 구현 계획 작성

### 요청 및 목적

- requirements.md, requirement-decisions.md, technical-design.md를 기준으로 implementation-plan.md를 작성하도록 요청했다.
- 기술 설계의 세부 내용을 반복하지 않고, 작업 순서와 완료 여부를 확인할 수 있는 문서를 원했다.
- 계획 개요와 여섯 Task의 목적, 관련 문서, 선행 Task, 예상 변경 파일, 구현 체크리스트, 테스트, 완료 조건, 검증 명령을 지정했다.

### 수행 결과 및 산출물

- [implementation-plan.md](implementation-plan.md)를 요청한 형식으로 정리했다.
- 프로젝트 구성 → SQLite·데이터 모델 → 사용자 API·인증 → TODO API·소유권 → 통합 테스트 → README·새 DB 실행 검증 순서로 구성했다.
- 기술 스택의 세부값과 API·테이블 규칙은 확정 문서를 참조하도록 했다.
- 구현 코드와 실행 테스트는 수행하지 않았다.

### 관련 프롬프트

- [P008. Task별 구현 계획 작성](../prompts/used_prompts.md#p008-task별-구현-계획-작성)

## 08. 구현 계획 검토 및 보완

### 요청 및 목적

- 구현 계획의 Task 크기, 의존 순서, 요구사항 누락·추가 여부를 검토했다.
- 기능별 테스트, 객관적인 완료 조건, SQLite 자동 테이블 생성, TODO 소유권, README 실행 검증을 확인했다.

### 수행 결과 및 산출물

- 발견한 문제를 먼저 정리한 뒤 실제 문제가 있는 부분을 [implementation-plan.md](implementation-plan.md)에 반영했다.
- 아직 구현은 시작하지 않았다.

### 관련 프롬프트

- [P009. 구현 계획 검토](../prompts/used_prompts.md#p009-구현-계획-검토)

## 09. 사용자·TODO Task 크기 조정

### 요청 및 목적

- 회원가입·로그인·인증이 묶인 Task와 TODO API가 묶인 Task의 크기를 재검토했다.

### 수행 결과 및 산출물

- [implementation-plan.md](implementation-plan.md)의 큰 Task를 더 작은 작업 단위로 나눴다.
- 후속 Task의 번호와 선행 관계를 조정했다.
- 아직 구현은 시작하지 않았다.

### 관련 프롬프트

- [P010. Task 3·4 크기 재검토](../prompts/used_prompts.md#p010-task-34-크기-재검토)

## 10. 기능별 구현·테스트 Task로 재구성

### 요청 및 목적

- 각 기능의 구현과 해당 기능의 테스트를 하나의 Task로 묶도록 요청했다.

### 수행 결과 및 산출물

- [implementation-plan.md](implementation-plan.md)를 회원가입, 로그인, Bearer 인증, 내 정보 조회와 TODO 5개 API의 기능별 Task로 나눴다.
- 필수 시나리오 전체 확인과 README·새 DB 실행 검증을 마지막에 배치했다.
- 총 13개 Task의 선행 관계와 완료 조건을 맞췄다.
- 아직 구현은 시작하지 않았다.

### 관련 프롬프트

- [P011. 기능별 구현·테스트 Task 재구성](../prompts/used_prompts.md#p011-기능별-구현테스트-task-재구성)

## 11. Task 1 프로젝트와 빌드 환경 구성

### 요청 및 목적

- [implementation-plan.md](implementation-plan.md)의 Task 1만 구현하고 완료 조건을 검증하도록 요청했다.
- 검증 결과 보고 후 멈추고 다음 Task는 시작하지 않도록 했다.

### 수행 결과 및 산출물

- `settings.gradle.kts`, `build.gradle.kts`에 Spring Boot 3.5.16, Java Toolchain 17과 확정한 의존성을 설정했다.
- Gradle Wrapper 8.14.3의 실행 스크립트, 설정 파일, JAR을 프로젝트에 포함했다.
- `TodoApplication.java`, 기본 `application.yml`, `.gitignore`를 추가했다.
- [implementation-plan.md](implementation-plan.md)의 Task 1 체크리스트를 완료로 표시했다.
- Corretto 17 환경에서 `./gradlew compileJava`를 실행해 `BUILD SUCCESSFUL`을 확인했다.
- Task 2 이후의 SQLite 설정, 데이터 모델, API 구현은 시작하지 않았다.

### 관련 프롬프트

- [P012. Task 1 구현과 검증](../prompts/used_prompts.md#p012-task-1-구현과-검증)

## 12. Git Workflow와 제외 파일 초안

### 요청 및 목적

- JWT TODO API 프로젝트의 공통 Git 작업 규칙과 제외 파일 설정 초안을 요청했다.
- 브랜치, 변경 검토, 한글 Conventional Commits 메시지, 병합 및 커밋 제외 대상을 간단한 과제에 맞게 정리했다.

### 수행 결과 및 산출물

- `docs/git-workflow.md`와 `.gitignore`의 초안을 대화에서 제시했다.

### 관련 프롬프트

- [P013. Git Workflow와 제외 파일 초안](../prompts/used_prompts.md#p013-git-workflow와-제외-파일-초안)

## 13. Git Workflow와 제외 파일 첫 커밋

### 요청 및 목적

- 앞서 검토한 Git Workflow와 `.gitignore` 초안을 확정하고 두 파일을 첫 커밋으로 진행하도록 요청했다.
- 작업 결과와 요청 프롬프트를 각각 기록하도록 요청했다.

### 수행 결과 및 산출물

- [git-workflow.md](git-workflow.md)와 `.gitignore` 두 파일만 스테이징된 것을 확인했다.
- `git diff --cached --check`에서 문제가 없음을 확인했다.
- Corretto 17에서 `./gradlew test`가 성공했다. 테스트 소스는 아직 없어 Gradle은 `test NO-SOURCE`로 보고했다.
- `build/project-setup` 브랜치에 첫 커밋 `14786dc` (`docs: Git 작업 규칙과 제외 파일 설정`)을 생성했다.
- 다른 문서와 Task 1 파일은 커밋에 포함하지 않았다.

### 관련 프롬프트

- [P014. Git Workflow와 제외 파일 확정·첫 커밋](../prompts/used_prompts.md#p014-git-workflow와-제외-파일-확정첫-커밋)

## 14. Task 1 작업 커밋

### 요청 및 목적

- Task 1의 빌드 파일과 요구사항·설계·구현 계획 문서, 작업·프롬프트 기록을 하나의 커밋에 포함하도록 요청했다.

### 수행 결과 및 산출물

- Spring Boot 빌드 설정, Gradle Wrapper, 애플리케이션 진입점과 관련 문서·기록을 함께 커밋했다.
- Corretto 17에서 `./gradlew compileJava test`가 성공했다. 테스트 소스는 아직 없어 Gradle은 `test NO-SOURCE`로 보고했다.
- Git 제외 파일과 민감 정보가 커밋에 포함되지 않았음을 확인했다.

### 관련 프롬프트

- [P015. Task 1 작업과 문서 일괄 커밋](../prompts/used_prompts.md#p015-task-1-작업과-문서-일괄-커밋)

## 15. main 반영 준비와 검증

### 요청 및 목적

- Git Workflow에 따라 `build/project-setup`의 변경과 테스트 결과를 확인한 뒤 `main`에 반영하도록 요청했다.

### 수행 결과 및 산출물

- `build/project-setup`의 작업 트리가 깨끗하고 Git 제외 파일이 추적되지 않음을 확인했다.
- Corretto 17에서 `./gradlew test`가 성공했다. 테스트 소스는 아직 없어 `test NO-SOURCE`로 보고됐다.
- `main`에 반영할 요청과 검증 결과를 작업 브랜치의 기록에 포함했다.

### 관련 프롬프트

- [P016. 프로젝트 초기 변경의 main 반영](../prompts/used_prompts.md#p016-프로젝트-초기-변경의-main-반영)

## 16. Task 2 SQLite와 JPA 모델 구성

### 요청 및 목적

- `main`에서 Task 2용 브랜치를 만들고 SQLite 연결, 사용자·TODO 모델 및 자동 테이블 생성을 구현하도록 요청했다.
- 빈 SQLite DB에서 JPA 저장·조회와 ID·제약·외래 키를 검증하고 Task 3은 시작하지 않도록 했다.

### 수행 결과 및 산출물

- `feature/sqlite-jpa-model` 브랜치에서 `data/todo.db`, SQLite dialect, `ddl-auto: update`, 연결별 외래 키 활성화를 설정했다.
- `users`와 `todos`의 JPA Entity·Repository, DB 디렉터리 생성 처리를 추가했다.
- 임시 SQLite 파일로 테이블 자동 생성, JPA 저장·조회, 자동 ID, PK·NOT NULL·UNIQUE·FK 제약, 연결별 외래 키 활성화를 검증했다.
- 처음에는 SQLite의 `ddl-auto: update`가 FK를 생성하지 않아 테스트가 실패했다. `user_id` 컬럼 정의에 FK 참조를 포함한 후 실제 생성 스키마와 FK 위반을 확인했다.
- `./gradlew test`에서 통합 테스트 4개가 모두 통과했다.
- Task 3, 커밋, 병합은 진행하지 않았다.

### 관련 프롬프트

- [P017. Task 2 구현과 검증](../prompts/used_prompts.md#p017-task-2-구현과-검증)

## 17. Task 2 변경 커밋과 main 병합

### 요청 및 목적

- Git Workflow에 따라 `feature/sqlite-jpa-model`의 Task 2 변경을 검토·커밋하고 `main`에 병합하도록 요청했다.

### 수행 결과 및 산출물

- 코드·테스트·기록의 변경 범위를 확인하고 [implementation-plan.md](implementation-plan.md)의 Task 2 체크리스트를 완료로 표시했다.
- SQLite DB 파일, 빌드 결과물, 로컬 환경 파일이 Git 제외 대상임을 확인했다.
- 작업 브랜치에서 `./gradlew test`가 성공했고, Task 2 변경을 한글 Conventional Commits 메시지로 커밋했다.
- `main`에 병합한 후 `./gradlew test`를 다시 실행했다.
- Task 3은 시작하지 않았다.

### 관련 프롬프트

- [P018. Task 2 변경 커밋과 main 병합](../prompts/used_prompts.md#p018-task-2-변경-커밋과-main-병합)

## 18. Task 3 회원가입 구현·테스트와 main 반영

### 요청 및 목적

- [implementation-plan.md](implementation-plan.md)의 Task 3 회원가입 API와 테스트를 구현했다.
- 구현 단계를 의미별로 나누고 구현·테스트·완료 표시를 각각 별도 커밋으로 남기도록 요청했다.

### 수행 결과 및 산출물

- 보안·오류 응답 기반, 입력 검증·저장, HTTP 엔드포인트를 세 구현 커밋으로 분리했다.
- 정상 가입, 중복 사용자명, 잘못된 입력, 비밀번호 해시 저장을 회원가입 통합 테스트로 확인하고 별도 테스트 커밋으로 남겼다.
- 구현 계획의 Task 3 완료 표시를 문서 커밋으로 분리했다.
- `./gradlew test --rerun-tasks`에서 기존 SQLite 테스트 4개와 회원가입 테스트 3개가 모두 통과했다.
- 작업·프롬프트 기록을 작업 브랜치에서 별도 커밋으로 남긴 뒤 `main`에 병합했다.
- Task 4는 시작하지 않았다.

### 관련 프롬프트

- [P019. Task 3 단계별 구현·테스트와 main 반영](../prompts/used_prompts.md#p019-task-3-단계별-구현테스트와-main-반영)

## 19. Task 4 로그인 구현·테스트와 main 반영

### 요청 및 목적

- [implementation-plan.md](implementation-plan.md)의 Task 4 로그인 API와 테스트를 구현하도록 요청했다.
- 구현을 의미 있는 단계로 나누고 테스트와 계획 완료 표시를 각각 별도 커밋으로 남기도록 했다.

### 수행 결과 및 산출물

- 로그인 입력·오류 처리 기반, JWT 서명 키 검증·발급, 비밀번호 검증·HTTP 엔드포인트를 세 구현 커밋으로 분리했다.
- 가입 후 로그인 성공과 `access_token` 발급, JWT의 사용자 ID·HS256·1시간 만료, 잘못된 자격 증명 401 및 잘못된 입력 400을 통합 테스트로 검증하고 별도 커밋으로 남겼다.
- 기존 통합 테스트에도 테스트 전용 JWT 키를 설정하고 [implementation-plan.md](implementation-plan.md)의 Task 4 완료 표시를 별도 문서 커밋으로 남겼다.
- Amazon Corretto 17에서 `./gradlew test --rerun-tasks`를 실행해 전체 테스트 10개가 통과했다.
- 작업·프롬프트 기록을 병합 단계에 추가하고 `main`에 반영했다. Task 5는 시작하지 않았다.

### 관련 프롬프트

- [P020. Task 4 로그인 구현·테스트와 main 반영](../prompts/used_prompts.md#p020-task-4-로그인-구현테스트와-main-반영)

## 20. Task 5 Bearer 인증 작업 계획 검토

### 요청 및 목적

- [implementation-plan.md](implementation-plan.md)의 Task 5를 구현하기 전에 단계별 작업과 이유를 설명하도록 요청했다.
- 각 단계의 변경 범위, 개발자 확인 항목, 완료 조건과 커밋 단위를 구분하도록 했다.

### 논의 결과

- 확정된 동작과 새로 제안하는 구현 방법을 구분했다.
- JWT 검증, Bearer 요청 인증, JSON 401 응답, 통합 테스트, 완료 확인 순서로 계획을 제안했다.
- `/users/me` 구현 전에 인증 사용자 정보 전달을 확인하기 위해 테스트 전용 보호 경로를 사용하는 방법을 제안했다.
- 계획과 이유만 제시했으며 브랜치 생성, 구현, 테스트 실행, 커밋은 하지 않았다.

### 제안한 단계별 계획

문서에서 확정된 범위는 **HS256 JWT의 서명·만료·필수 클레임과 사용자 존재 확인**, `Authorization: Bearer <token>` 인증, 인증 실패 시 `message` 필드가 있는 JSON 401이다. 아래의 클래스 분리, 인증 정보 형태, 테스트 전용 경로는 이를 구현하기 위한 **제안**이다. [Task 5 계획](implementation-plan.md)을 완료하기 전까지 `/users/me`는 만들지 않는다.

| 단계 | 작업과 이유 | 예상 변경 파일 | 개발자 확인·완료 조건 | 커밋 단위 |
| --- | --- | --- | --- | --- |
| 1. JWT 검증 | `main`에서 작업 브랜치를 만든 뒤, 발급 때 사용한 키로 서명을 검증한다. HS256만 허용하고 `sub`·`iat`·`exp`, 만료, 사용자 존재 여부를 확인한다. 토큰 자체의 유효성을 HTTP 처리와 분리하기 위해서다. | `auth/`의 JWT 검증기와 검증 실패 예외 | 다른 알고리즘·누락된 클레임·없는 사용자를 통과시키지 않는지 코드 확인. 컴파일 성공 | 검증기 구현 1개 |
| 2. 요청 인증 | Bearer 헤더에서 토큰을 꺼내 검증기에 전달하고, 확인된 **사용자 ID**를 Spring Security 인증 정보에 넣는다. 이후 API가 비밀번호 해시를 담은 Entity 없이 사용자 ID를 사용할 수 있게 한다. | `auth/`의 인증 필터, `SecurityConfig` | 가입·로그인은 공개 상태이고 보호 경로에서만 인증 정보가 사용되는지 확인 | 필터·Security 연결 1개 |
| 3. 실패 응답 | 토큰 누락, 형식 오류, 검증 실패, 만료에 공통 JSON 401을 적용한다. 필터 단계의 오류는 Controller 예외 처리기만으로 처리되지 않으므로 인증 실패 처리기를 연결한다. | `auth/`의 인증 실패 처리, `SecurityConfig` | 리다이렉트·HTML·403 대신 401과 `message`가 반환되는지 확인 | 인증 오류 응답 1개 |
| 4. 통합 테스트 | 테스트에서만 등록한 보호 경로로 유효한 토큰의 사용자 ID 전달을 확인한다. 토큰 누락·잘못된 토큰·만료 토큰의 401도 검증한다. 만료 토큰은 테스트 키로 직접 만들어 대기 없이 검사한다. | `src/test/java/`의 인증 통합 테스트 | `./gradlew test` 통과. 테스트 전용 경로가 실제 API에 포함되지 않는지 확인 | 테스트 1개 |
| 5. 완료 확인 | Task 5의 구현·테스트 결과를 완료 조건과 대조하고 체크리스트를 갱신한다. 구현이 끝났다는 표시를 검증 결과에 근거해 남긴다. | `docs/implementation-plan.md` | 인증 사용자 정보 전달과 각 401 사례가 확인된 경우에만 완료 표시 | 문서 1개 |

각 구현 단계는 **AI 변경 → 개발자 검토 → 해당 단계 커밋** 순서로 진행한다. 계획 제시 당시 `main` 작업 트리는 깨끗했고, 브랜치나 파일은 변경하지 않았다.

### 관련 프롬프트

- [P021. Task 5 단계별 작업 계획 요청](../prompts/used_prompts.md#p021-task-5-단계별-작업-계획-요청)

## 이후 작업 기록 형식

새 단계는 아래 항목으로 추가하며, 해당 사항이 없는 항목은 생략한다.

- 순번과 작업 제목
- 요청 및 목적
- 논의 요약
- 결정 사항과 이유
- 수행 결과 및 산출물
- 미정 사항
- 관련 프롬프트
