# Google Play Release Guide — AI Tech Update

This repository now builds all three Android form factors under the **same package ID** (`com.aitechupdate.app`) so they can be distributed inside a **single Google Play listing**:

| Module | Form factor | `applicationId` | `versionCode` | `versionName` | `minSdk` | `targetSdk` | Artifact |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `:app` | Phone & tablet | `com.aitechupdate.app` | `8` | `3.4` | `26` | `36` | `app/build/outputs/bundle/release/app-release.aab` |
| `:wear` | Wear OS (standalone) | `com.aitechupdate.app` | `1000008` | `3.4` | `26` | `36` | `wear/build/outputs/bundle/release/wear-release.aab` |
| `:tv` | Android TV / Google TV | `com.aitechupdate.app` | `2000008` | `3.4` | `26` | `36` | `tv/build/outputs/bundle/release/tv-release.aab` |

Shared feed parsing, URL validation, caching, brand colors, and safe intent helpers live in `:core`.

> **Important:** Google Play submission requires a developer account and release signing key that live outside Git. This guide separates what is already built in code from the Console steps you must complete manually.

## 1. Prerequisites (outside this repo)

1. **Google Play Developer account** — US\$25 one-time fee at <https://play.google.com/console>.
   - New personal accounts must complete **closed testing** (12 testers opted in for 14 continuous days) before production access is unlocked.
2. **Privacy policy URL** — Google Play requires a public HTTPS privacy policy URL on the Store Listing page.
   - As of December 21, 2026, `aitechupdate-website` has `contact.html` and `editorial-guidelines.html`, so you should publish a `privacy.html` page (e.g. `https://aitechupdate.ca/privacy`) explaining:
     - The app reads a public news feed (`content.json`) over HTTPS.
     - Saved stories and text size stay locally on-device (`SharedPreferences` + local cache file).
     - No account, analytics SDK, or ad SDK is included in this build.
     - Embedded YouTube videos load from `youtube-nocookie.com` and follow Google/YouTube's privacy policy.
     - Contact email: `aitechupdatehq@gmail.com`.
3. **Upload keystore** — generate once and store safely **outside Git**:
   ```bash
   keytool -genkeypair -v \
     -keystore aitechupdate-upload.jks \
     -keyalg RSA -keysize 2048 -validity 10000 \
     -alias upload
   ```
   Configure these environment variables in Codemagic (`android-release` workflow):
   - `AITECH_KEYSTORE` (path to the `.jks` file uploaded as a Codemagic secret file)
   - `AITECH_KEYSTORE_PASSWORD`
   - `AITECH_KEY_ALIAS`
   - `AITECH_KEY_PASSWORD`
   Enable **Play App Signing** in Play Console (all three AABs must be signed with the same upload key).

## 2. Building all release bundles

Locally:
```bash
./gradlew :core:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:bundleRelease :wear:bundleRelease :tv:bundleRelease
```

On Codemagic: run the `android-release` workflow. It outputs:
- `app/build/outputs/bundle/release/app-release.aab`
- `wear/build/outputs/bundle/release/wear-release.aab`
- `tv/build/outputs/bundle/release/tv-release.aab`
- Matching R8 `mapping.txt` and native debug symbol `.zip` files for Play crash reporting.

## 3. Enabling Wear OS and Android TV in Play Console

In **Play Console → Setup → Advanced settings → Form factors**:
1. Add **Wear OS** and upload `wear-release.aab` to the Wear OS track.
   - Manifest already declares `android.hardware.type.watch` and `com.google.android.wearable.standalone=true`.
   - Upload at least **one Wear OS screenshot** (captured from a round Wear OS emulator/device).
   - **Store listing must explicitly mention "Wear OS"** (Google rejects Wear submissions that omit it).
