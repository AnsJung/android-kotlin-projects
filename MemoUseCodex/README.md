# Memo Use Codex

**Android와 iOS에서 쓰는 로컬 메모 앱**입니다. 제목이나 본문으로 메모를 찾고, 자주 보는 메모는 목록 위에 고정할 수 있습니다. 작성한 메모는 각 기기의 Room 데이터베이스에 저장되어 앱을 다시 열어도 남습니다.

[Android 테스트 APK 다운로드](https://github.com/AnsJung/android-kotlin-projects/releases/download/memo-android-test-v1.0.0/MemoUseCodex-android-test.apk) · [테스트 릴리스와 SHA-256](https://github.com/AnsJung/android-kotlin-projects/releases/tag/memo-android-test-v1.0.0)

## 앱 화면

같은 예시 메모를 넣어 Android 에뮬레이터와 iPhone 시뮬레이터에서 캡처했습니다.

| Android 14 · Pixel 7 | iOS 26.4 · iPhone 17 |
| :---: | :---: |
| <img src="docs/screenshots/android.png" width="270" alt="Android 메모 목록. 검색창과 고정된 이번 주 할 일 카드가 보인다."> | <img src="docs/screenshots/ios.png" width="270" alt="iOS 메모 목록. Android와 같은 예시 메모와 고정 표시가 보인다."> |

## 주요 기능

- **작성·편집** — 제목이나 본문 중 하나만 입력해도 저장할 수 있습니다. 작성한 메모를 수정하거나 삭제할 수 있습니다.
- **검색·고정** — 제목과 본문을 검색합니다. 고정 메모가 먼저 표시되고, 같은 그룹 안에서는 최근 수정한 메모가 위에 보입니다.
- **로컬 저장** — Room에 저장한 내용은 앱을 종료한 뒤에도 남습니다. 저장·삭제·고정 결과는 Snackbar로 안내합니다.

## 기술 스택

| 기술 | 이 앱에서의 역할 |
| --- | --- |
| Kotlin Multiplatform | Android와 iOS가 메모 상태 처리, 유스케이스, 저장소를 공유합니다. |
| Compose Multiplatform | 메모 목록, 검색창, 작성·편집 화면을 한 코드로 그립니다. |
| Room · KSP | 공통 스키마와 DAO에서 각 플랫폼의 DB 구현을 생성합니다. |
| Coroutines · Flow | 저장 작업을 비동기로 처리하고 DB 변경을 메모 목록에 반영합니다. |
| Hilt · SwiftUI | Android는 Hilt로 의존성을 조립하고, iOS는 SwiftUI에서 공유 화면을 띄웁니다. |

## 아키텍처 개요

Android의 `:app`과 iOS의 `iosApp`은 각 플랫폼의 앱 진입점을 담당합니다. 두 앱은 `:shared`의 `commonMain`에 있는 화면, 메모 유스케이스와 Room 저장소를 사용합니다. [공유 모듈](shared/) · [Android 진입점](app/src/main/java/com/example/memoapp/MainActivity.kt) · [iOS 진입점](iosApp/Sources/MemoApp.swift)

```mermaid
flowchart LR
    Android["Android · app"] --> Screen
    iOS["iOS · iosApp"] --> Screen

    subgraph Shared["Kotlin Multiplatform · shared"]
        Screen["Compose Multiplatform 화면"] --> Presenter["MemoPresenter · 메모 유스케이스"]
        Presenter --> Room["Room 저장소 · DAO"]
    end

    Room --> AndroidDB["Android 로컬 DB"]
    Room --> iOSDB["iOS 로컬 DB"]
```

### MVI 구조

| 구성요소 | 역할 |
| --- | --- |
| `MemoUiState` | 검색어, 로딩 상태, 메모 목록, 편집창 상태를 화면에 전달합니다. |
| `MemoIntent` | 검색어 변경, 저장, 고정, 삭제 같은 사용자 행동을 표현합니다. |
| `MemoEffect` | 저장 완료처럼 Snackbar로 한 번 표시할 알림을 전달합니다. |

저장 버튼을 누르면 `MemoIntent.SaveMemoClicked`에 제목과 본문이 담깁니다. `MemoPresenter`가 저장 유스케이스를 호출하면 Room에 기록되고, Room의 `Flow`가 새 목록을 전달합니다. 화면은 갱신된 `MemoUiState`로 목록을 다시 그립니다. [MVI 계약](shared/src/commonMain/kotlin/com/example/memoapp/presentation/mvi/MemoContract.kt) · [MemoPresenter](shared/src/commonMain/kotlin/com/example/memoapp/presentation/MemoPresenter.kt)

### DI 구조

- **Android** — Hilt가 앱의 `Context`로 `memo.db`를 열고 DAO, 저장소, 유스케이스를 제공합니다. `MemoViewModel`은 주입받은 유스케이스로 공유 `MemoPresenter`를 구성합니다. [Hilt 모듈](app/src/main/java/com/example/memoapp/di/)
- **iOS** — `memoViewController()`가 `Application Support/memo.db`를 여는 Room DB와 공유 저장소·유스케이스를 연결해 `MemoPresenter`를 구성합니다. [iOS 연결 코드](shared/src/iosMain/kotlin/com/example/memoapp/MemoApp.kt)

### Android 사용자 데이터 보존

기존 Android 앱을 KMP로 이전하면서 앱 ID `com.example.memoapp`, DB 파일명 `memo.db`, Room 스키마 버전 `1`을 유지했습니다. 이전 APK에서 메모를 작성한 뒤 업데이트 설치를 진행해 기존 메모를 읽고 수정할 수 있는지, 새 메모와 수정 내용이 재실행 후에도 남는지 확인했습니다. 이전 앱이 만든 DB로 자동 테스트도 실행합니다. [호환성 검증 기록](https://github.com/AnsJung/android-kotlin-projects/pull/2) · [구버전 DB 테스트](app/src/androidTest/java/com/example/memoapp/data/local/LegacyMemoDatabaseTest.kt)

## 실행하기

| 플랫폼 | 개발 환경과 실행 방법 |
| --- | --- |
| Android | Android Studio에서 저장소의 `MemoUseCodex/` 폴더를 엽니다. Android SDK 36과 JDK 21을 준비하고 `app`을 실행합니다. |
| iOS | macOS에서 `MemoUseCodex/iosApp/Memo.xcodeproj`를 열고 `Memo` 스킴으로 ARM64 iPhone 시뮬레이터를 실행합니다. Xcode 빌드가 Gradle을 호출해 공유 프레임워크를 생성합니다. Xcode 26.4.1과 iOS 26.4에서 검증했습니다. |

테스트 APK는 Android API 26 이상에 설치할 수 있습니다. 기존 설치본의 서명이 다르면 Android가 업데이트를 거부하므로 별도 테스트 기기나 에뮬레이터에서 설치할 수 있습니다.

## 테스트와 배포

- **Android** — `MemoUseCodex/`에서 `./gradlew :app:testDebugUnitTest :app:connectedDebugAndroidTest`를 실행합니다. 기기 테스트에는 에뮬레이터 또는 연결된 기기가 필요합니다. 단위 테스트, Room 테스트, 공유 화면에서의 작성·검색·수정·고정·삭제를 확인합니다.
- **iOS** — Xcode의 `Memo` 스킴에서 **Product → Test**를 실행합니다. XCUITest는 메모 작성·수정과 앱 재실행 후 데이터 보존을 확인합니다.
- **GitHub Actions** — 앱 변경 시 Android 빌드·테스트와 iOS 컴파일·UI 테스트를 실행합니다. `main` 이력에 `memo-android-test-v*` 태그를 푸시하면 서명된 Android 테스트 APK와 SHA-256을 GitHub Pre-release에 게시합니다. [CI](../.github/workflows/memo-android-ci.yml) · [테스트 배포](../.github/workflows/memo-android-release.yml)
