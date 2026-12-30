<img src="screenshots/icon-512.png" width="96" alt="">

# Handset

A phone app with favorites, recents, contacts, a keypad and a call screen, laid out like the Kompakt's own. For the [Mudita Kompakt](https://mudita.com/products/kompakt/) and other E Ink devices with Android 12 or later.

| | | | |
|---|---|---|---|
| ![Recents](screenshots/1-recents.png) | ![A caller](screenshots/2-details.png) | ![Contacts](screenshots/3-contacts.png) | ![The keypad](screenshots/4-keypad.png) |

## Features

- **No stray calls:** pressing a row opens the person's page instead of dialing.
- **Names in Recents:** numbers are matched to contacts however they are written.
- **Hold to answer:** Decline and Answer act only when held.
- **Blocking:** silence or decline unknown, hidden or listed numbers, all on the phone.
- **Always ring:** let favorites and others you choose past the rules.
- **Two SIMs:** see which SIM a call used, and choose one.
- **Shortcuts:** speed dial, voicemail and per-contact ringtones.

Everything it does, in detail: [the guide](docs/GUIDE.md).

## Good to know

- Calls reach it only once it is the default phone app.
- On a Kompakt with DuraSpeed, switch Handset on there, or it misses calls.
- An emergency number is never dialed for you: it goes to the keypad, for you to press Call. No video calls, call recording or visual voicemail.

## Install

Download [itodenwa.apk](https://github.com/wanderwildwood/itodenwa/releases/latest/download/itodenwa.apk) and open it on the phone. For updates, use [InkWell](https://github.com/kongeskog/inkwell) or [Obtainium](https://github.com/ImranR98/Obtainium).

## Privacy

The app has no internet permission, so nothing is sent anywhere. It reads your contacts but never changes them. The full list is in the [privacy policy](PRIVACY.md).

## Building

```
./gradlew assembleRelease
```

Without a signing key of your own in `signing/`, the APK comes out unsigned.

## Credits and license

A fork of [Fossify Phone](https://github.com/FossifyOrg/Phone) (GPL-3.0) by Fossify contributors, with parts from [Fossify Commons](https://github.com/FossifyOrg/Commons), and [call_manage](https://github.com/Chooloo/call_manage) as an inspiration behind its call handling. The missed-call notification follows AOSP's MissedCallNotifier (Apache-2.0). Screens use Mudita's [MMD](https://github.com/mudita/MMD); icons are from Material Symbols (Apache 2.0) or drawn on their grid.

[GPL-3.0-only](LICENSE). Questions and ideas: [Discord](https://discord.gg/UMW8yJg7dQ).
