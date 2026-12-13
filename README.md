# GPS Server for OpenCPN

An independent app for use with OpenCPN, not made by the OpenCPN project. Formerly "OpenCPN GPS Server Free".

**Your phone as the GPS for OpenCPN.** This phone sends its GPS position to OpenCPN on your laptop, by USB cable (USB tethering) or by Wi-Fi. The ship shows on the chart as if a GPS were plugged in. No internet needed.

**Why it matters.** A laptop has no GPS of its own. With this, your own laptop becomes a second, independent picture of where the ship is, and a way to practise chart work with OpenCPN.

One app, open source (GPLv3). Free with 2-hour sessions, and you can start another session any time. A one-time Pro unlock inside the app removes the time limit.

Use your Android phone as the GPS for OpenCPN on your laptop, by USB cable or Wi-Fi. No USB GPS puck needed.

The phone sends its position to the laptop. OpenCPN shows your ship on the chart as if a GPS were plugged in.
The phone shows no chart; it only passes the position to the laptop.

Made by **John Winsome Munar**, Master Mariner ([captainmunar.com](https://captainmunar.com) · [GitHub](https://github.com/Trozovka)).

Keywords: OpenCPN, GPS, NMEA 0183, Android, phone as GPS, Wi-Fi GPS, USB tethering, TCP, at sea, laptop navigation, backup GPS, open source, GPLv3.

---

## A small download, made for ship internet

The whole app is **1.9 MB** (under 2 MB). Many phone apps are far bigger, which uses a good part of a data allowance at sea. This one can be installed and updated even on a slow link, opens at once, and suits an older or cheaper phone.

It is small because it is written for Android itself, so the phone already has everything it needs. It carries no advertising and no tracking code, and it needs no account.

## How it is made

Every change is recorded here on GitHub. Automated tests run before a version goes out. Each release is signed, and the direct download comes with a checksum so you can confirm the file is the one I published. The source code is here for anyone to read.

## For seafarers

### Screenshots

| Before Start | Running, OpenCPN connected | Settings |
|---|---|---|
| ![Before Start](screenshots/01_main_stopped.png) | ![Running](screenshots/02_main_running.png) | ![Settings](screenshots/03_settings_about.png) |

### What it does

- Sends your position, speed and course to OpenCPN once per second.
- Keeps working with the phone screen locked (the direct download asks you to allow a battery exemption for this).
- One big round Start button on the first page. While running the page shows a GPS lamp and an OpenCPN lamp, then Lat, Lon and Heading on their own rows (for example 14°-19.42' N, 120°-57.03' E), and the address to type into OpenCPN.
- Works on ship or home Wi-Fi and on the phone's hotspot. USB cable with USB tethering is also offered (see the note under How to use).
- The address list on the first page follows a new IP address by itself and says which one is USB cable, Wi-Fi or Hotspot.
- Several laptops can use the same phone at once.
- Free: every function works, each session lasts 2 hours, and you press Start for another one. Pro unlock (one-time, inside the app): no time limit, run it for the whole passage.

### Get the app

- **Google Play:** the app is in closed testing now and opens to everyone when Google approves it. The link will be put here and on [captainmunar.com](https://captainmunar.com).
- **Direct download, for phones without Google Play:** the APK is on
  **[GitHub Releases](https://github.com/Trozovka/gps-server-for-opencpn/releases)**, also reached from
  [captainmunar.com](https://captainmunar.com). Android asks you to allow installs from this source the first
  time. That is normal for a download outside Google Play. The Pro unlock is bought through Google Play, so the
  direct download has the free features: every function, in 2-hour sessions.

### How to use it with OpenCPN

The same steps are in the app: Settings (top right) > How to use.

1. Join the phone and the laptop: the same Wi-Fi for both, or the laptop on the phone's hotspot.
   Or a USB cable with USB tethering turned on in the phone (phone Settings, search "USB tethering"). Mobile data can stay off.
2. Open the app and tap the round **Start** button. Allow Location when the phone asks.
   If it asks about the battery, allow that too. This keeps it running with the screen off.
3. On the laptop, in OpenCPN: **Options > Connections > Add Connection**. Choose `Network`, then `TCP`.
4. Address = the address shown on the app's first page, DataPort `10110` (or the port set in the app's Settings).
   Tick **Receive Input**. Leave Output unticked.
5. Watch the two lamps on the phone. GPS green: the phone has a position (the first one can take 20 minutes or more).
   OpenCPN green: the laptop is connected. In a few seconds the ship shows on the chart.

**Address changed** (other Wi-Fi, at sea, phone restarted)? In OpenCPN: Options > Connections, select this connection,
Edit, type the new address shown on the phone, Apply.

Tested with OpenCPN 5.14 on a Windows laptop over Wi-Fi. The USB cable route (USB tethering) has not yet been
tested into OpenCPN with a real cable.

Questions or a fault to report: hello@captainmunar.com.

---

## For developers

The phone reads its own location and sends `$GPGGA`/`$GPRMC`/`$GPVTG`/`$GPGSA` sentences (1 Hz, correct
checksums) from a TCP server socket. OpenCPN connects as a Network -> TCP client.

### Technical details

- Positions from the satellite receiver only (`LocationManager` GPS provider), never from Wi-Fi or mobile networks.
- Android foreground service with a partial wake lock; survives Doze once the battery-optimization exemption is granted.
- Server listens on all interfaces; multi-client (each client handled separately); unresponsive clients dropped after about 15 s.
- Telemetry includes fix-to-wire latency (red above 500 ms).
- NMEA output always uses NMEA-native units, whatever the display setting (that is what OpenCPN expects).
- Free sessions stop after 2 hours (counted from the first position) with a message. With the Pro unlock there is no limit.
- The Pro unlock is remembered on the phone, so it keeps working offline at sea.

### Build from source

Requires JDK 17 and the Android SDK (the Gradle wrapper handles the rest).

```
git clone https://github.com/Trozovka/gps-server-for-opencpn.git
cd gps-server-for-opencpn
echo "sdk.dir=/path/to/your/android-sdk" > local.properties
./gradlew test                 # run the unit tests
./gradlew :play:assembleDebug  # the Google Play build, play/build/outputs/apk/debug/
./gradlew :app:assembleDebug   # the direct-download build, app/build/outputs/apk/debug/
adb install app/build/outputs/apk/debug/app-debug.apk
```

A build you make yourself is signed with your own key, so Google Play Billing will not answer it and Pro
cannot be bought in it; see the licence note below.

### Tech stack

- Kotlin + Jetpack Compose, MVVM.
- Three Gradle modules: `:core` (all shared logic and the screens: service, NMEA formatting, UI),
  `:play` (the Google Play build, with the Pro unlock through Google Play Billing) and `:app` (the
  direct-download build, without billing). Internal package names still say `lite`; they are kept so
  existing installs keep updating.
- minSdk 26, target latest stable Android API.
- Not a fork. Existing GPS-relay apps (e.g. [gpsdRelay](https://github.com/project-kaat/gpsdRelay)) were looked
  at, but they connect to a gpsd server instead of hosting a TCP server, so nothing was reused.

### Why background location

The server must keep sending fixes while the phone screen is locked at the helm. The direct-download build
asks for `ACCESS_BACKGROUND_LOCATION` and the battery exemption for this, with a foreground service and a
partial wake lock while the server runs. The Google Play build runs the same foreground service, started by
you and shown in the notification bar, and asks for neither of the two.

## Licence

GNU General Public License, version 3. See [LICENSE](LICENSE) for the full text.

```
Copyright (c) 2026 John Winsome Munar
```

In plain words: you may read, build, change and share this code. If you pass on or publish a changed version,
you must publish your source code under the same licence and keep the copyright notice above.

Versions released before 6 December 2026 were under the MIT licence, and those copies stay under it.

**Name and icon.** The licence covers the code. The name "GPS Server for OpenCPN" and the app icon are not part of it.
A changed version must use its own name and its own icon, so users can tell it from the original.

Not a fork of, or derived from, any other project's source. See also the [NOTICE](NOTICE) file.

<sub>Note: A backup and practice GPS source. Not a certified navigation input; do not make it your only means of fixing the position. An independent app, not made by the OpenCPN project.</sub>
