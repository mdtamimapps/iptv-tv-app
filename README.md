# My IPTV TV — Android TV IPTV App (Kotlin)

An original, simple IPTV player for **Android TV** (also works on phones/tablets).
Paste your own **M3U playlist URL**, browse channels by category, search, save
favorites, and watch full-screen with ExoPlayer (HLS / DASH / MP4).

> ⚠️ **Legal note:** Only use playlists/streams you have the rights to watch.
> This project ships with a few official public *test streams* as demo channels
> only — it contains no third-party channel lists.

---

## 🇧🇩 বাংলায় গাইড

### Android Studio-তে খোলা ও রান করা
1. [Android Studio](https://developer.android.com/studio) ইনস্টল করো (JDK 17 সহ আসে)।
2. Android Studio খুলে **Open** → এই ফোল্ডারটা (`iptv-tv-app`) সিলেক্ট করো।
3. Gradle sync শেষ হওয়া পর্যন্ত অপেক্ষা করো (প্রথমবার ইন্টারনেট লাগবে)।
4. **TV/emulator-এ রান:** Device Manager থেকে **Android TV** emulator বানাও
   (অথবা আসল Android TV-তে USB/network debugging চালু করে কানেক্ট করো),
   তারপর সবুজ ▶ Run বাটনে ক্লিক করো।
5. ফোনেও চলবে — ফোন কানেক্ট করে Run দিলেই হবে (landscape মোডে খুলবে)।

### অ্যাপ ব্যবহার
- প্রথমবার **demo test stream** দেখাবে। **"Playlist URL"** বাটনে তোমার নিজের
  M3U playlist-এর লিংক বসিয়ে **Save & Load** দাও।
- রিমোটের **D-pad** দিয়ে চ্যানেলে যাও, **OK** চাপলে প্লে হবে।
- চ্যানেলে **long-press OK** করলে favorite হবে (★ Favorites-এ পাবে)।
- প্লেয়ারে **D-pad Up/Down** বা **Channel +/-** দিয়ে পরের/আগের চ্যানেল।
- **Back** চাপলে চ্যানেল লিস্টে ফিরে আসবে।

### নিজের মতো বদলানো
| কী বদলাবে | কোথায় |
|---|---|
| অ্যাপের নাম | `app/src/main/res/values/strings.xml` → `app_name` |
| Package name | `app/build.gradle.kts`-এ `applicationId` + `namespace`, আর ফোল্ডার `app/src/main/java/com/example/myiptvtv/` ও প্রতিটা `.kt` ফাইলের `package` লাইন (Android Studio-তে package-এ right-click → Refactor → Rename সবচেয়ে সহজ) |
| লোগো / আইকন | `app/src/main/res/mipmap-*/ic_launcher.png` গুলো নিজের ছবি দিয়ে বদলাও |
| TV banner | `app/src/main/res/drawable/tv_banner.png` (320×180) বদলাও |
| Default/demo চ্যানেল | `app/src/main/java/com/example/myiptvtv/DemoChannels.kt` |
| রঙ | `app/src/main/res/values/colors.xml` |

### Release APK / AAB বানানো
1. Android Studio → **Build → Generate Signed App Bundle / APK**।
2. নতুন keystore বানিয়ে সাইন করো (keystore ফাইল আর পাসওয়ার্ড যত্নে রাখো!)।
3. **APK** সরাসরি TV/ফোনে ইনস্টল করার জন্য, **AAB** Play Store-এর জন্য।
4. Command line-এ: `./gradlew assembleRelease` (APK) বা `./gradlew bundleRelease` (AAB)।
   সাইনিং ছাড়া release build ইনস্টল হবে না — উপরের signed পদ্ধতিটাই ব্যবহার করো।

---

## 🇬🇧 English Guide

### Open & run in Android Studio
1. Install [Android Studio](https://developer.android.com/studio) (includes JDK 17).
2. **Open** this folder (`iptv-tv-app`) and let Gradle sync finish.
3. Create an **Android TV** emulator in Device Manager (or connect a real
   Android TV with debugging enabled), then press ▶ **Run**.
4. It also runs on phones/tablets (landscape).

### Using the app
- First launch shows **demo test streams**. Tap **"Playlist URL"**, paste your
  own M3U playlist link, and choose **Save & Load**.
- Navigate with the remote **D-pad**, press **OK** to play.
- **Long-press OK** on a channel to favorite it.
- In the player: **D-pad Up/Down** or **Channel +/-** switches channels,
  **OK / Play-Pause** pauses, **Back** returns to the list.

### Customize
| What | Where |
|---|---|
| App name | `app/src/main/res/values/strings.xml` → `app_name` |
| Package name | `applicationId` + `namespace` in `app/build.gradle.kts`, plus the `com/example/myiptvtv` folder and `package` lines (use Android Studio Refactor → Rename) |
| App icon | Replace `app/src/main/res/mipmap-*/ic_launcher.png` |
| TV banner | Replace `app/src/main/res/drawable/tv_banner.png` (320×180) |
| Demo/default channels | `DemoChannels.kt` |
| Colors | `app/src/main/res/values/colors.xml` |

### Build a release APK / AAB
- Android Studio → **Build → Generate Signed App Bundle / APK**, create a
  keystore, and sign. Keep the keystore + passwords safe.
- Or from terminal: `./gradlew assembleRelease` / `./gradlew bundleRelease`
  (you must configure signing for installable/store builds).

---

## Features
- M3U playlist URL (saved on device), parser for `tvg-logo` + `group-title`
- Channel grid with logos, category filter chips, live search
- Favorites (long-press) and Recently Watched — persisted
- Full-screen Media3 ExoPlayer: HLS, DASH, MP4; next/previous channel keys
- Loading / error states with Retry; D-pad focus highlight + scale animation
- Leanback TV launcher + banner; also installable on phones

## Tech
Kotlin • AndroidX (AppCompat, RecyclerView, Leanback) • Media3 ExoPlayer 1.4.1 •
Glide • minSdk 21, targetSdk/compileSdk 34 • AGP 8.5.2, Kotlin 1.9.24, Gradle 8.7

## Project structure
```
app/src/main/java/com/example/myiptvtv/
  MainActivity.kt     – channel grid, search, categories, playlist dialog
  PlayerActivity.kt   – full-screen ExoPlayer + remote keys
  M3uParser.kt        – M3U parser (name, logo, group, stream URL)
  ChannelAdapter.kt / CategoryAdapter.kt
  Prefs.kt            – playlist URL, favorites, recently watched
  DemoChannels.kt     – public test streams + player hand-off
```
