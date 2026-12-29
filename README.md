<p align="center">
  <img src="docs/hokori.jpg" width="128" height="128" alt="">
</p>

<h1 align="center">Brain Protector</h1>

<p align="center">
  <strong>Keeps you out of short videos and recommendation feeds on Android.</strong><br>
  Open YouTube Shorts, the For you tab on X or the Reels tab on Instagram, and it goes back or switches to your Following tab.
</p>

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue.svg" alt="License: MIT"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84" alt="Android 8.0+">
</p>

<p align="center"><img src="docs/settings.png" width="560" alt="The blocker settings: switches for YouTube Shorts, the For you tab on X and Instagram Reels, all turned on"></p>

## Features

- **Only the feed is blocked.** The rest of YouTube, X and Instagram stays usable, so you don't have to uninstall them.
- **A nudge each time.** A notification titled 見ちゃだめ ("Don't look") appears with a random line, such as 本を読んでください。 ("Please read a book.") or 仕事をするべきでは？ ("Shouldn't you be working?"). Tapping it opens Brain Protector.
- **A switch for each app.** All three blockers are on from the start. Turning one off asks you to confirm first.
- **See how often you were stopped.** A chart shows blocks per app for the last 7 days or the last 4 weeks, with the change from last week and the total so far.
- **No network access.** The app doesn't request Android's internet permission. Settings and daily counts are stored on the phone.
- **No root needed.** It runs as a regular Android accessibility service.

<p align="center"><img src="docs/notification.png" width="480" alt="A notification that reads: Don't look. Please read a book."></p>

The app's own text is in Japanese.

## What it blocks

| App | Blocked when | What happens |
|---|---|---|
| YouTube<br>`com.google.android.youtube` | The Shorts player is on screen | Goes back |
| X<br>`com.twitter.android` | The おすすめ (For you) tab is selected | Switches to the フォロー中 (Following) tab |
| Instagram<br>`com.instagram.android` | The Reels tab is selected | Goes back |

X has to be displayed in Japanese; see [Limitations](#limitations).

## Install

There is no prebuilt APK, so you build the app yourself. You need:

- a phone with Android 8.0 (API 26) or later, with USB debugging turned on
- [Android Studio](https://developer.android.com/studio), with Android SDK Platform 34

Connect the phone, then run this on macOS, changing the two paths if yours are different:

```sh
git clone https://github.com/tachibanayu24/brain-protector.git
cd brain-protector
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export ANDROID_HOME="$HOME/Library/Android/sdk"
./gradlew installDebug
```

You can also open the folder in Android Studio and run it from there.

Then, on the phone:

1. Open Brain Protector and allow notifications when asked (Android 13 or later). Blocking works without them, but you won't see the messages.
2. Tap the アクセシビリティサービス (Accessibility service) card, which opens Android's accessibility settings.
3. Turn on Brain Protector there. The card changes to 有効 (On).

### Permissions

| Permission | Used for |
|---|---|
| Accessibility service | Reading what is on screen in the three apps above, going back, and tapping the Following tab |
| Notifications | Showing a message when something is blocked |

An accessibility service can read the content of the screen, so check the code before you turn it on. This one is [limited to the three apps](app/src/main/res/xml/accessibility_service_config.xml), and the detection is in [`blocker/`](app/src/main/java/com/tachibanayu24/brainprotector/blocker).

## How it works

Android tells the service when the screen changes in one of the three apps. The service looks through the elements on screen, and if the blocker for that app finds a match, it acts, shows the notification and adds one to today's count.

| Blocker | What it looks for |
|---|---|
| `YouTubeShortsBlocker` | An element whose view ID belongs to the Shorts player, such as `reel_recycler` or `reel_player_page_container` |
| `TwitterRecommendBlocker` | Tabs labelled おすすめ and フォロー中 near the top of the screen, with the first one selected |
| `InstagramReelsBlocker` | The navigation bar item `clips_tab`, when it is selected. Reels embedded in the home feed use the same view IDs as the full-screen player, so those IDs can't be used |

After a block the service waits 1 second before it checks again (1.5 seconds for X), and notifications are at least 3 seconds apart.

## Limitations

- **App updates can break it.** Detection depends on the internal view IDs and labels of apps that change without notice. When that happens, the blocker has to be updated.
- **X only works in Japanese.** The tabs are found by their Japanese labels. They also have to be between 200 and 500 pixels from the top of the screen, which may not hold on every device.
- **On Instagram, only the Reels tab is detected.** Reels in the home feed are not blocked.
- **Only the apps listed above.** The same sites in a browser are not blocked.
- **Easy to turn off.** It's a nudge, not a lock: you can switch off a blocker or the accessibility service at any time.
- **Backups follow your phone's settings.** Android's app backup isn't disabled, so if you use it, your settings and counts may be included.

## Development

```sh
./gradlew assembleDebug   # app/build/outputs/apk/debug/app-debug.apk
./gradlew lintDebug       # Android lint
```

Both need `JAVA_HOME` and `ANDROID_HOME` set as in [Install](#install). There are no automated tests yet, so check changes on a phone.

The app is written in Kotlin with Jetpack Compose, and targets API 34. The code is in `app/src/main/java/com/tachibanayu24/brainprotector/`:

```
service/        the accessibility service that receives screen changes
blocker/        one class per blocked app, and the list of them
notification/   the message shown after a block
settings/       which blockers are on
statistics/     daily counts
ui/             the chart and the theme
```

To block another app, implement `ContentBlocker` and add it to `BlockerRegistry`. Its package name also goes in `accessibility_service_config.xml`, and its switch and counts in `MainActivity`, `SettingsRepository`, `BlockerAccessibilityService`, `StatisticsRepository` and the chart.

Design notes, in Japanese, are in [docs/sessions/](docs/sessions).

## License

[MIT](LICENSE).

YouTube, X and Instagram are trademarks of their owners. This project isn't affiliated with or endorsed by them.
