# Memo Use Codex

Codex로 Jetpack Compose, Room, Hilt를 사용해 만든 Android 메모 앱입니다.  
Clean Architecture와 MVI 패턴을 적용해 UI, 상태 관리, 비즈니스 로직, 데이터 저장소의 책임을 분리했습니다.

## 주요 기능

- 메모 작성
- 메모 수정
- 메모 삭제
- 메모 고정 및 고정 해제
- 제목/내용 기반 메모 검색
- Room 기반 로컬 데이터 저장
- Snackbar를 통한 저장/삭제/고정 결과 안내

## 기술 스택

| 영역 | 사용 기술 |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose |
| Architecture | Clean Architecture, MVI |
| Local Database | Room |
| Dependency Injection | Hilt |
| Async / Reactive | Coroutine, Flow, StateFlow |
| Build | Gradle Version Catalog, KSP |

## 아키텍처 개요

이 프로젝트는 크게 `presentation`, `domain`, `data`, `di` 계층으로 나뉩니다.

```text
app/src/main/java/com/example/memoapp
├── data
│   ├── local          # Room Entity, DAO, Database
│   └── repository     # Repository 구현체
├── di                 # Hilt Module
├── domain
│   ├── model          # 핵심 도메인 모델
│   ├── repository     # Repository 인터페이스
│   └── usecase        # 비즈니스 유스케이스
└── presentation
    ├── mvi            # UiState, Intent, Effect
    ├── ui             # Compose 화면
    └── ui/components  # 재사용 UI 컴포넌트
```

의존성 방향은 다음과 같습니다.

```text
presentation -> domain <- data
        di -> data/domain/presentation 연결
```

`domain` 계층은 Android Framework나 Room에 의존하지 않고, 앱의 핵심 규칙과 모델을 담습니다.  
`data` 계층은 Room을 통해 실제 저장소를 구현하며, `presentation` 계층은 화면 상태와 사용자 액션을 관리합니다.

## MVI 구조

이 프로젝트의 MVI 구성은 `MemoContract.kt`에 모여 있습니다.

```kotlin
data class MemoUiState(...)
data class MemoEditorState(...)
sealed interface MemoIntent
sealed interface MemoEffect
```

각 역할은 다음과 같습니다.

| 구성요소 | 역할 |
| --- | --- |
| `MemoUiState` | 화면이 그릴 상태 |
| `MemoEditorState` | 메모 작성/수정 다이얼로그 상태 |
| `MemoIntent` | 사용자의 행동 |
| `MemoEffect` | Snackbar 같은 일회성 이벤트 |

전체 흐름은 아래와 같습니다.

```text
User Action
-> MemoIntent
-> MemoViewModel.onIntent()
-> UseCase
-> Repository
-> Room DAO
-> Flow emit
-> MemoUiState update
-> Compose recomposition
```

예를 들어 메모를 저장하면 다음 순서로 동작합니다.

```text
저장 버튼 클릭
-> MemoIntent.SaveMemoClicked
-> MemoViewModel.saveEditor()
-> UpsertMemoUseCase
-> RoomMemoRepository
-> MemoDao.upsertMemo()
-> Room Flow가 새 메모 목록 emit
-> MemoUiState.memos 갱신
-> Compose 화면 자동 갱신
```

## DI 구조

Hilt를 사용해 앱 전체 의존성을 주입합니다.

- `MemoApplication`: `@HiltAndroidApp`
- `MainActivity`: `@AndroidEntryPoint`
- `MemoViewModel`: `@HiltViewModel`
- `DatabaseModule`: Room Database와 DAO 제공
- `RepositoryModule`: `MemoRepository` 인터페이스와 `RoomMemoRepository` 연결
- `UseCaseModule`: ViewModel에서 사용할 UseCase 묶음 제공

## 주요 파일

| 파일 | 설명 |
| --- | --- |
| `MemoContract.kt` | MVI State, Intent, Effect 정의 |
| `MemoViewModel.kt` | Intent 처리, 상태 관리, UseCase 호출 |
| `MemoScreen.kt` | Compose 화면과 State 렌더링 |
| `MemoDao.kt` | Room 쿼리 정의 |
| `MemoDatabase.kt` | Room Database 설정 |
| `RoomMemoRepository.kt` | Data 계층 Repository 구현 |
| `MemoUseCases.kt` | 메모 관련 UseCase 묶음 |
| `DatabaseModule.kt` | Room 관련 Hilt 제공 모듈 |
| `RepositoryModule.kt` | Repository 바인딩 모듈 |


## 학습 포인트

이 프로젝트를 보면 다음 내용을 연습할 수 있습니다.

- Compose에서 `StateFlow`를 구독해 UI를 갱신하는 방식
- MVI에서 사용자 액션을 `Intent`로 표현하는 방식
- Room `Flow`를 통해 DB 변경을 자동으로 UI에 반영하는 방식
- Clean Architecture에서 Repository 인터페이스와 구현체를 분리하는 방식
- Hilt로 Database, Repository, UseCase, ViewModel 의존성을 연결하는 방식

