# JWT TODO API

Spring Boot와 SQLite로 구현한 사용자별 TODO API입니다. JWT 인증을 사용하며, 사용자는 본인의 TODO만 생성·조회·수정·삭제할 수 있습니다.

## 프로젝트에서 중점적으로 다룬 것

이 프로젝트는 API 구현과 함께 AI(Codex)를 개발 과정에 활용하고, 그 결과를 사람이 어떻게 검토·검증할지에 중점을 두었습니다.

- 요구사항과 구현에 필요한 결정을 문서로 구분했습니다.
- 기능을 작은 단계로 나누고 구현과 테스트를 검토한 뒤 커밋했습니다.
- 실제 SQLite를 사용하는 통합 테스트로 인증, 소유권, 데이터 저장을 검증했습니다.
- `./gradlew clean test`로 전체 테스트가 통과하는지 확인했습니다.

자세한 과정은 [구현 계획](docs/implementation-plan.md), [작업 기록](docs/work-log.md), [사용한 프롬프트](prompts/used_prompts.md)에서 볼 수 있습니다.

## 기술 스택

- Amazon Corretto 17, Spring Boot 3.5.16, Gradle Wrapper 8.14.3
- Spring Web, Spring Security, Spring Data JPA, JUnit 5
- SQLite JDBC 3.54.1.0, Hibernate Community Dialects (Spring Boot 관리 버전)
- JJWT 0.13.0 (HS256 접근 토큰)

## 준비와 실행

아래 설치·실행 명령은 **macOS의 터미널(zsh/bash) 기준**입니다. 처음 실행할 때는 설치 도구와 Gradle 의존성을 다운로드할 네트워크 연결이 필요하며, 프로젝트 디렉터리에 파일을 쓸 수 있어야 합니다. 별도 SQLite 서버는 필요하지 않습니다.

