# Diet

Kotlin과 Jetpack Compose로 만든 운동 기록 앱입니다. Firebase에 로그인한 사용자별로 운동 기록과 프로필을 저장합니다.

## 주요 기능

- 이메일 회원가입 및 로그인 (Firebase Authentication)
- 운동 기록 입력 및 조회 (Cloud Firestore)
- 프로필 조회 및 수정
- 운동 기록 목록의 원형 진행 표시와 하단 탭 전환 효과

## 코드 살펴보기

- [로그인](app/src/main/java/com/example/diet/ui/login) — 인증 화면과 상태를 관리합니다.
- [운동 기록 화면](app/src/main/java/com/example/diet/ui/dietRecode)과 [운동 기록 ViewModel](app/src/main/java/com/example/diet/ui/main/diet) — 폼, 목록, Firestore 연동을 다룹니다.
- [설정](app/src/main/java/com/example/diet/ui/main/setting) — 사용자 프로필을 조회하고 수정합니다.

## 실행

Android Studio에서 저장소 루트를 열고 Android SDK 36을 설치한 뒤 `app`의 Debug 구성을 실행합니다. 에뮬레이터 또는 기기는 Android 8.0(API 26) 이상이 필요합니다.

자체 Firebase 프로젝트를 사용하는 경우 Android 앱을 `com.example.diet`으로 등록하고 해당 프로젝트의 `google-services.json`을 `app/`에 배치합니다. 이메일/비밀번호 로그인과 Cloud Firestore를 설정해야 관련 기능을 사용할 수 있습니다.
