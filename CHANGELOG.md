# Changelog

All notable changes to the AutoKorrektur project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

**Versioning**: AutoKorrektur 1.0 is the [browser version by Benjamin Beckers](https://github.com/BenB2/AutoKorrektur);
this native Android app is 2.0. Entries below dated before the 2.0 naming (2026-09-24) used the
app's own internal numbering.

---

## [2.0.3] - 2026-12-21

### Fixed
- A 20 MP progressive JPEG no longer decodes to a cyan square on a Pixel 10 Pro (BUG-01, confirmed on the phone; cause not isolated).

### Changed
- ONNX Runtime 1.28.0 → 1.32.0. The library carries Microsoft's telemetry SDK since 1.29.0; its provider is removed from the manifest and `ORT_DISABLE_TELEMETRY` is set before it can start. The build holds every flavor to a ContentProvider allowlist, and `PrivacyStorageAuditTest` checks what a pipeline run leaves on disk.
- Privacy policy and "About & Licenses" name the switched-off telemetry component inside ONNX Runtime.
- New icon: a before/after slider edge wiping the car away. In the launcher (with a monochrome layer for themed icons, Android 13+), on the website and in the store graphics.
- Gradle 9.9.4, Android Gradle Plugin 9.5.3, Kotlin 2.5.0, Compose BOM 2026.12.00 (compiles against Android 37.1), CameraX 1.7.0, LiteRT 1.4.2 (replaces the `tensorflow-lite` coordinate, same detections) and small library updates.
- Fixed thread violations the newer lint found: the AR capture saves the photo off the UI thread, preview thumbnails are decoded in the background, and the export sheet no longer reads its chips from a background thread.

## [Unreleased] — towards 2.0.0

### Added
- `scripts/publish_release.sh`: every tagged release gets its signed `core` APK and `SHA256SUMS` as a GitHub release, published from the laptop so the keystore stays out of CI; the annotated tag's message is the release note. `scripts/stage_release_apk.sh` vets and names the APK for it and for `site/build.sh`, so autokorrektur.org and GitHub serve identical bytes. `git describe` now matches `v*` tags only, so a future `assets-v2` tag on `main` cannot become the version name.
- `CLAUDE.md`: orientation for anyone (or any agent) picking the repository up — the invariants that are easy to break (assets are not in git, Gradle tasks need a flavor prefix, `core` has no network permission, the localization contract, derived colours), plus the layout and conventions.
- Store assets regenerated from the brand palette in `media/play_store_assets/`: icons, a new feature graphic (`feature_graphic.svg` → PNG) and four screenshots from a real `core` run — start, detection mask, before/after slider, save & share.
- Opt-in, on-device diagnostics (`telemetry/`, "Diagnostics" in the menu): JSON-Lines events (stage timings, image size, detections, outcome, AR frame rate, crash class) in a 2 MB-capped private file. Never uploaded — export via the share sheet or delete. Off by default; see `PRIVACY_POLICY.md` §5.
- `PipelineStage`: pipeline progress labels are string resources, so a German device no longer sees "Running YOLO Segmentation" next to "Verarbeitung…".
- `site/` — the static website for autokorrektur.org (landing de/en, `/privacy`, `/privacy-en`, Impressum), rendered from the policy files by `build.sh` so the hosted text cannot drift.
- `PRIVACY_POLICY.en.md` — English translation; the German text stays binding.
- `scripts/fetch_assets.sh` + `scripts/assets.manifest`: models and test fixtures are fetched from the `assets-v1` release and SHA-256 verified; Gradle's `verifyAssets` fails early when they are missing, CI caches them.
- Four product flavors (`core`/`plus`/`beta`/`full`) driven by per-tier `BuildConfig` feature flags; `core` is the Play Store candidate. See `docs/PRODUCT_TIERS.md`.
- Test and CI infrastructure: `StringResourceLocalizationTest`, `TelemetryStoreTest`, unit/instrumented tests for the ML and UI layers, JaCoCo coverage, and a GitHub Actions workflow (lint, unit tests, emulator tests, release bundle).
- `ARCHITECTURE.md` — mask polarity, colour spaces, coordinate transforms and JNI lifecycle rules.

### Changed
- **autokorrektur.org follows Google's Modern Web Guidance** (audited at commit `64a6d70`, fixed and deployed 2026-11-22).
  - Text follows the reader's font size: rem instead of px, wrapping nets, and a scroll region for the download table. Every page now stays within 375 px and 320 px at twice the default size; before, a phone scrolled sideways.
  - The before/after pair ships as AVIF/WebP in `<picture>` (about 92 KB instead of 1 MB of PNG). `site/build.sh` encodes them with ImageMagick, which is now a build requirement.
  - `color-scheme` meta, a captioned table with header scopes, `lang="de"` on German inside the English pages, page-first titles, logical properties and `text-wrap: balance`.
- Toolchain and dependencies brought current (2026-10-09): Gradle 9.8.1 with `distributionSha256Sum`, AGP 9.3.3 (9.4.x held back: its test runner mis-keys wireless-debugging serials, `TESTING.md` §5), Kotlin 2.4.21, `targetSdk` 37 (Android 17's targeting changes read; none touches this app), ONNX Runtime 1.28.0 (1.30.0 bundles the telemetry SDK and fails the PLAYBOOK §3.3 check; 1.22.0, 1.28.0, OpenCV 5.0.0.1 and LiteRT 1.0.1 are 16 KB aligned), navigation 2.10.2, WorkManager 2.12.0, lifecycle 2.11.0, appcompat 1.8.0, OkHttp 5.5.0, kotlinx-coroutines 1.11.0 (now declared by the app itself, so the test APK and the app agree) and the smaller androidx pins. Every GitHub Action in `ci.yml` is pinned by commit SHA; gradle/actions stays on v5 because v6 ties its caching to proprietary Terms of Use. `gradle/gradle-daemon-jvm.properties` pins the daemon JDK by version only and is now actually in git — a GRADLE_USER_HOME-style `/gradle/` rule in `.gitignore` had hidden it. Lint baseline regenerated for the new lint.
- **Canonical repository is now [konradvoelkel/AutoKorrektur](https://github.com/konradvoelkel/AutoKorrektur)**, a fork of `xamde/AutoKorrektur` (which was itself already a fork of the 1.0 browser version, so the fork marker costs nothing new). Build assets were re-published to a release there and `scripts/assets.manifest`, the README, the privacy policies and the website now point at it. `xamde/AutoKorrektur` is no longer maintained.
- **Renamed to AutoKorrektur 2.0.** The browser version this app rewrites is 1.0; the README, the changelog headings, the store listing, the website and the `versionName` fallback now say so. `git describe` output loses a leading `v`, so a `v2.0.0` tag produces the version name `2.0.0`.
- `docs/MVP_FEATURE_FLAG_PLAN.md` → `docs/PRODUCT_TIERS.md`: it was a 20 KB proposal for work finished in the same month, complete with Gradle snippets "ready to apply" and a migration sequence. Now a 3.8 KB description of what the four flavors actually are, what `core` deliberately lacks and how to promote a feature, with `app/build.gradle.kts` named as the authority for the flags.
- Documentation trimmed to what does not rot: `TESTING.md` lost the stale run dates, timings and measured values and gained the invariants worth knowing (13.6 → 4.8 KB); `README.md` points at `docs/INDEX.md` instead of repeating it.
- **Brand colours** (hue 55° orange): palette in `values/colors.xml` with every tone derived via OKLCH, wired through the Material3 light/dark themes (surfaces included), the launcher icon, the website and the Play icons.
- **German and English are both complete**: `values/strings.xml` is English-only and the fallback for every locale, `values-de/` a full override, `values-en/` gone. The localization test is now a strict invariant instead of a ratchet, and the `MissingTranslation` lint baseline is empty.
- Privacy policy, Play listing copy and the Data Safety answers describe only what `core` actually ships — no cloud tier, no AR, video or batch features.
- Public-repo hygiene after a security audit: gitleaks found no secrets in 203 commits; removed absolute `/home` paths, a phone's LAN address, a default Redis password and machine-local IDE state.
- `BatchProcessingWorker` passes batch URIs through temp JSON files (WorkManager's 10 KB limit); hardware Matrix downsampling replaces Canvas scaling; fewer per-frame allocations in `YoloMaskAssembler`; backend setting renamed to `sd_model_id`.

### Removed
- **The cloud backend moved to its own repository**, [konradvoelkel/autokorrektur-backend](https://github.com/konradvoelkel/autokorrektur-backend), with its history: the SDXL service, its container and deploy setup, and the desktop ML benchmark. It was never used by a published build — `core` has no network permission — and it carried the app repo's only Python, two CI steps and a deployment guide. The app keeps its client code behind `FEATURE_CLOUD_SDXL`.
- `walkthrough.md` (a second testing-architecture description that duplicated `TESTING.md`) and the sitemap table duplicated between `README.md` and `docs/INDEX.md`.
- **Large binaries left git and its history** (`git filter-repo`): the OpenCV 4 `.so`s — dead weight, since OpenCV 5 comes from Maven and the release bundle carried 23 MB of native code nothing loaded — plus the models, the test fixtures (the 50 reference triples had been committed three times), a 67 MB generated benchmark report and the old `AndroidKorrektur/` binaries. A clone went from **668 MB to 13 MB**; existing clones and forks must re-clone.
- `core`/`plus` no longer request `INTERNET`, `READ_MEDIA_VIDEO` or `READ_MEDIA_AUDIO` — the published app has no network permission at all.
- Owner-only notes (`TODO-for-human.md`, `HUMAN_RELEASE_CHECKLIST.md`, `BRANDING.md`) and the stale Play screenshots and feature graphic, which advertised features `core` does not have.
- Dead `useFP16` code path and the unused fp16 model (~20 MB).
- The usability-run working files (`scenarios/`, `reports/`, two runs with five personas each): their findings are summarised in `docs/ARCHIVE_TODO.md` §4 and all 25 shipped, so the tree keeps the summary and git history (`c739cf6`, `ddaed40`) the full record. Also `.gemini/rules/` (every rule in it is in `docs/IMAGE_PIPELINE_SPECIFICATION.md` or `ARCHITECTURE.md`) and the last tracked `.idea/` files — the IDE folder is ignored as a whole now.

### Fixed
- **Portrait photos arrived sideways and nothing was detected** (found on the owner's phone, 2026-10-30; in every build since `UriLoader` was written, 2026-08-03). The camera and the photo picker hand over `content://` URIs, which `UriLoader` decodes with `ImageDecoder`. `ImageDecoder` applies the EXIF orientation itself, and the loader then applied it a second time by hand, so every portrait shot (EXIF `ROTATE_90`) reached the pipeline as a landscape image with the cars on their side. Landscape shots carry orientation "normal" and were unaffected, which is why only they worked. The orientation is now applied exactly once, by whichever decoder ran; the hand-rotation also learned the two transposed orientations. `UriLoaderInstrumentedTest` and `PortraitCameraPhotoTest` drive the `content://` path with a portrait photo stored the way cameras store it — the suite's only EXIF test used `file://`, which takes the `BitmapFactory` path and never saw this.
- `StringResourceLocalizationTest.kt` contained a literal NUL byte where a space was meant (a separator in `joinToString`), which made every text tool treat the file as binary — grep silently found nothing in it. Replaced, and the repo scanned for others.
- **The before/after badges were hardcoded German** ("VORHER"/"NACHHER"/"AUTOFREI"), so an English device showed them in the UI *and* burned them into the shared image — the app's main output. They are string resources now, resolved per locale.
- **The comparison slider swallowed vertical drags**: it locked the parent scroll view on touch-down, so after processing a photo the Download and Export buttons below could not be scrolled to on a normal-size phone. It now claims the gesture only once the drag is clearly horizontal.
- Capture buttons wrapped to three lines at 50% width (worse in German) and the primary buttons sat at 70% width; both fixed.
- Material's container tones (app bars, sheets) were still violet-tinted against the brand surfaces.
- Bitmap leaks in the `BatchProcessingWorker` loop and in `ImageProcessor` on coroutine cancellation.
- Unsafe `!!` operators in `YoloTFLiteEngine`; native matrix cleanup in `TemporalBackgroundAccumulator`.
- Backend: blocking Play Integrity gRPC call stalling the asyncio loop; unbounded upload chunks in the inpainting endpoint.

---

## [2.0.0-alpha] - 2026-08-14

First feature-complete native build (then numbered 1.0.0 internally).

### Added
- Complete on-device vehicle detection and segmentation pipeline powered by YOLOv11-seg (TFLite).
- High-quality neural inpainting using on-device MI-GAN (ONNX Runtime) and remote Stable Diffusion XL (SDXL).
- Real-time AR mode with temporal background accumulation for live vehicle erasure.
- Instagram social comparison graphic export with 1:1, 4:5, and 9:16 aspect ratios.
- Multi-image background batch processing via Android WorkManager with CSV export.
- Desktop and on-device benchmark harnesses evaluating IoU, Dice $F_1$, Boundary-IoU, and PSNR/SSIM.
- Play Integrity attestation and daily free quota enforcement for cloud SDXL requests.
