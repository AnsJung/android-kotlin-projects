# Memo Use Codex

**Android와 iOS에서 쓰는 로컬 메모 앱**입니다. 제목이나 본문으로 메모를 찾고, 자주 보는 메모는 목록 위에 고정할 수 있습니다. 작성한 메모는 각 기기의 Room 데이터베이스에 저장되어 앱을 다시 열어도 남습니다.

[Android 테스트 APK 다운로드](https://github.com/AnsJung/android-kotlin-projects/releases/download/memo-android-test-v1.0.0/MemoUseCodex-android-test.apk) · [테스트 릴리스와 SHA-256](https://github.com/AnsJung/android-kotlin-projects/releases/tag/memo-android-test-v1.0.0)

## 앱 화면

같은 예시 메모를 넣어 Android 에뮬레이터와 iPhone 시뮬레이터에서 캡처했습니다.

| Android 14 · Pixel 7 | iOS 26.4 · iPhone 17 |
| :---: | :---: |
| <img src="docs/screenshots/android.png" width="270" alt="Android 메모 목록. 검색창과 고정된 이번 주 할 일 카드가 보인다."> | <img src="docs/screenshots/ios.png" width="270" alt="iOS 메모 목록. Android와 같은 예시 메모와 고정 표시가 보인다."> |

## 주요 기능

| 기능 | 동작 |
| --- | --- |
| 작성·수정·삭제 | 제목이나 본문 중 하나만 입력해도 저장할 수 있습니다. |
| 검색 | 제목과 본문에서 검색어와 일치하는 메모를 찾습니다. |
| 고정·정렬 | 고정 메모를 먼저 보여주고, 같은 그룹 안에서는 최근 수정한 순서로 표시합니다. |
| 로컬 저장 | 앱을 다시 열어도 메모가 남습니다. 저장·삭제·고정 결과는 Snackbar로 안내합니다. |

## 기술 스택

| 영역 | 사용 기술 |
| --- | --- |
| 언어 · 코드 공유 | Kotlin, Kotlin Multiplatform |
| UI | Compose Multiplatform, SwiftUI(iOS 진입점) |
| 아키텍처 · 상태 관리 | Presentation / Domain / Data, MVI |
| 로컬 데이터베이스 | Room, SQLite |
| 의존성 주입 | Hilt(Android) |
| 비동기 · 데이터 흐름 | Coroutines, Flow, StateFlow |
| 빌드 · 코드 생성 | Gradle Version Catalog, KSP, Xcode |
| 테스트 · CI/CD | JUnit, Compose UI Test, XCUITest, GitHub Actions |

## 아키텍처 개요

| 위치 | 담당하는 코드 |
| --- | --- |
| [`app/`](app/) | Android 앱 진입점, ViewModel, Hilt 모듈 |
| [`shared/`](shared/) | 공통 Compose 화면, 메모 상태 처리, 유스케이스, Room 저장소와 DAO |
| [`iosApp/`](iosApp/) | SwiftUI 앱 진입점, Xcode 프로젝트, XCUITest |

아래 그림은 두 앱이 공유 화면에 진입한 뒤 메모를 저장하고, 갱신된 목록을 그리는 흐름입니다.

```mermaid
flowchart TB
    Android["Android · MainActivity"] --> Screen
    iOS["iOS · SwiftUI / ComposeUIViewController"] --> Screen

    subgraph Shared["공유 코드 · shared/commonMain"]
        Screen["화면 · MemoScreen"] -->|MemoIntent| Presenter["상태 처리 · MemoPresenter"]
        Presenter -->|MemoUiState| Screen
        Presenter -->|저장 요청| Domain["도메인 · UpsertMemoUseCase"]
        Domain --> Data["데이터 · RoomMemoRepository / MemoDao"]
        Data -->|목록 Flow| Presenter
    end
```

### MVI 구조

| 구성요소 | 역할 | 예시 |
| --- | --- | --- |
| `MemoUiState` | 화면에 표시할 상태 | 검색어, 로딩 상태, 메모 목록, 편집창 |
| `MemoEditorState` | 편집창을 열 때 사용할 메모 정보 | 기존 메모 ID, 제목, 본문 |
| `MemoIntent` | 사용자가 요청한 동작 | `QueryChanged`, `SaveMemoClicked` |
| `MemoEffect` | 한 번 표시할 결과 | 저장 완료 Snackbar |

편집창은 입력 중인 제목과 본문을 `TextFieldState`로 관리합니다. 저장 버튼을 누르면 두 값을 `SaveMemoClicked`에 담아 전달합니다. [MVI 계약](shared/src/commonMain/kotlin/com/example/memoapp/presentation/mvi/MemoContract.kt) · [편집창](shared/src/commonMain/kotlin/com/example/memoapp/presentation/ui/components/MemoEditorDialog.kt)

### DI 구조

| 구분 | Android | iOS |
| --- | --- | --- |
| 의존성 조립 | Hilt가 DB, DAO, 저장소, 유스케이스를 제공합니다. | `memoViewController()`에서 DB의 DAO로 저장소와 유스케이스를 구성합니다. |
| 상태 처리 연결 | `MemoViewModel`이 `viewModelScope`로 공유 `MemoPresenter`를 구성합니다. | Compose 화면의 코루틴 범위로 같은 `MemoPresenter`를 구성합니다. |
| DB 위치 | 앱의 데이터베이스 디렉터리 안에 `memo.db` | 앱의 `Application Support/memo.db` |

[Android Hilt 모듈](app/src/main/java/com/example/memoapp/di/) · [iOS 연결 코드](shared/src/iosMain/kotlin/com/example/memoapp/MemoApp.kt)

### Android 사용자 데이터 보존

기존 Android 앱을 KMP로 이전하면서 앱 ID `com.example.memoapp`, DB 파일명 `memo.db`, Room 스키마 버전 `1`을 유지했습니다. 이전 APK에서 메모를 작성한 뒤 업데이트 설치를 진행해 기존 메모를 읽고 수정할 수 있는지, 새 메모와 수정 내용이 재실행 후에도 남는지 확인했습니다. 이전 앱이 만든 DB로 자동 테스트도 실행합니다. [호환성 검증 기록](https://github.com/AnsJung/android-kotlin-projects/pull/2) · [구버전 DB 테스트](app/src/androidTest/java/com/example/memoapp/data/local/LegacyMemoDatabaseTest.kt)

## 실행하기

| 플랫폼 | 개발 환경과 실행 방법 |
| --- | --- |
| Android | Android Studio에서 저장소의 `MemoUseCodex/` 폴더를 엽니다. Android SDK 36과 JDK 21을 준비하고 `app`을 실행합니다. |
| iOS | macOS에서 `MemoUseCodex/iosApp/Memo.xcodeproj`를 열고 `Memo` 스킴으로 ARM64 iPhone 시뮬레이터를 실행합니다. Xcode 빌드가 Gradle을 호출해 공유 프레임워크를 생성합니다. Xcode 26.4.1과 iOS 26.4에서 검증했습니다. |

테스트 APK는 Android API 26 이상에 설치할 수 있습니다. 기존 설치본의 서명이 다르면 Android가 업데이트를 거부하므로 별도 테스트 기기나 에뮬레이터에서 설치할 수 있습니다.

## 테스트와 배포

| 검증 | 확인하는 동작 | 실행 방법 |
| --- | --- | --- |
| Android 단위 테스트 | 공백 메모 거부, 저장·조회·고정·삭제 유스케이스 | `./gradlew :app:testDebugUnitTest` |
| Android 기기 테스트 | Room 검색·정렬, 구버전 DB 호환성, 공유 화면의 작성·검색·수정·고정·삭제 | 에뮬레이터나 기기를 연결하고 `./gradlew :app:connectedDebugAndroidTest` |
| iOS UI 테스트 | 공백 저장 거부, 메모 작성·수정, 앱 재실행 후 보존 | Xcode에서 `Memo` 스킴을 선택하고 **Product → Test** |

Gradle 명령은 `MemoUseCodex/`에서 실행합니다. GitHub Actions는 앱 변경 시 Android 빌드·테스트와 iOS 컴파일·UI 테스트를 실행합니다. `main` 이력에 `memo-android-test-v*` 태그를 푸시하면 서명된 Android 테스트 APK와 SHA-256을 GitHub Pre-release에 게시합니다. [CI](../.github/workflows/memo-android-ci.yml) · [테스트 배포](../.github/workflows/memo-android-release.yml)
