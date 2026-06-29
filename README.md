# 쿠샵 (KkoShop)

이커머스(쿠팡 스타일) 느낌의 **Android 학습용 토이 앱**. 아래 기술 스택을 한 앱에서 모두 다루는 것이 목표입니다. View 시스템(XML + ViewBinding) 기반.

## 스크린샷

| 홈 — MVVM · ViewPager2 배너 · RenderEffect 블러 · App Startup 트레이스 | 상품 상세 — MVP |
|:---:|:---:|
| <img src="docs/screenshots/home.png" width="280"/> | <img src="docs/screenshots/detail.png" width="280"/> |

## 다루는 기술 스택

| # | 주제 | 구현 위치 |
|---|------|-----------|
| 1 | **동적 앱 아이콘** — 2개 `activity-alias`를 `PackageManager.setComponentEnabledSetting()`으로 전환 | [`launcher/IconAliasManager.kt`](app/src/main/java/com/kko/kkoshop/launcher/IconAliasManager.kt), [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml) |
| 2 | **API 레벨별 블러 뷰** — API 31+ `RenderEffect` / 미만 `RenderScript` + 프레임 쓰로틀링 | [`widget/BlurBackdropView.kt`](app/src/main/java/com/kko/kkoshop/widget/BlurBackdropView.kt), [`widget/RenderScriptBlur.kt`](app/src/main/java/com/kko/kkoshop/widget/RenderScriptBlur.kt) |
| 3 | **ViewPager2** — 배너 캐러셀, `onPageScrolled` offset으로 블러 크로스페이드 | [`presentation/home/adapter/BannerAdapter.kt`](app/src/main/java/com/kko/kkoshop/presentation/home/adapter/BannerAdapter.kt) |
| 4 | **Jetpack App Startup** — `dependencies()` 위상정렬, `EntryPointAccessors`로 Hilt 연동 | [`startup/`](app/src/main/java/com/kko/kkoshop/startup) |
| 5 | **Hilt DI** — Singleton / ViewModel / ActivityRetained / Activity 스코프 | [`di/`](app/src/main/java/com/kko/kkoshop/di) |
| 6 | **MVVM(홈) + MVP(상세)** — UseCase / Repository / DataSource 계층 | [`presentation/`](app/src/main/java/com/kko/kkoshop/presentation), [`domain/`](app/src/main/java/com/kko/kkoshop/domain), [`data/`](app/src/main/java/com/kko/kkoshop/data) |
| 7 | **REST API 호출** — Retrofit + OkHttp + kotlinx.serialization으로 [DummyJSON](https://dummyjson.com) 실제 호출, 실패 시 로컬 폴백(방어적 설계) | [`data/remote/`](app/src/main/java/com/kko/kkoshop/data/remote), [`di/NetworkModule.kt`](app/src/main/java/com/kko/kkoshop/di/NetworkModule.kt) |

## 아키텍처

Clean Architecture 3계층 — 의존성 방향은 `presentation → domain ← data`.

```
domain/        순수 Kotlin (model, repository 인터페이스, usecase)
data/          domain 인터페이스 구현 (datasource, repository, config)
presentation/  home(MVVM) · detail(MVP) · settings
di/ startup/ launcher/ widget/
```

## 빌드

JDK 17+ 필요. Android Studio로 열면 자동 처리되고, 커맨드라인은:

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"  # 번들 JBR(JDK 21)
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

- AGP 8.9.1 · Gradle 8.13 · Kotlin 2.1.0 · compileSdk 36 · minSdk 24

> 학습용 프로젝트입니다. 상품 목록은 [DummyJSON](https://dummyjson.com) API에서 실시간으로 받아오고, 네트워크 실패 시 `ProductLocalDataSource`의 로컬 데이터로 폴백합니다. 배너는 로컬 데이터입니다.
