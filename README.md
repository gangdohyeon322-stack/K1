# NVIDIA Mobile Chat (Android starter)

Android Studio 프로젝트입니다. NVIDIA API Catalog/Build에서 발급한 API key와 사용 가능한 모델 ID를 입력해 `/v1/chat/completions`를 호출합니다.

## 빌드
1. Android Studio에서 프로젝트 폴더를 엽니다.
2. Gradle 동기화를 완료합니다.
3. Build > Build APK(s)로 APK를 생성합니다.

## 중요
이 샘플은 개발/테스트용 직접 호출 구조입니다. APK에 입력한 API 키는 기기 내 앱을 분석하면 추출될 수 있습니다. 공개 배포 전에는 서버 프록시를 구성해 API 키를 서버 환경변수로 보관하고, 인증·요청 제한·비용 제한을 적용하세요. API 키를 소스코드나 저장소에 넣지 마세요.

모델 ID는 계정에서 이용 가능한 NVIDIA API 모델의 정확한 ID로 변경하세요.


## Build APK without a PC (Galaxy Tab / GitHub Actions)

1. Create/sign in to GitHub in your browser.
2. Create a **private** repository and upload the contents of this project (including `.github/workflows/android-apk.yml`).
3. Open the repository's **Actions** tab. If prompted, enable Actions.
4. Select **Build Android APK** → **Run workflow** (or push to `main`).
5. Open the completed run and download **nvidia-mobile-chat-debug-apk** under Artifacts.
6. Extract the ZIP, tap the APK, and allow installation from that browser/files app if Android prompts.

The workflow builds a debug APK. Never commit an NVIDIA API key into this repository; enter it inside the app, and treat repository visibility and downloaded artifacts carefully.