2. Add **Android TV** and upload `tv-release.aab` to the TV track.
   - Manifest already declares `android.hardware.touchscreen` (`required="false"`), `android.software.leanback` (`required="true"`), `LEANBACK_LAUNCHER`, and a 320×180 `xhdpi` banner (`tv_banner.png`).
   - Upload at least **one 16:9 Android TV screenshot** and ensure the D-pad experience is verified on an Android TV emulator or box.

## 4. Policy declarations & listing checklist

- **Target API level (2026 rules):** `targetSdk = 36` meets the August 31, 2026 Google Play requirements for phone (API 36+), Wear OS (API 35+), and Android TV (API 34+).
- **News and Magazines policy:** Contact screen is linked directly from the top bar mail icon and More menu, showing publisher name, location, email (`aitechupdatehq@gmail.com`), `https://aitechupdate.ca/contact`, `https://aitechupdate.ca/editorial-guidelines`, and an AI-generation/human-review disclosure.
- **Data safety form:**
  - Data collected: **None** by the app itself (no accounts, analytics, or ads).
  - Data encrypted in transit: **Yes** (HTTPS only; `usesCleartextTraffic="false"` on all three apps).
  - Note: Embedded YouTube player (`youtube-nocookie.com`) and Coil image loads contact YouTube/image hosts directly; disclose if needed per Google Play's third-party WebView guidance.
- **Content rating (IARC):** News/tech commentary, no violence/gambling/user-generated chat.
- **Payments & subscriptions (`AI Tech Update Plus`):**
  - **In-app subscriptions (Google Play Billing Library 9.2.1):** Create two subscriptions in **Play Console → Monetize with Play → Products → Subscriptions** matching the iOS product IDs 1:1:
    - Monthly: `com.aitechupdate.app.plus.monthly` (with an active auto-renewing monthly base plan, plus optional free-trial introductory offer)
    - Annual: `com.aitechupdate.app.plus.annual` (with an active auto-renewing yearly base plan)
  - All three modules (`:app`, `:wear`, `:tv`) share `applicationId = "com.aitechupdate.app"` and query/acknowledge these exact two subscriptions automatically.
  - **Merch store (`https://aitechupdate-merch.netlify.app`):** sells physical goods (apparel, mugs, desk mats, phone cases) on the web via Stripe/Printful — physical merchandise is exempt from Google Play Billing.
  - **Donations (`SupportScreen`):** opens external web links for voluntary one-time tips/donations via Stripe/PayPal and grants no in-app digital perks. Double-check during Play review: Google Play allows peer-to-peer creator tips outside Play Billing when 100% goes to the creator and no digital content/perks are unlocked; third-party processing fees can occasionally prompt reviewer questions.
- **Required visual assets:**
  - App icon (512×512 PNG)
  - Feature graphic (1024×500 PNG)
  - Phone screenshots (at least 2)
  - Wear OS screenshots (at least 1 round screen)
  - Android TV screenshots (at least 1 landscape 16:9 screen) + TV banner (320×180 PNG already generated at `tv/src/main/res/drawable-xhdpi/tv_banner.png`)

## 5. Suggested Play Store copy

**Short description (≤80 chars):**
> Apple, AI, and smart home news — honestly labelled. Phone, Wear OS, and TV.

**Full description draft:**
> AI Tech Update covers Apple, AI, and the smart home with no hype and no fluff. Every story is clearly labelled Confirmed, Reported, or Rumour based on its sourcing, with Canadian pricing when relevant.
>
> Available across Android phones, Wear OS watches, and Android TV / Google TV boxes:
> - **Phone:** Browse recent videos, Shorts, and written articles; filter by category or honesty label; search across everything; save stories locally on your device; play videos in-app or open on YouTube.
> - **Wear OS:** Standalone watch app for glancing at the latest headlines, honesty labels, and summaries right on your wrist.
> - **Android TV:** D-pad-friendly 10-foot interface with horizontal rails for videos, Shorts, and articles plus fullscreen video playback.
>
> All content comes from the channel's shared feed and stays readable offline once loaded. AI-generated content is reviewed before publication.