먼저 Homebrew가 없다면 [Homebrew 공식 설치 안내](https://brew.sh/)에 나온 명령으로 설치합니다. 이미 `brew --version`이 동작한다면 이 단계는 건너뜁니다. 설치가 끝나면 Apple Silicon과 Intel Mac 중 해당하는 Homebrew 경로를 현재 터미널에 적용합니다.

```bash
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
if [ -x /opt/homebrew/bin/brew ]; then
  eval "$(/opt/homebrew/bin/brew shellenv)"
else
  eval "$(/usr/local/bin/brew shellenv)"
fi
brew --version
```

다음으로 [Amazon Corretto 17](https://formulae.brew.sh/cask/corretto%4017)을 설치하고 현재 터미널에서 Java 17을 선택합니다. 이미 설치돼 있다면 설치 명령은 건너뛸 수 있습니다. 다른 Java 버전이 기본값이어도 `JAVA_HOME`과 `PATH`를 설정하면 이 터미널에서는 Java 17을 사용합니다.

```bash
brew install --cask corretto@17
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
export PATH="$JAVA_HOME/bin:$PATH"
java -version
./gradlew -version
```

두 버전 확인 결과에서 Java 17과 Amazon Corretto가 선택됐는지 확인합니다. 다른 Java 17 배포판이 선택된다면 Homebrew가 설치한 Corretto 17을 직접 지정하고 다시 확인합니다.

```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/amazon-corretto-17.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
java -version
./gradlew -version
```

프로젝트 루트에서 JWT 서명 키를 준비하고 앱을 실행합니다.

```bash
export JWT_SECRET="$(openssl rand -base64 32)"
./gradlew bootRun
```

`JWT_SECRET`은 Base64로 인코딩한 **32바이트 이상의 난수 키**입니다. 위 명령은 32바이트 키를 생성해 현재 셸에 설정합니다. 키가 없거나 Base64 형식·최소 길이가 잘못되면 애플리케이션 시작이 실패합니다. 실제 키를 소스 파일이나 Git 기록에 넣지 마세요.

기본 주소는 `http://localhost:8080`입니다. 시작할 때 프로젝트 루트의 `data/` 디렉터리가 없으면 생성하고, SQLite 파일 `data/todo.db`에 연결합니다. 파일이 없으면 새로 만들고 JPA/Hibernate의 `ddl-auto: update` 설정으로 테이블을 자동 생성합니다. SQL을 직접 실행할 필요가 없으며, 재시작 후에도 파일의 데이터는 유지됩니다.

## 로그 확인

`./gradlew bootRun`을 실행한 터미널에서 요청 로그를 확인할 수 있습니다. 요청마다 `request at=... method=... path=... status=... durationMs=...` 형식의 요약이 한 줄 남습니다. `at`은 요청 시각, `status`는 HTTP 상태, `durationMs`는 처리 시간(밀리초)입니다. `path`에는 쿼리 문자열이 포함되지 않습니다.

인증 실패와 일반 API 오류에는 `handled request error status=... code=...` 형식으로 상태와 고정된 오류 분류가 기록됩니다. 처리되지 않은 오류에는 `unhandled request error type=... origin=...` 형식으로 예외 종류와 발생 위치가 기록됩니다. 오류를 확인할 때는 같은 요청의 요약 로그와 오류 로그를 함께 보세요.

이 프로젝트에서 추가한 로그에는 요청·응답 본문, 쿼리 문자열, 헤더, 비밀번호, JWT, JWT 서명 키와 예외 메시지를 기록하지 않습니다.

## API

인증이 필요한 요청에는 `Authorization: Bearer <token>` 헤더를 보냅니다. 로그인 응답은 `{ "access_token": "..." }` 형식입니다.

| 메서드 | 경로 | 동작 | 인증 |
| --- | --- | --- | --- |
| POST | `/users/signup` | 회원가입 | 불필요 |
| POST | `/users/login` | 로그인·접근 토큰 발급 | 불필요 |
| GET | `/users/me` | 내 정보 조회 | 필요 |
| POST | `/users/me/verify-password` | 현재 비밀번호 확인 | 필요 |
| PUT | `/users/me` | 비밀번호 외 회원정보 수정 | 필요 |
| PUT | `/users/me/password` | 비밀번호 변경 | 필요 |
| DELETE | `/users/me` | 회원 탈퇴 | 필요 |
| POST | `/todos` | 내 TODO 생성 | 필요 |
| GET | `/todos` | 내 TODO 목록 조회 | 필요 |
| GET | `/todos/search?keyword=` | 내 TODO 제목 검색 | 필요 |
| GET | `/todos/{id}` | 내 TODO 단건 조회 | 필요 |
| PUT | `/todos/{id}` | 내 TODO 수정 | 필요 |
| DELETE | `/todos/{id}` | 내 TODO 삭제 | 필요 |

## API 호출 예시

앱을 실행한 상태에서 다른 터미널로 다음 명령을 순서대로 하나씩 실행합니다. `alice`가 이미 가입되어 있다면 다른 사용자명을 사용하세요.

### 1. 회원가입

```bash
curl -i -X POST http://localhost:8080/users/signup \
  -H 'Content-Type: application/json' \
  -d '{"username":"alice","password":"example-password"}'
```

성공하면 HTTP 201과 사용자 `id`, `username`이 반환됩니다.

### 2. 로그인

```bash
curl -i -X POST http://localhost:8080/users/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"alice","password":"example-password"}'
```

응답의 `access_token` 값을 복사해 아래 명령의 따옴표 안에 넣습니다. `TOKEN`은 설명 문구가 아닌 **실제 발급된 토큰**으로 설정해야 합니다.

```bash
TOKEN='실제_로그인_응답의_access_token_값'
```

### 3. 내 정보 조회

```bash
curl -i http://localhost:8080/users/me \
  -H "Authorization: Bearer $TOKEN"
```

### 4. TODO 생성

```bash
curl -i -X POST http://localhost:8080/todos \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"title":"첫 번째 할 일"}'
```

응답의 `id`가 예를 들어 `7`이라면 다음처럼 **실제 숫자**를 설정합니다. `TODO_ID=생성된_ID`를 그대로 입력하지 마세요.

```bash
TODO_ID=7
```

### 5. TODO 목록 조회

```bash
curl -i http://localhost:8080/todos \
  -H "Authorization: Bearer $TOKEN"
```

### 6. TODO 제목 검색

```bash
curl -i -G http://localhost:8080/todos/search \
  -H "Authorization: Bearer $TOKEN" \
  --data-urlencode 'keyword=첫 번째'
```

본인 TODO 중 제목에 검색어가 포함된 항목을 ID 오름차순으로 반환합니다. 검색어의 앞뒤 공백은 제거하고, 영문 대소문자를 구분하며 `%`와 `_`는 일반 문자로 검색합니다. 결과가 없으면 `[]`이고, 검색어 누락·빈 값·공백만 있는 값은 HTTP 400과 `message` 응답입니다.

### 7. TODO 단건 조회

```bash
curl -i "http://localhost:8080/todos/$TODO_ID" \
  -H "Authorization: Bearer $TOKEN"
```

### 8. TODO 수정

```bash
curl -i -X PUT "http://localhost:8080/todos/$TODO_ID" \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"title":"수정한 할 일"}'
```

### 9. TODO 삭제

```bash
curl -i -X DELETE "http://localhost:8080/todos/$TODO_ID" \
  -H "Authorization: Bearer $TOKEN"
```

### 10. 현재 비밀번호 확인

회원정보 변경 화면에 들어가기 전 현재 비밀번호를 확인하는 요청입니다. 성공하면 본문 없는 HTTP 204를 반환합니다. 이 확인 결과가 이후 수정 요청의 권한이 되지는 않습니다.

```bash
curl -i -X POST http://localhost:8080/users/me/verify-password \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"password":"example-password"}'
```

비밀번호가 틀리거나 입력이 잘못되면 HTTP 400과 `message` 응답입니다.

### 11. 비밀번호 외 회원정보 수정

현재 수정 가능한 항목은 `username`입니다. 사전 확인 API를 호출했더라도 이 요청에 `currentPassword`를 보내 다시 검증해야 합니다.

```bash
curl -i -X PUT http://localhost:8080/users/me \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"currentPassword":"example-password","username":"alice-updated"}'
```

성공하면 HTTP 200과 `id`, 변경된 `username`이 반환됩니다. 현재 비밀번호·입력 오류는 HTTP 400, 다른 사용자와 중복된 이름은 409이며 오류 응답에는 `message`가 있습니다. 변경 대상 필드를 생략하면 기존 값을 유지하고, 명시적 `null` 또는 변경 대상이 없는 요청은 400입니다. 기존 토큰은 원래 만료 시각까지 유효합니다.

### 12. 비밀번호 변경

```bash
curl -i -X PUT http://localhost:8080/users/me/password \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"currentPassword":"example-password","newPassword":"new-example-password","confirmNewPassword":"new-example-password"}'
```

성공하면 본문 없는 HTTP 204를 반환합니다. 현재 비밀번호가 틀리거나 새 비밀번호와 확인값이 다르거나 필수 입력이 잘못되면 HTTP 400과 `message` 응답입니다. 새 비밀번호는 앞뒤 공백을 제거하지 않고 해시로 저장하며, 변경 전 토큰도 원래 만료 시각까지 유효합니다.

### 13. 회원 탈퇴

탈퇴는 계정과 본인 TODO를 삭제하며 복구할 수 없으므로 다른 인증 요청을 확인한 뒤 마지막에 실행합니다.

```bash
curl -i -X DELETE http://localhost:8080/users/me \
  -H "Authorization: Bearer $TOKEN"
```

성공하면 본문 없는 HTTP 204를 반환합니다. 탈퇴 직후 기존 토큰으로 인증 필수 API를 요청하면 토큰의 남은 유효 시간과 관계없이 HTTP 401과 `message` 응답입니다. 위 인증 필수 API에서 토큰이 없거나 잘못된 경우에도 401과 `message` 응답을 반환합니다.

## 테스트

프로젝트 루트에서 실행합니다. 통합 테스트는 실행용 `data/todo.db`와 분리된 임시 SQLite DB와 테스트 전용 JWT 키를 사용합니다.

```bash
./gradlew test
```
