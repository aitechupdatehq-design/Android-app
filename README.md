# AI Tech Update — Android app

The native Android twin of the AI Tech Update iOS app: same stories, same
honesty labels, same navy/lime design, same version number (2.0 — version
parity with iOS is the standing rule on every platform).

Built with Kotlin + Jetpack Compose (Material 3). Plan of record:
`~/workspace/goals/ai-tech-update-ios-app-overhaul/files/PLAN-ANDROID.md`.

## How the feed works

There is no Android-specific backend. The app fetches the exact same public
`content.json` the iOS app and aitechupdate.ca read:

```
https://basxgjldmehvfoduhhfy.supabase.co/storage/v1/object/public/feed/content.json
```

Top level: `{ generated, channel, stories: [...] }`. Each story has `id`,
`title`, `date` (ISO), `category` (`apple` / `ai` / `rumours` / `shorts`),
`type` (`article` / `video` / `short`), `youtubeId`, `url`, `image`,
`imageAlt`, `label`, `topics`, `summary`, and `article`. Several fields are
routinely null in the real feed and the app handles that:

- `youtubeId` / `image` are null on website-only articles.
- `imageAlt` is currently null on every story (cards fall back to the title).
- `label` is null on many stories; when present it is `Confirmed`,
  `Reported`, `Rumour`, or a combined `Confirmed & Reported` (the detail
  screen splits combined labels into separate chips).
- `summary` and `article` are null together on older video/short entries;
  the detail screen falls back to the summary, then to a watch-on-YouTube
  prompt, so no story ever renders blank.

Honesty chips follow the brand rules: CONFIRMED filled lime `#A3E635`,
RUMOUR filled amber `#F59E0B`, REPORTED outline. Background navy `#07182B`.

## Milestone status

- **Milestone 1 — done in code (this scaffold):** read-only feed. Home with
  the latest stories, category tabs (Home / Apple / AI / Rumours / Shorts),
  story detail with the full article, label chips, YouTube/source link, and
  Android share. Images via Coil.
- **Milestone 2 — not started:** accounts (Supabase Auth, same accounts as
  iOS/website), bookmarks with saved_items sync, Watch tab, search, Support
  screen, Settings. See the plan file for the agreed scope and what is
  deliberately phase 2 (push via FCM, Play Billing for Plus, home widget).

## Building

CI: Codemagic, workflow `android-build` in `codemagic.yaml` (Linux instance)
runs `./gradlew assembleDebug` and publishes the APK as a build artifact.
Debug is deliberate for now — it sideloads onto a test phone with no keystore
to manage. Release signing is a Play-publishing step, not a build step.

Locally: JDK 17 + Android SDK (platform 36), then `./gradlew assembleDebug`.

## Honest status

**Nothing is on Google Play.** There is no Play developer account yet
(US$25 one-time, only when Andrew says publish), no release keystore, and no
store listing. The app exists as source code and sideloadable test APKs only.
