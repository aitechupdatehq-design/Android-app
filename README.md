# AI Tech Update — Android app (Phone, Wear OS & Android TV)

The native Android twin of the AI Tech Update Apple apps: same stories, same
honesty labels, same navy/lime design, same version number (3.3.1 — version
parity with Apple is the standing rule on every platform).

Built with Kotlin + Jetpack Compose (Material 3 for phone, Wear Compose
Material 3 for Wear OS, and Compose for TV Material 3 for Android TV / Google TV).

## How the feed works

There is no Android-specific backend. The app fetches the exact same public
`content.json` the iOS app and aitechupdate.ca read:

```
https://basxgjldmehvfoduhhfy.supabase.co/storage/v1/object/public/feed/content.json
```

Top level: `{ generated, channel, stories: [...] }`. Each story has `id`,
`title`, `date` (ISO), `category` (`apple` / `ai` / `rumours` / `shorts`),
`type` (`article` / `video` / `short`), `youtubeId`, `url`, `websiteUrl`,
`image`, `imageAlt`, `label`, `topics`, `summary`, `article`, and
`audioUrl` when narration exists. Several fields are routinely null and
the app handles that:

- `youtubeId` / `image` are null on website-only articles. Video cards
  fall back to the YouTube thumbnail.
- `imageAlt` is often null (cards fall back to the title).
- `label` is null on many stories. A missing label is not Confirmed.
  Rumours stay Rumour; every other unlabelled story is shown as Reported.
  When a label is present it is `Confirmed`, `Reported`, `Rumour`, or
  `Confirmed & Reported` (the detail screen splits combined labels into
  separate chips).
- `summary` and `article` are null together on older video/short entries;
  the detail screen falls back to the summary, then to a watch prompt.
- Feed links are checked before use: YouTube IDs must look like YouTube
  IDs, and story, image, and website links must be https.

The last successful feed is saved on the phone. If a later refresh fails,
the app keeps showing those stories and says it is offline.

Honesty chips follow the brand rules: CONFIRMED filled lime `#A3E635`,
RUMOUR filled amber `#F59E0B`, REPORTED outline. Background navy `#07182B`.

## What the app includes

- **Home** — recent videos, a Shorts rail, and the latest articles, with
  All / Apple / AI / Rumours / Shorts filters and pull to refresh.
- **Watch** — the channel's videos and Shorts, with search, category
  filters, and saved-only. A story can play in the app or open on YouTube.
- **Read** — written articles, searchable and filterable by category and
  honesty label.
- **Search** — one search across videos and articles.
- **Story** — the article, honesty chips, save, share, the website page,
  and the original source.
- **More** — About, Settings (text size, refresh, story count), saved
  stories, support donations, and the contact page required for a news
  app.
- Saved stories stay on this phone. They are not synced to an account.

## Not in this build

Accounts, synced bookmarks, story alerts, and Plus membership are still
ahead. Push notifications, Play Billing, and a home-screen widget stay
later work. Read Aloud stays hidden until the feed publishes narrated
audio.

## Modules

- `:core` — shared feed models, HTTPS/YouTube-ID validation, OkHttp repository, disk cache, brand colors, and safe intent helpers.
- `:app` — phone and tablet app (`versionCode = 7`, `versionName = "3.3.1"`).
- `:wear` — standalone Wear OS watch app (`versionCode = 1000007`, `versionName = "3.3.1"`).
- `:tv` — Android TV / Google TV Leanback app (`versionCode = 2000007`, `versionName = "3.3.1"`).

All three apps share `applicationId = "com.aitechupdate.app"` so they distribute under one Google Play listing.

## Building

CI: Codemagic in `codemagic.yaml` (Linux instance):
- `android-build` runs unit tests and builds debug APKs for `:app`, `:wear`, and `:tv`.
- `android-release` runs unit tests and builds release AABs (plus R8 mapping and native debug symbols) for `:app`, `:wear`, and `:tv`.

Locally (JDK 17 + Android SDK platform 37.1):
```bash
./gradlew :core:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:assembleDebug :wear:assembleDebug :tv:assembleDebug
./gradlew :app:bundleRelease :wear:bundleRelease :tv:bundleRelease
```

See [docs/GOOGLE_PLAY.md](docs/GOOGLE_PLAY.md) for the Google Play publishing checklist, signing setup, Wear OS & TV tracks, privacy policy requirements, and store listing copy.

## Honest status

**Nothing is on Google Play.** There is no Play developer account yet
(US$25 one-time, only when Andrew says publish), no release keystore, and no
store listing. The apps exist as source code, test APKs, and unsigned release bundles until signing and Play Console setup are completed.
