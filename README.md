# Android Kotlin Projects

Kotlin과 Jetpack Compose로 만든 Android 앱 실습 모음입니다. 각 프로젝트 폴더에는 자체 Gradle 설정과 README가 있습니다. Android Studio에서 실행할 프로젝트 폴더를 개별로 열어 주세요.

| 프로젝트 | 기능 | 주요 기술 |
| --- | --- | --- |
| [ComposeMovieApp](./ComposeMovieApp/) | 영화 목록·상세 UI와 재사용 가능한 다이얼로그 | Compose, Navigation, Retrofit, Hilt |
| [SNS](./SNS/) | 로그인, 게시글, 댓글을 다루는 SNS 실습 | Compose, Hilt, Orbit MVI, Room, Paging 3 |
| [Diet](./Diet/) | 로그인, 운동 기록, 프로필 관리 | Compose, Firebase Authentication, Cloud Firestore |
| [MemoUseCodex](./MemoUseCodex/) | 메모 작성·수정·검색·고정 | Compose, Room, Hilt, MVI |

각 원본의 `master` 커밋은 병합 커밋의 부모로 연결되어 있습니다. `git log --graph --oneline main`에서 기존 커밋 기록을 볼 수 있습니다.
