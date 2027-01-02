# GPS Server for OpenCPN

An independent app for use with OpenCPN, not made by the OpenCPN project. Formerly "OpenCPN GPS Server Free".

**Your phone as the GPS for OpenCPN.** This phone sends its GPS position to OpenCPN on your laptop, by USB cable (USB tethering) or by Wi-Fi. The ship shows on the chart as if a GPS were plugged in. No internet needed and no USB GPS puck needed. The phone shows no chart; it only passes the position to the laptop.

**Why it matters.** A laptop has no GPS of its own. With this, OpenCPN on your own laptop shows where the phone is, for practising chart work and for following the voyage off watch. It is for personal use only, where the company's rules allow. The phone and the ship's receiver hear the same satellites, so when the two agree it proves little.

One app, open source (GPLv3). Free: every function works, each session lasts 2 hours, and you press Start for another one any time. A one-time Pro unlock inside the app removes the time limit, so you can run it for the whole passage.

Made by **John Winsome Munar**, Master Mariner ([captainmunar.com](https://captainmunar.com) · [GitHub](https://github.com/Trozovka)).

Keywords: OpenCPN, GPS, NMEA 0183, Android, phone as GPS, Wi-Fi GPS, USB tethering, TCP, at sea, laptop navigation, open source, GPLv3.

## What GPS Server for OpenCPN does

GPS Server for OpenCPN sends your Android phone's GPS position to OpenCPN on your own laptop.

- By USB cable, by Wi-Fi or by the phone's own hotspot. No internet needed.
- Position, speed and course once a second, as NMEA sentences over TCP, port 10110.
- Two lamps show that the GPS has a position and that OpenCPN is connected.
- The address to type in OpenCPN stands on the screen. If it changes, type the new one in OpenCPN.
- Position from satellites only. When it is older than 20 seconds it is marked invalid, the old one is not repeated.
- Several laptops at the same time. It goes on when the screen is locked.
- Latitude, longitude and heading in large figures on the phone. Night screen. Less than 2 MB, open source.
- **New:** a new look, by day and by night, with a new icon (1.2.0).

If you like to follow the voyage from your cabin, this is the cable you did not pack.

For personal use and practice only, never for the navigation of the ship. An independent app, not made by the OpenCPN project. Free for 2 hours each time; Pro takes the limit away with one payment.

<img src="docs/what-it-does.png" width="520" alt="What GPS Server for OpenCPN does, in short. The same points stand in the text above.">

---

## For seafarers

### Get the app

- **Google Play:** [Get it on Google Play](https://play.google.com/store/apps/details?id=com.trozovka.gpsserver.play).
- **Direct download, for phones without Google Play:** the APK is on
  **[GitHub Releases](https://github.com/Trozovka/gps-server-for-opencpn/releases)**, also reached from
  [captainmunar.com](https://captainmunar.com). Android asks you to allow installs from this source the first
  time. That is normal for a download outside Google Play. The Pro unlock is bought through Google Play, so the
  direct download has the free features.

Questions or a fault to report: hello@captainmunar.com.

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

### What it does

- Sends your position, speed and course to OpenCPN once per second.
- Keeps working with the phone screen locked (the direct download asks you to allow a battery exemption for this).
- One big round Start button on the first page. While running the page shows a GPS lamp and an OpenCPN lamp, then Lat, Lon and Heading on their own rows (for example 05°-12.30' N, 082°-45.10' E), and the address to type into OpenCPN.
- The address list on the first page follows a new IP address by itself and says which one is USB cable, Wi-Fi or Hotspot.
- Several laptops can use the same phone at once.
- Position from satellites only. If GPS is lost for 20 seconds, the position is marked invalid.
- The port can be changed in Settings. Night screen.

### Screenshots

| Before Start | Settings |
|---|---|
| ![Before Start](https://captainmunar.com/android/gps-server-for-opencpn/img/phone/01-before-start.jpg) | ![Settings](https://captainmunar.com/android/gps-server-for-opencpn/img/phone/03-settings.jpg) |

### A small download, made for ship internet

The whole app is **1.9 MB** (under 2 MB). Many phone apps are far bigger, which uses a good part of a data allowance at sea. This one can be installed and updated even on a slow link, opens at once, and suits an older or cheaper phone. It is small because it is written for Android itself, so the phone already has everything it needs. It carries no advertising and no tracking code, and it needs no account.

Why the apps are small: [captainmunar.com/small-apps-for-ship-internet.html](https://captainmunar.com/small-apps-for-ship-internet.html)

### How it is made

Every change is recorded here on GitHub. Automated tests run before a version goes out. Each release is signed, and the direct download comes with a checksum so you can confirm the file is the one I published. The source code is here for anyone to read.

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
- Existing GPS-relay apps (e.g. [gpsdRelay](https://github.com/project-kaat/gpsdRelay)) were looked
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

<sub>Note: For personal use and practice only. Not approved equipment and never a back-up for the ship's own. An independent app, not made by the OpenCPN project.</sub>
